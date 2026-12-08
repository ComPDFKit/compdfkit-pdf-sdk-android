/**
 * Copyright © 2014-2026 PDF Technologies, Inc. All Rights Reserved.
 * <p>
 * THIS SOURCE CODE AND ANY ACCOMPANYING DOCUMENTATION ARE PROTECTED BY INTERNATIONAL COPYRIGHT LAW
 * AND MAY NOT BE RESOLD OR REDISTRIBUTED. USAGE IS BOUND TO THE ComPDFKit LICENSE AGREEMENT.
 * UNAUTHORIZED REPRODUCTION OR DISTRIBUTION IS SUBJECT TO CIVIL AND CRIMINAL PENALTIES.
 * This notice may not be removed from this file.
 */

package com.compdfkit.pdfviewer.home.compare;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.compdfkit.core.compare.CPDFCompareResult;
import com.compdfkit.core.document.CPDFDocument;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Immutable result of one {@link CompareRunner#run} call.
 * <p>
 * A failure never carries "no differences": {@link Status#NO_DIFFERENCE} is only produced when
 * every compared page pair came back empty and both documents have the same page count.
 */
public final class CompareOutcome {

    public enum Status {
        /** At least one difference was reported, or the page counts differ. */
        DIFFERENT,
        /** Same page count and every compared page pair returned no result in any group. */
        NO_DIFFERENCE,
        /** The comparison could not be completed; nothing can be said about differences. */
        FAILED
    }

    public enum Failure {
        NONE,
        /** The license in use does not include the COMPARE ability. */
        LICENSE,
        /** The bundled sample documents could not be copied out of the APK. */
        ASSET,
        /** The old document could not be opened; see {@link #getOpenError()}. */
        OPEN_OLD,
        /** The new document could not be opened; see {@link #getOpenError()}. */
        OPEN_NEW,
        /** {@code CPDFDocument#createCompare} returned null. */
        CREATE_COMPARE,
        /** {@code CPDFCompare#doCompare} returned null for {@link #getFailedPageIndex()}. */
        COMPARE_NULL,
        /** An exception was thrown; see {@link #getErrorMessage()}. */
        EXCEPTION
    }

    /** The five result groups reported by {@code CPDFCompareResults}. */
    public enum Group {
        TEXT, IMAGE, ANNOT, PATH, SHADING
    }

    /** One reported difference. Page indexes are 0-based. */
    public static final class Entry {
        public final Group group;
        public final CPDFCompareResult.CompResType type;
        public final int typeValue;
        public final int oldPageIndex;
        public final int newPageIndex;

        Entry(Group group, CPDFCompareResult.CompResType type, int typeValue,
              int oldPageIndex, int newPageIndex) {
            this.group = group;
            this.type = type;
            this.typeValue = typeValue;
            this.oldPageIndex = oldPageIndex;
            this.newPageIndex = newPageIndex;
        }
    }

    private final Status status;
    private final Failure failure;
    @Nullable
    private final CPDFDocument.PDFDocumentError openError;
    private final int failedPageIndex;
    @Nullable
    private final String errorMessage;
    private final int oldPageCount;
    private final int newPageCount;
    private final int comparedPageCount;
    private final List<Entry> entries;
    @Nullable
    private final String resultPath;

    private CompareOutcome(Status status, Failure failure,
                           @Nullable CPDFDocument.PDFDocumentError openError, int failedPageIndex,
                           @Nullable String errorMessage, int oldPageCount, int newPageCount,
                           int comparedPageCount, List<Entry> entries,
                           @Nullable String resultPath) {
        this.status = status;
        this.failure = failure;
        this.openError = openError;
        this.failedPageIndex = failedPageIndex;
        this.errorMessage = errorMessage;
        this.oldPageCount = oldPageCount;
        this.newPageCount = newPageCount;
        this.comparedPageCount = comparedPageCount;
        this.entries = Collections.unmodifiableList(new ArrayList<>(entries));
        this.resultPath = resultPath;
    }

    static CompareOutcome failed(Failure failure, @Nullable CPDFDocument.PDFDocumentError openError,
                                 int failedPageIndex, @Nullable String errorMessage) {
        return new CompareOutcome(Status.FAILED, failure, openError, failedPageIndex, errorMessage,
                0, 0, 0, Collections.<Entry>emptyList(), null);
    }

    static CompareOutcome completed(int oldPageCount, int newPageCount, int comparedPageCount,
                                    List<Entry> entries, @Nullable String resultPath) {
        boolean different = !entries.isEmpty() || oldPageCount != newPageCount;
        return new CompareOutcome(different ? Status.DIFFERENT : Status.NO_DIFFERENCE,
                Failure.NONE, null, -1, null, oldPageCount, newPageCount, comparedPageCount,
                entries, resultPath);
    }

    @NonNull
    public Status getStatus() {
        return status;
    }

    @NonNull
    public Failure getFailure() {
        return failure;
    }

    @Nullable
    public CPDFDocument.PDFDocumentError getOpenError() {
        return openError;
    }

    public int getFailedPageIndex() {
        return failedPageIndex;
    }

    @Nullable
    public String getErrorMessage() {
        return errorMessage;
    }

    public int getOldPageCount() {
        return oldPageCount;
    }

    public int getNewPageCount() {
        return newPageCount;
    }

    public int getComparedPageCount() {
        return comparedPageCount;
    }

    public boolean isPageCountDifferent() {
        return oldPageCount != newPageCount;
    }

    /**
     * The generated document (pages alternate old / new, differences highlighted), or null when
     * {@code generateNewDoc} did not produce it. Always null for {@link Status#FAILED}.
     */
    @Nullable
    public String getResultPath() {
        return resultPath;
    }

    @NonNull
    public List<Entry> getEntries() {
        return entries;
    }

    public int countOf(Group group) {
        int count = 0;
        for (Entry entry : entries) {
            if (entry.group == group) {
                count++;
            }
        }
        return count;
    }
}
