/**
 * Copyright © 2014-2026 PDF Technologies, Inc. All Rights Reserved.
 * <p>
 * THIS SOURCE CODE AND ANY ACCOMPANYING DOCUMENTATION ARE PROTECTED BY INTERNATIONAL COPYRIGHT LAW
 * AND MAY NOT BE RESOLD OR REDISTRIBUTED. USAGE IS BOUND TO THE ComPDFKit LICENSE AGREEMENT.
 * UNAUTHORIZED REPRODUCTION OR DISTRIBUTION IS SUBJECT TO CIVIL AND CRIMINAL PENALTIES.
 * This notice may not be removed from this file.
 */

package com.compdfkit.pdfviewer.home.compare;

import android.content.Context;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.view.View;

import androidx.activity.result.ActivityResultLauncher;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.appcompat.app.AppCompatActivity;
import androidx.transition.Fade;
import androidx.transition.TransitionManager;

import com.compdfkit.core.document.CPDFDocument;
import com.compdfkit.pdfviewer.R;
import com.compdfkit.pdfviewer.databinding.ActivityCompareDocumentsBinding;
import com.compdfkit.tools.common.utils.CUriUtil;
import com.compdfkit.tools.common.utils.activitycontracts.CSelectPDFDocumentResultContract;
import com.compdfkit.ui.reader.CPDFReaderView;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Compares two PDF documents and shows the result in a {@link CPDFReaderView}.
 * <p>
 * On entry the page opens one of the bundled sample groups and compares it automatically. The
 * "next sample" button cycles through those groups. The "choose PDFs" button opens the system
 * file picker twice (old file, then new file) and compares the picked documents instead.
 * <p>
 * The SDK's result document has its pages in old / new pairs, so the reader runs in double-page
 * mode without a cover page: each row is "old | new" with the differences highlighted. The
 * reported differences are kept off the main screen; a button opens them in a bottom sheet.
 * <p>
 * The comparison runs on a background thread (see {@link CompareRunner}). The result document is
 * owned by the main thread and closed (and its cache file deleted) when this Activity is
 * destroyed. A result that arrives after the source changed is closed and dropped.
 */
public class CompareDocumentsActivity extends AppCompatActivity {

    /** Directory under the app cache that holds input copies and generated results. */
    private static final String RESULT_DIR = "compare";

    /** Upper bound on listed differences, to keep the bottom sheet responsive. */
    private static final int MAX_LISTED_ENTRIES = 500;

    private static final String DIFFERENCES_TAG = "compare_differences";

    private static final int PICK_NONE = 0;

    private static final int PICK_OLD = 1;

    private static final int PICK_NEW = 2;

    /** One pair of bundled sample documents. */
    private static final class SampleGroup {
        @StringRes
        final int nameRes;
        final String oldAsset;
        final String newAsset;

        SampleGroup(@StringRes int nameRes, String oldAsset, String newAsset) {
            this.nameRes = nameRes;
            this.oldAsset = oldAsset;
            this.newAsset = newAsset;
        }
    }

    private static final SampleGroup[] SAMPLE_GROUPS = {
            new SampleGroup(R.string.compare_sample_text,
                    "compare/sample_text_old.pdf", "compare/sample_text_new.pdf"),
            new SampleGroup(R.string.compare_sample_pages,
                    "compare/sample_pages_old.pdf", "compare/sample_pages_new.pdf"),
            new SampleGroup(R.string.compare_sample_same,
                    "compare/sample_same_old.pdf", "compare/sample_same_new.pdf"),
    };

    private ActivityCompareDocumentsBinding binding;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    /** Which sample group is shown when the user has not picked files. */
    private int sampleIndex;

    /** True once the user has picked a pair; the samples are ignored until the next sample. */
    private boolean pickedMode;

    @Nullable
    private Uri pickedOldUri;

    @Nullable
    private Uri pickedNewUri;

    @Nullable
    private Uri pendingOldUri;

    private int pickStage = PICK_NONE;

