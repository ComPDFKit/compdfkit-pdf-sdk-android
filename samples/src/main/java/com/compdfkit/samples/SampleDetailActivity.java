/**
 * Copyright © 2014-2026 PDF Technologies, Inc. All Rights Reserved.
 * <p>
 * THIS SOURCE CODE AND ANY ACCOMPANYING DOCUMENTATION ARE PROTECTED BY INTERNATIONAL COPYRIGHT LAW
 * AND MAY NOT BE RESOLD OR REDISTRIBUTED. USAGE IS BOUND TO THE ComPDFKit LICENSE AGREEMENT.
 * UNAUTHORIZED REPRODUCTION OR DISTRIBUTION IS SUBJECT TO CIVIL AND CRIMINAL PENALTIES.
 * This notice may not be removed from this file.
 */

package com.compdfkit.samples;


import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ScrollView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.appcompat.widget.Toolbar;

import com.compdfkit.samples.samples.AnnotationApiSample;
import com.compdfkit.samples.util.FileUtils;
import com.compdfkit.samples.util.LoggingOutputListener;

import java.io.File;
import java.util.List;

public class SampleDetailActivity extends AppCompatActivity {

    protected static final String EXTRA_SAMPLE_ID = "SAMPLE_ID";

    PDFSamples pdfSamples = null;

    public static void openDetail(Context context, int sampleId) {
        Intent intent = new Intent(context, SampleDetailActivity.class);
        intent.putExtra(EXTRA_SAMPLE_ID, sampleId);
        context.startActivity(intent);
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.fragment_sample_detail);
        AppCompatButton btnRun = findViewById(R.id.btn_run);
        AppCompatButton btnOpenFiles = findViewById(R.id.btn_open_files);
        AppCompatTextView logTextView = findViewById(R.id.tv_logging);
        ScrollView scrollView = findViewById(R.id.scroll_view);
        AppCompatTextView tvDescription = findViewById(R.id.tv_description);
        Toolbar toolbar = findViewById(R.id.tool_bar);
        toolbar.setNavigationOnClickListener(view -> onBackPressed());

        LoggingOutputListener outputListener = new LoggingOutputListener(logTextView, scrollView);
        if (getIntent().hasExtra(EXTRA_SAMPLE_ID)) {
            pdfSamples = SampleApplication.getInstance().samplesList.get(getIntent().getIntExtra(EXTRA_SAMPLE_ID, 0));
            toolbar.setNavigationIcon(R.drawable.baseline_arrow_back_24);
            toolbar.setTitle(pdfSamples.getTitle());
            tvDescription.setText(pdfSamples.getDescription());
            pdfSamples.getOutputFileList().clear();
        }
        AnnotationApiSample sharingSample = pdfSamples instanceof AnnotationApiSample
                && ((AnnotationApiSample) pdfSamples).usesSharingPreview() ? (AnnotationApiSample) pdfSamples : null;
        if (sharingSample != null && savedInstanceState == null) {
            sharingSample.clearSharingPreviewFiles();
        }
        btnRun.setOnClickListener(v -> {
            new Thread(() -> {
                if (pdfSamples != null) {
                    pdfSamples.run(outputListener);
                }
            }).start();
        });
        btnOpenFiles.setOnClickListener(v -> {
            if (sharingSample != null) {
                showSharingPreviews(sharingSample.getSharingPreviewFiles());
                return;
            }
            if (pdfSamples.getOutputFileList() != null) {
                AlertDialog.Builder builder = new AlertDialog.Builder(this);
                builder.setTitle(R.string.choose_a_file_to_open);
                builder.setItems(pdfSamples.getOutputFileNames(), (dialog, which) -> {
                    String filePath = pdfSamples.getOutputFileList().get(which);
                    if (filePath.endsWith(".pdf")) {
                        PDFPreviewActivity.open(this, filePath);
                        return;
                    }
                    String mimeType = "application/pdf";
                    if (filePath.endsWith(".pdf")) {
                        mimeType = "application/pdf";
                    } else if (filePath.endsWith("png") || filePath.endsWith("jpg")) {
                        mimeType = "image/*";
                    } else if (filePath.endsWith(".xfdf")) {
                        mimeType = "application/vnd.adobe.xfdf";
                    }
                    FileUtils.shareFile(this, "Open", mimeType, new File(filePath));
                });
                builder.create().show();
            }
        });
    }

    private void showSharingPreviews(List<String> paths) {
        if (paths.isEmpty()) {
            Toast.makeText(this, R.string.annotation_sharing_preview_not_ready, Toast.LENGTH_SHORT).show();
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle(R.string.choose_a_file_to_open)
                .setItems(R.array.annotation_sharing_preview_options, (dialog, which) ->
                        PDFPreviewActivity.open(this, paths.get(which),
                                getString(which == 0 ? R.string.annotation_sharing_before : R.string.annotation_sharing_after),
                                getString(which == 0 ? R.string.annotation_sharing_before_hint : R.string.annotation_sharing_after_hint)))
                .show();
    }

}
