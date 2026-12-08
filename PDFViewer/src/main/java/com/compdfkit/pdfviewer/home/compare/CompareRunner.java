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
import android.graphics.Color;
import android.net.Uri;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.WorkerThread;

import com.compdfkit.core.compare.CPDFCompare;
import com.compdfkit.core.compare.CPDFCompareResult;
import com.compdfkit.core.compare.CPDFCompareResults;
import com.compdfkit.core.document.CPDFAbility;
import com.compdfkit.core.document.CPDFDocument;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * Compares two PDF documents page by page with the SDK's {@code CPDFCompare}.
 * <p>
 * Page {@code i} of the old document is compared with page {@code i} of the new one, for every
 * page both documents have. The SDK draws highlight annotations on the in-memory pages and
 * {@code generateNewDoc} writes them out as one document whose pages alternate old / new; that
 * file goes to the path the caller passes. The source files are never saved, so they are left
 * untouched. All native resources are opened and released inside {@link #run}, which must be
 * called off the main thread.
 */
public final class CompareRunner {

    /** Highlight colours; the page shows the same legend. Alpha is set separately. */
    public static final int COLOR_INSERT = Color.rgb(0x4C, 0xAF, 0x50);
    public static final int COLOR_DELETE = Color.rgb(0xF4, 0x43, 0x36);
    public static final int COLOR_REPLACE = Color.rgb(0x21, 0x96, 0xF3);
    public static final int COLOR_CHANGE = Color.rgb(0xFF, 0xC1, 0x07);

    private static final int HIGHLIGHT_ALPHA = 128;

    private CompareRunner() {
    }

    @WorkerThread
    @NonNull
    public static CompareOutcome run(@NonNull Context context, @NonNull File oldFile,
                                     @NonNull File newFile, @NonNull File resultFile) {
        return run(context, oldFile.getAbsolutePath(), newFile.getAbsolutePath(), null, null,
                resultFile);
    }

    /** Compares documents the user picked in the system file picker. */
    @WorkerThread
    @NonNull
    public static CompareOutcome run(@NonNull Context context, @NonNull Uri oldUri,
                                     @NonNull Uri newUri, @NonNull File resultFile) {
        return run(context, null, null, oldUri, newUri, resultFile);
    }

    @WorkerThread
    @NonNull
    private static CompareOutcome run(@NonNull Context context, @Nullable String oldPath,
                                      @Nullable String newPath, @Nullable Uri oldUri,
                                      @Nullable Uri newUri, @NonNull File resultFile) {
        if (!CPDFAbility.checkAbility(CPDFAbility.Ability.COMPARE)) {
            return CompareOutcome.failed(CompareOutcome.Failure.LICENSE, null, -1, null);
        }
        CPDFDocument oldDocument = null;
        CPDFDocument newDocument = null;
        CPDFCompare compare = null;
        try {
            oldDocument = new CPDFDocument(context);
            CPDFDocument.PDFDocumentError oldError = oldPath != null
                    ? oldDocument.open(oldPath) : oldDocument.open(oldUri);
            if (oldError != CPDFDocument.PDFDocumentError.PDFDocumentErrorSuccess) {
                return CompareOutcome.failed(CompareOutcome.Failure.OPEN_OLD, oldError, -1, null);
            }
            newDocument = new CPDFDocument(context);
            CPDFDocument.PDFDocumentError newError = newPath != null
                    ? newDocument.open(newPath) : newDocument.open(newUri);
            if (newError != CPDFDocument.PDFDocumentError.PDFDocumentErrorSuccess) {
                return CompareOutcome.failed(CompareOutcome.Failure.OPEN_NEW, newError, -1, null);
            }

            compare = oldDocument.createCompare(newDocument);
            if (compare == null) {
                return CompareOutcome.failed(CompareOutcome.Failure.CREATE_COMPARE, null, -1, null);
            }

            compare.setInsertResColor(COLOR_INSERT);
            compare.setDeleteResColor(COLOR_DELETE);
            compare.setReplaceResColor(COLOR_REPLACE);
            compare.setChangeResColor(COLOR_CHANGE);
            compare.setInsertResTransparency(HIGHLIGHT_ALPHA);
            compare.setDeleteResTransparency(HIGHLIGHT_ALPHA);
            compare.setReplaceResTransparency(HIGHLIGHT_ALPHA);
            compare.setChangeResTransparency(HIGHLIGHT_ALPHA);

            int oldPageCount = oldDocument.getPageCount();
            int newPageCount = newDocument.getPageCount();
            int comparedPageCount = Math.min(oldPageCount, newPageCount);
            int mask = CPDFCompare.CompType.everything();
            List<CompareOutcome.Entry> entries = new ArrayList<>();
            for (int i = 0; i < comparedPageCount; i++) {
                CPDFCompareResults results = compare.doCompare(i, i, mask, true);
                if (results == null) {
                    return CompareOutcome.failed(CompareOutcome.Failure.COMPARE_NULL, null, i, null);
                }
                collect(entries, CompareOutcome.Group.TEXT, results.getTextResults(), i);
                collect(entries, CompareOutcome.Group.IMAGE, results.getImageResults(), i);
                collect(entries, CompareOutcome.Group.ANNOT, results.getAnnotResults(), i);
                collect(entries, CompareOutcome.Group.PATH, results.getPathResults(), i);
                collect(entries, CompareOutcome.Group.SHADING, results.getShadingResults(), i);
            }
            String resultPath = null;
            File parent = resultFile.getParentFile();
            if ((parent == null || parent.isDirectory() || parent.mkdirs())
                    && compare.generateNewDoc(resultFile.getAbsolutePath())
                    && resultFile.isFile()) {
                resultPath = resultFile.getAbsolutePath();
            }
            return CompareOutcome.completed(oldPageCount, newPageCount, comparedPageCount, entries,
                    resultPath);
        } catch (RuntimeException e) {
            return CompareOutcome.failed(CompareOutcome.Failure.EXCEPTION, null, -1,
                    e.getClass().getSimpleName() + ": " + e.getMessage());
        } finally {
            // The compare session is bound to both documents, so release it first.
            if (compare != null) {
                compare.close();
            }
            if (newDocument != null) {
                newDocument.close();
            }
            if (oldDocument != null) {
                oldDocument.close();
            }
        }
    }

    private static void collect(List<CompareOutcome.Entry> entries, CompareOutcome.Group group,
                                @Nullable List<CPDFCompareResult> results, int pageIndex) {
        if (results == null) {
            return;
        }
        for (CPDFCompareResult result : results) {
            if (result == null) {
                continue;
            }
            entries.add(new CompareOutcome.Entry(group,
                    CPDFCompareResult.CompResType.fromValue(result.resultType), result.resultType,
                    result.oldPageIndex >= 0 ? result.oldPageIndex : pageIndex,
                    result.compPageIndex >= 0 ? result.compPageIndex : pageIndex));
        }
    }
}