    /** Incremented whenever a running comparison's result would no longer match the screen. */
    private int generation;

    private boolean running;

    @Nullable
    private CharSequence differencesSummary;

    @Nullable
    private CharSequence differencesDetails;

    /** Result document currently shown in the reader view; owned by the main thread. */
    @Nullable
    private CPDFDocument resultDocument;

    @Nullable
    private File resultFile;

    private final ActivityResultLauncher<Void> pickPdfLauncher = registerForActivityResult(
            new CSelectPDFDocumentResultContract(), this::onPdfPicked);

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCompareDocumentsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        binding.toolBar.setTitle(R.string.tools_fun_compare_documents);
        binding.toolBar.setBackBtnClickListener(v -> finish());

        CPDFReaderView readerView = binding.readerView;
        readerView.setViewMode(CPDFReaderView.ViewMode.VIEW);
        readerView.setVerticalMode(true);
        readerView.setContinueMode(true);
        // Pages come in old / new pairs: without a cover page, each spread is one pair.
        readerView.setDoublePageMode(true);
        readerView.setCoverPageMode(false);
        readerView.setPageSpacing(getResources().getDimensionPixelSize(R.dimen.compare_page_spacing));

        binding.btnShowDifferences.setOnClickListener(v -> showDifferences());
        binding.btnChooseFiles.setOnClickListener(v -> chooseFiles());
        binding.btnNextSample.setOnClickListener(v -> showNextSample());

