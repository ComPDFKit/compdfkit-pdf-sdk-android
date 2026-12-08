package com.compdfkit.samples.samples;

import android.graphics.RectF;

import com.compdfkit.core.annotation.CPDFAnnotation;
import com.compdfkit.core.annotation.CPDFStampAnnotation;
import com.compdfkit.core.document.CPDFDocument;
import com.compdfkit.core.page.CPDFPage;
import com.compdfkit.samples.PDFSamples;
import com.compdfkit.samples.R;
import com.compdfkit.samples.util.OutputListener;

import org.json.JSONObject;

import java.io.File;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public final class AnnotationApiSample extends PDFSamples {

    public enum Scenario { SHARING, DATA_AND_FLAGS }

    private static final String STATUS = "status";
    private static final String DRAFT = "draft";
    private static final String APPROVED = "approved";
    private static final String COPY = "independent-copy";

    private final Scenario scenario;
    private volatile List<String> sharingPreviewFiles = Collections.emptyList();

    public AnnotationApiSample(Scenario scenario) {
        this.scenario = scenario;
        boolean sharing = scenario == Scenario.SHARING;
        setTitle(sharing ? R.string.annotation_sharing_title : R.string.annotation_data_flags_title);
        setDescription(sharing ? R.string.annotation_sharing_desc : R.string.annotation_data_flags_desc);
    }

    public boolean usesSharingPreview() {
        return scenario == Scenario.SHARING;
    }

    public List<String> getSharingPreviewFiles() {
        return sharingPreviewFiles;
    }

    public void clearSharingPreviewFiles() {
        sharingPreviewFiles = Collections.emptyList();
    }

    @Override
    protected synchronized void run(OutputListener outputListener) {
        clearSharingPreviewFiles();
        super.run(outputListener);
        printHead();
        CPDFDocument document = null;
        CPDFDocument reopened = null;
        try {
            File directory = outputDir();
            verify(directory != null && directory.isDirectory(), R.string.annotation_sample_directory_ready);
            File before = new File(directory, "AnnotationSharingBefore.pdf");
            File output = new File(directory, usesSharingPreview()
                    ? "AnnotationSharingAfter.pdf" : "AnnotationDataAndFlags.pdf");
            document = CPDFDocument.createDocument(context);
            verify(document != null && document.isValid(), R.string.annotation_sample_document_created);
            addPage(document, 0);
            if (scenario == Scenario.SHARING) {
                addPage(document, 1);
                addPage(document, 2);
            }
            CPDFPage first = document.pageAtIndex(0);
            CPDFStampAnnotation stamp = (CPDFStampAnnotation) first.addAnnot(CPDFAnnotation.Type.STAMP);
            verify(stamp != null, R.string.annotation_sample_stamp_created);
            verify(stamp.setStandardStamp(CPDFStampAnnotation.StandardStamp.APPROVED)
                    && stamp.setRect(new RectF(60, 780, 260, 720)) && stamp.updateAp(),
                    R.string.annotation_sample_appearance_created);

            int expectedFlags = 0;
            if (usesSharingPreview()) {
                demonstrateSharing(document, first, stamp, before);
            } else {
                expectedFlags = demonstrateDataAndFlags(stamp);
            }

            verify(document.saveAs(output.getAbsolutePath(), false, true), R.string.annotation_sample_saved);
            document.close();
            document = null;

            reopened = new CPDFDocument(context);
            verify(reopened.open(output.getAbsolutePath())
                    == CPDFDocument.PDFDocumentError.PDFDocumentErrorSuccess, R.string.annotation_sample_reopened);
            if (usesSharingPreview()) {
                verifySharingAfter(reopened);
                verifySharingBefore(before);
                sharingPreviewFiles = Collections.unmodifiableList(
                        Arrays.asList(before.getAbsolutePath(), output.getAbsolutePath()));
            } else {
                CPDFAnnotation saved = onlyAnnotation(reopened.pageAtIndex(0));
                verify(APPROVED.equals(status(saved)), R.string.annotation_sample_json_round_trip);
                verify(saved.getFlags() == expectedFlags, R.string.annotation_sample_flags_round_trip);
                addFileList(output.getAbsolutePath());
            }
            printFooter();
        } catch (Exception error) {
            outputListener.println(context.getString(R.string.annotation_sample_failed, error.getLocalizedMessage()));
            printDividingLine();
        } finally {
            if (reopened != null) {
                reopened.close();
            }
            if (document != null) {
                document.close();
            }
        }
    }

    private void demonstrateSharing(CPDFDocument document, CPDFPage first, CPDFAnnotation source, File before)
            throws Exception {
        CPDFPage second = document.pageAtIndex(1);
        CPDFPage third = document.pageAtIndex(2);
        setStatus(source, DRAFT);
        CPDFAnnotation reference = second.addAnnotReference(source);
        verify(reference != null, R.string.annotation_sample_reference_added);
        CPDFAnnotation copy = first.copyAnnot(source, third);
        verify(copy != null && copy.setName(COPY), R.string.annotation_sample_copy_created);

        setStatus(source, APPROVED);
        verify(APPROVED.equals(status(reference)) && DRAFT.equals(status(copy)),
                R.string.annotation_sample_shared_only);
        setStatus(copy, COPY);
        verify(APPROVED.equals(status(source)) && APPROVED.equals(status(reference)),
                R.string.annotation_sample_copy_only);

        verify(document.saveAs(before.getAbsolutePath(), false, true), R.string.annotation_sharing_before_saved);
        verify(second.removeAnnotReference(reference) && second.getAnnotations().isEmpty()
                && APPROVED.equals(status(source)) && COPY.equals(status(copy)),
                R.string.annotation_sample_reference_removed);
    }

    private int demonstrateDataAndFlags(CPDFAnnotation annotation) throws Exception {
        setStatus(annotation, APPROVED);
        verify(annotation.setPrint(true), R.string.annotation_sample_print_set);
        int baseline = annotation.getFlags();
        int lockedContents = CPDFAnnotation.Flags.PDFAnnotationFlagLockedContents;
        verify(annotation.addFlags(lockedContents) && annotation.hasFlags(lockedContents)
                && annotation.getFlags() == (baseline | lockedContents), R.string.annotation_sample_flag_added);
        int expected = baseline & ~lockedContents;
        verify(annotation.removeFlags(lockedContents) && !annotation.hasFlags(lockedContents)
                && annotation.isPrint() && annotation.getFlags() == expected, R.string.annotation_sample_flag_removed);
        verify(annotation.setLockedContents(true) && annotation.getFlags() == (expected | lockedContents),
                R.string.annotation_sample_flag_final);
        return expected | lockedContents;
    }

    private void verifySharingBefore(File before) {
        CPDFDocument document = new CPDFDocument(context);
        try {
            verify(document.open(before.getAbsolutePath()) == CPDFDocument.PDFDocumentError.PDFDocumentErrorSuccess,
                    R.string.annotation_sample_reopened);
            verify(document.getPageCount() == 3, R.string.annotation_sample_three_pages);
            CPDFAnnotation source = onlyAnnotation(document.pageAtIndex(0));
            CPDFAnnotation reference = onlyAnnotation(document.pageAtIndex(1));
            CPDFAnnotation copy = onlyAnnotation(document.pageAtIndex(2));
            verify(source.equal(reference) && !source.equal(copy)
                    && APPROVED.equals(status(source)) && APPROVED.equals(status(reference))
                    && COPY.equals(status(copy)), R.string.annotation_sharing_before_verified);
        } finally {
            document.close();
        }
    }

    private void verifySharingAfter(CPDFDocument document) {
        verify(document.getPageCount() == 3, R.string.annotation_sample_three_pages);
        verify(APPROVED.equals(status(onlyAnnotation(document.pageAtIndex(0))))
                && document.pageAtIndex(1).getAnnotations().isEmpty()
                && COPY.equals(status(onlyAnnotation(document.pageAtIndex(2)))),
                R.string.annotation_sample_sharing_round_trip);
    }

    private void addPage(CPDFDocument document, int index) {
        CPDFPage page = document.insertBlankPage(index, 595, 842);
        verify(page != null, R.string.annotation_sample_page_created);
    }

    private CPDFAnnotation onlyAnnotation(CPDFPage page) {
        List<CPDFAnnotation> annotations = page.getAnnotations();
        verify(annotations.size() == 1, R.string.annotation_sample_one_annotation);
        return annotations.get(0);
    }

    private void setStatus(CPDFAnnotation annotation, String status) throws Exception {
        verify(annotation.setCustomData(new JSONObject().put(STATUS, status)),
                R.string.annotation_sample_json_written);
    }

    private static String status(CPDFAnnotation annotation) {
        JSONObject data = annotation.getCustomData();
        return data == null ? "" : data.optString(STATUS);
    }

    private void verify(boolean condition, int message) {
        String text = context.getString(message);
        if (!condition) {
            throw new IllegalStateException(text);
        }
        outputListener.println(text);
    }
}