        // Drop leftovers from an earlier visit before the first comparison writes anything.
        final File dir = new File(getCacheDir(), RESULT_DIR);
        executor.execute(() -> deleteChildren(dir));
        startCompare();
    }

    @Override
    protected void onDestroy() {
        generation++;
        releaseResultDocument();
        // Drop queued comparisons; the one already running still finishes and, seeing the
        // changed generation, closes the result it produced.
        executor.shutdownNow();
        super.onDestroy();
    }

    private void startCompare() {
        final SampleGroup group = SAMPLE_GROUPS[sampleIndex];
        final boolean fromPicked = pickedMode && pickedOldUri != null && pickedNewUri != null;
        final Uri oldUri = fromPicked ? pickedOldUri : null;
        final Uri newUri = fromPicked ? pickedNewUri : null;
        final int token = ++generation;
        running = true;
        clearResult();
        updateSourceLabel();
        binding.tvStatus.setText(R.string.compare_running);
        updateControls();

        final Context appContext = getApplicationContext();
        executor.execute(() -> {
            final File dir = new File(getCacheDir(), RESULT_DIR);
            final File outputFile = new File(dir,
                    "result_" + System.currentTimeMillis() + "_" + token + ".pdf");
            CompareOutcome result;
            File oldFile = null;
            File newFile = null;
            try {
                if (oldUri != null && newUri != null) {
                    result = CompareRunner.run(appContext, oldUri, newUri, outputFile);
                } else {
                    oldFile = new File(dir, "sample_old_" + token + ".pdf");
                    newFile = new File(dir, "sample_new_" + token + ".pdf");
                    copyAsset(appContext, group.oldAsset, oldFile);
                    copyAsset(appContext, group.newAsset, newFile);
                    result = CompareRunner.run(appContext, oldFile, newFile, outputFile);
                }
            } catch (IOException e) {
                result = CompareOutcome.failed(CompareOutcome.Failure.ASSET, null, -1,
                        e.getMessage());
            }
            if (oldFile != null) {
                oldFile.delete();
            }
            if (newFile != null) {
                newFile.delete();
            }
            final CompareOutcome outcome = result;
            final CPDFDocument generated = openResult(appContext, outcome.getResultPath());
            if (generated == null) {
                outputFile.delete();
            }
            mainHandler.post(() -> {
                if (token != generation || isFinishing() || isDestroyed()) {
                    closeAndDelete(generated, outputFile);
                    return;
                }
                running = false;
                showOutcome(outcome, generated, outputFile);
                updateControls();
            });
        });
    }

    /** The user asked to compare their own files: pick the old one, then the new one. */
    private void chooseFiles() {
        pickStage = PICK_OLD;
        pendingOldUri = null;
        binding.tvHint.setText(R.string.compare_pick_old);
        pickPdfLauncher.launch(null);
    }

    private void onPdfPicked(@Nullable Uri uri) {
        if (pickStage == PICK_OLD) {
            if (uri == null) {
                // Cancelling the picker is not an error: keep whatever is shown.
                pickStage = PICK_NONE;
                binding.tvHint.setText(R.string.compare_pick_cancelled_old);
                return;
            }
            pendingOldUri = uri;
            pickStage = PICK_NEW;
            binding.tvHint.setText(R.string.compare_pick_new);
            pickPdfLauncher.launch(null);
            return;
        }
        if (pickStage == PICK_NEW) {
            pickStage = PICK_NONE;
            if (uri == null || pendingOldUri == null) {
                pendingOldUri = null;
                binding.tvHint.setText(R.string.compare_pick_cancelled_new);
                return;
            }
            pickedMode = true;
            pickedOldUri = pendingOldUri;
            pickedNewUri = uri;
            pendingOldUri = null;
            startCompare();
        }
    }

    /** Switches to the next bundled sample, wrapping around after the last one. */
    private void showNextSample() {
        sampleIndex = (sampleIndex + 1) % SAMPLE_GROUPS.length;
        pickedMode = false;
        pickedOldUri = null;
        pickedNewUri = null;
        pendingOldUri = null;
        pickStage = PICK_NONE;
        startCompare();
    }

    private void updateSourceLabel() {
        if (pickedMode && pickedOldUri != null && pickedNewUri != null) {
            binding.tvSource.setText(getString(R.string.compare_source_picked,
                    displayName(pickedOldUri), displayName(pickedNewUri)));
        } else {
            SampleGroup group = SAMPLE_GROUPS[sampleIndex];
            binding.tvSource.setText(getString(R.string.compare_source_sample,
                    sampleIndex + 1, SAMPLE_GROUPS.length, getString(group.nameRes)));
        }
    }

    private CharSequence displayName(@NonNull Uri uri) {
        String name = null;
        try {
            name = CUriUtil.getUriFileName(this, uri);
        } catch (RuntimeException ignored) {
        }
        return TextUtils.isEmpty(name) ? uri.toString() : name;
    }

    private void showOutcome(@NonNull CompareOutcome result, @Nullable CPDFDocument generated,
                             @NonNull File outputFile) {
        switch (result.getStatus()) {
            case FAILED:
                binding.tvStatus.setText(R.string.compare_status_failed);
                binding.tvHint.setText(failureMessage(result) + "\n"
                        + getString(R.string.compare_failed_note));
                binding.btnShowDifferences.setVisibility(View.GONE);
                closeAndDelete(generated, outputFile);
                return;
            case NO_DIFFERENCE:
                binding.tvStatus.setText(R.string.compare_status_no_difference);
                binding.btnShowDifferences.setVisibility(View.GONE);
                break;
            case DIFFERENT:
            default:
                binding.tvStatus.setText(R.string.compare_status_different);
                binding.btnShowDifferences.setVisibility(View.VISIBLE);
                break;
        }
        binding.tvHint.setText(differenceHint(result));
        showResultDocument(generated, outputFile);
        differencesSummary = buildSummary(result);
        differencesDetails = buildDetails(result);
    }

    /** One line under the status; the full breakdown is in the bottom sheet. */
    @Nullable
    private CharSequence differenceHint(@NonNull CompareOutcome result) {
        if (result.getStatus() != CompareOutcome.Status.DIFFERENT) {
            return null;
        }
        if (!result.getEntries().isEmpty()) {
            return getString(R.string.compare_summary_total, result.getEntries().size());
        }
        if (result.isPageCountDifferent()) {
            return extraPagesText(result);
        }
        return null;
    }

    private void showDifferences() {
        if (differencesSummary == null
                || getSupportFragmentManager().findFragmentByTag(DIFFERENCES_TAG) != null) {
            return;
        }
        CompareDifferencesSheet.newInstance(differencesSummary.toString(),
                        differencesDetails != null ? differencesDetails.toString() : null)
                .show(getSupportFragmentManager(), DIFFERENCES_TAG);
    }

    private void updateControls() {
        TransitionManager.beginDelayedTransition(binding.getRoot(), new Fade().setDuration(180));
        binding.btnShowDifferences.setEnabled(!running);
        binding.progressBar.setVisibility(running ? View.VISIBLE : View.GONE);
        binding.llLoadingPlaceholder.setVisibility(
                running && resultDocument == null ? View.VISIBLE : View.GONE);
    }

    private void clearResult() {
        differencesSummary = null;
        differencesDetails = null;
        binding.tvStatus.setText(null);
        binding.tvHint.setText(null);
        binding.btnShowDifferences.setVisibility(View.GONE);
        releaseResultDocument();
    }

    /** Detaches the shown result document, closes it and deletes its cache file. */
    private void releaseResultDocument() {
        binding.flReader.setVisibility(View.GONE);
        if (binding.readerView.getPDFDocument() != null) {
            binding.readerView.setPDFDocument(null);
        }
        closeAndDelete(resultDocument, resultFile);
        resultDocument = null;
        resultFile = null;
    }

    private void showResultDocument(@Nullable CPDFDocument document, @NonNull File file) {
        if (document == null) {
            return;
        }
        resultDocument = document;
        resultFile = file;
        TransitionManager.beginDelayedTransition(binding.getRoot(), new Fade().setDuration(180));
        binding.llLoadingPlaceholder.setVisibility(View.GONE);
        binding.flReader.setVisibility(View.VISIBLE);
        binding.readerView.setPDFDocument(document);
    }

    private CharSequence buildSummary(@NonNull CompareOutcome result) {
        StringBuilder summary = new StringBuilder();
        summary.append(getString(R.string.compare_summary_pages, result.getOldPageCount(),
                result.getNewPageCount(), result.getComparedPageCount()));
        if (result.isPageCountDifferent()) {
            summary.append('\n').append(extraPagesText(result));
        }
        summary.append('\n').append(getString(R.string.compare_summary_total,
                result.getEntries().size()));
        summary.append('\n').append(getString(R.string.compare_summary_groups,
                result.countOf(CompareOutcome.Group.TEXT),
                result.countOf(CompareOutcome.Group.IMAGE),
                result.countOf(CompareOutcome.Group.ANNOT),
                result.countOf(CompareOutcome.Group.PATH),
                result.countOf(CompareOutcome.Group.SHADING)));
        summary.append('\n').append(getString(R.string.compare_scope_note));
        if (resultDocument == null) {
            summary.append('\n').append(getString(R.string.compare_view_unavailable));
        }
        return summary;
    }

    @Nullable
    private CharSequence buildDetails(@NonNull CompareOutcome result) {
        List<CompareOutcome.Entry> entries = result.getEntries();
        if (entries.isEmpty()) {
            return null;
        }
        StringBuilder details = new StringBuilder();
        int listed = Math.min(entries.size(), MAX_LISTED_ENTRIES);
        for (int i = 0; i < listed; i++) {
            CompareOutcome.Entry entry = entries.get(i);
            if (i > 0) {
                details.append('\n');
            }
            details.append(getString(R.string.compare_entry, entry.oldPageIndex + 1,
                    entry.newPageIndex + 1, getString(groupName(entry.group)), typeName(entry)));
        }
        if (entries.size() > listed) {
            details.append('\n').append(getString(R.string.compare_entries_truncated, listed,
                    entries.size()));
        }
        return details;
    }

    private CharSequence extraPagesText(@NonNull CompareOutcome result) {
        boolean oldIsLonger = result.getOldPageCount() > result.getNewPageCount();
        int firstExtra = result.getComparedPageCount() + 1;
        int lastExtra = Math.max(result.getOldPageCount(), result.getNewPageCount());
        return getString(oldIsLonger ? R.string.compare_summary_extra_pages_old
                : R.string.compare_summary_extra_pages_new, firstExtra, lastExtra);
    }

    private String failureMessage(@NonNull CompareOutcome result) {
        switch (result.getFailure()) {
            case LICENSE:
                return getString(R.string.compare_failed_license);
            case ASSET:
                return getString(R.string.compare_failed_asset);
            case OPEN_OLD:
            case OPEN_NEW: {
                boolean old = result.getFailure() == CompareOutcome.Failure.OPEN_OLD;
                String which = getString(old ? R.string.compare_old_document
                        : R.string.compare_new_document);
                if (result.getOpenError() == CPDFDocument.PDFDocumentError.PDFDocumentErrorPassword) {
                    return getString(R.string.compare_failed_encrypted, which);
                }
                return getString(R.string.compare_failed_open, which,
                        String.valueOf(result.getOpenError()));
            }
            case CREATE_COMPARE:
                return getString(R.string.compare_failed_create);
            case COMPARE_NULL:
                return getString(R.string.compare_failed_page, result.getFailedPageIndex() + 1);
            case EXCEPTION:
            default:
                return getString(R.string.compare_failed_exception,
                        String.valueOf(result.getErrorMessage()));
        }
    }

    /** Copies a bundled sample into the cache so the SDK can open it by path. */
    private static void copyAsset(@NonNull Context context, @NonNull String assetName,
                                  @NonNull File target) throws IOException {
        File parent = target.getParentFile();
        if (parent != null && !parent.isDirectory() && !parent.mkdirs()) {
            throw new IOException("Cannot create " + parent);
        }
        try (InputStream input = context.getAssets().open(assetName);
             OutputStream output = new FileOutputStream(target)) {
            byte[] buffer = new byte[8192];
            int read;
            while ((read = input.read(buffer)) != -1) {
                output.write(buffer, 0, read);
            }
        }
    }

    /** Opens the generated result document; runs on the background thread. */
    @Nullable
    private static CPDFDocument openResult(Context context, @Nullable String path) {
        if (path == null) {
            return null;
        }
        CPDFDocument document = new CPDFDocument(context);
        try {
            if (document.open(path) == CPDFDocument.PDFDocumentError.PDFDocumentErrorSuccess) {
                return document;
            }
        } catch (RuntimeException ignored) {
        }
        document.close();
        return null;
    }

    private static void closeAndDelete(@Nullable CPDFDocument document, @Nullable File file) {
        if (document != null) {
            document.close();
        }
        if (file != null) {
            file.delete();
        }
    }

    private static void deleteChildren(File dir) {
        File[] files = dir.listFiles();
        if (files == null) {
            return;
        }
        for (File file : files) {
            file.delete();
        }
    }

    @StringRes
    private static int groupName(CompareOutcome.Group group) {
        switch (group) {
            case IMAGE:
                return R.string.compare_group_image;
            case ANNOT:
                return R.string.compare_group_annot;
            case PATH:
                return R.string.compare_group_path;
            case SHADING:
                return R.string.compare_group_shading;
            case TEXT:
            default:
                return R.string.compare_group_text;
        }
    }

    private String typeName(CompareOutcome.Entry entry) {
        switch (entry.type) {
            case DELETED:
                return getString(R.string.compare_type_deleted);
            case INSERT:
                return getString(R.string.compare_type_insert);
            case REPLACE:
                return getString(R.string.compare_type_replace);
            case IMAGE_SIZE_CHANGED:
                return getString(R.string.compare_type_image_size_changed);
            case ANNOT_INSERT:
                return getString(R.string.compare_type_annot_insert);
            case ANNOT_MODIFIED:
                return getString(R.string.compare_type_annot_modified);
            case ANNOT_DELETED:
                return getString(R.string.compare_type_annot_deleted);
            case NONE:
            default:
                return getString(R.string.compare_type_other, entry.typeValue);
        }
    }
}
