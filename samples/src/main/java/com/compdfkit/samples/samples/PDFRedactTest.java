/**
 * Copyright © 2014-2026 PDF Technologies, Inc. All Rights Reserved.
 * <p>
 * THIS SOURCE CODE AND ANY ACCOMPANYING DOCUMENTATION ARE PROTECTED BY INTERNATIONAL COPYRIGHT LAW
 * AND MAY NOT BE RESOLD OR REDISTRIBUTED. USAGE IS BOUND TO THE ComPDFKit LICENSE AGREEMENT.
 * UNAUTHORIZED REPRODUCTION OR DISTRIBUTION IS SUBJECT TO CIVIL AND CRIMINAL PENALTIES.
 * This notice may not be removed from this file.
 */

package com.compdfkit.samples.samples;

import android.graphics.Color;
import android.graphics.RectF;

import com.compdfkit.core.annotation.CPDFAnnotation;
import com.compdfkit.core.annotation.CPDFRedactAnnotation;
import com.compdfkit.core.annotation.CPDFTextAttribute;
import com.compdfkit.core.common.CPDFDocumentException;
import com.compdfkit.core.document.CPDFDocument;
import com.compdfkit.core.document.CPDFRedaction;
import com.compdfkit.core.page.CPDFPage;
import com.compdfkit.core.page.CPDFTextPage;
import com.compdfkit.core.page.CPDFTextRange;
import com.compdfkit.samples.PDFSamples;
import com.compdfkit.samples.R;
import com.compdfkit.samples.util.FileUtils;
import com.compdfkit.samples.util.OutputListener;

import java.io.File;


public class PDFRedactTest extends PDFSamples {

    public PDFRedactTest() {
        setTitle(R.string.redact_test_title);
        setDescription(R.string.redact_test_desc);
    }

    @Override
    protected void run(OutputListener outputListener) {
        super.run(outputListener);
        printHead();
        outputListener.println();
        outputListener.println("The text need to be redact is : Page1");
        outputListener.println("Text in the redacted area is :");

        CPDFDocument document = new CPDFDocument(context);
        document.open(FileUtils.getAssetsTempFile(context, "CommonFivePage.pdf"));
        CPDFPage pdfPage = document.pageAtIndex(0);
        CPDFRedactAnnotation redactAnnotation = (CPDFRedactAnnotation) pdfPage.addAnnot(CPDFAnnotation.Type.REDACT);
        RectF pageSize = pdfPage.getSize();
        RectF insertRect = new RectF(300F, 240F, 400F, 320F);
        //coordinate conversion
        insertRect = pdfPage.convertRectToPage(false, pageSize.width(), pageSize.height(), insertRect);

        redactAnnotation.setRect(insertRect);
        CPDFTextAttribute textAttribute = new CPDFTextAttribute(
                CPDFTextAttribute.FontNameHelper.obtainFontName(CPDFTextAttribute.FontNameHelper.FontType.Helvetica, false, false), 14, Color.YELLOW);
        redactAnnotation.setTextDa(textAttribute);
        redactAnnotation.setFillColor(Color.RED);
        redactAnnotation.setOverLayText("REDACTED");
        redactAnnotation.updateAp();
        redactAnnotation.applyRedaction();
        File resultsFile = new File(outputDir(), "RedactTest/RedactTest.pdf");
        saveSamplePDF(document, resultsFile, false);
        outputListener.println("Done. Results saved in RedactTest.pdf");
        printDividingLine();
        searchMarkApplyRedaction();
        eraseRegion();
        printFooter();
    }

    /**
     * The 3.3.0 redaction workflow: search the text, review the matches, turn them into pending
     * redaction marks, apply them, save to a new file and verify the saved copy.
     * <ul>
     *     <li>{@link CPDFRedaction#mark} only creates pending marks; nothing is removed until
     *     {@link CPDFRedaction#apply} runs. Applying cannot be undone.</li>
     *     <li>{@link CPDFRedaction#saveToNewFile} refuses to overwrite the source or an existing file.</li>
     *     <li>Page indices in {@link CPDFRedaction.SearchOptions} are zero-based and inclusive;
     *     {@code -1} as the last page means "up to the final page".</li>
     * </ul>
     */
    private void searchMarkApplyRedaction() {
        outputListener.println();
        outputListener.println("Samples 2 : Search, mark, apply and verify with CPDFRedaction");

        CPDFDocument document = new CPDFDocument(context);
        document.open(sourceCopy("RedactTest_Source_SearchMarkApply.pdf"));
        if (!document.isValid()) {
            outputListener.println("FAIL : could not open CommonFivePage.pdf");
            return;
        }
        File resultsFile = new File(outputDir(), "RedactTest/RedactTest_SearchMarkApply.pdf");
        String keyword;
        CPDFRedaction.SearchOptions keywordOptions;
        try {
            // Regex search with one of the built-in patterns. The sample file may contain none.
            String emailPattern = CPDFRedaction.getCommonPattern(CPDFRedaction.CommonPattern.EMAIL);
            CPDFRedaction.SearchOptions regexOptions = new CPDFRedaction.SearchOptions(
                    CPDFRedaction.MatchMode.REGEX, false, false, 0, -1, "email");
            CPDFRedaction.SearchResult emails = CPDFRedaction.search(document, emailPattern, regexOptions);
            outputListener.println("Regex search with CommonPattern.EMAIL : "
                    + (emails.isSuccess() ? emails.matches.size() + " match(es)" : "failed, " + emails.error));

            // Literal, case sensitive, whole word search on the first page only.
            keyword = pickKeyword(document, 0);
            if (keyword == null) {
                outputListener.println("FAIL : no word found on page 1 to redact");
                return;
            }
            keywordOptions = new CPDFRedaction.SearchOptions(
                    CPDFRedaction.MatchMode.LITERAL, true, false, 0, 0, "keyword");
            CPDFRedaction.SearchResult hits = CPDFRedaction.search(document, keyword, keywordOptions);
            if (!hits.isSuccess() || hits.matches.isEmpty()) {
                outputListener.println("FAIL : search \"" + keyword + "\" returned no match, " + hits.error);
                return;
            }
            outputListener.println("Search \"" + keyword + "\" on page 1 : " + hits.matches.size() + " match(es)");

            // Black fill, red outline, overlay text. Components are RGB values in [0, 1].
            CPDFRedaction.MarkStyle style = new CPDFRedaction.MarkStyle(0F, 0F, 0F, 1F, 0F, 0F, "REDACTED");
            // The last argument is the coverage ratio in (0, 1] used to de-duplicate against
            // existing redaction marks.
            CPDFRedaction.MarkResult marks = CPDFRedaction.mark(document, hits, style, 1F);
            outputListener.println("Pending redaction marks created : " + marks.annotationsCreated
                    + ", skipped : " + marks.skippedRegions.size());

            CPDFRedaction.ApplyResult applied = CPDFRedaction.apply(document, new CPDFRedaction.ApplyOptions());
            if (!applied.isSuccess()) {
                outputListener.println("FAIL : apply, " + applied.errorCode + " " + applied.error
                        + ", failed pages " + applied.failedPages);
                return;
            }
            outputListener.println("Redactions applied on " + applied.pagesApplied + " of "
                    + applied.pagesTotal + " page(s)");

            resultsFile.getParentFile().mkdirs();
            if (resultsFile.exists()) {
                resultsFile.delete();
            }
            CPDFRedaction.SaveResult saved = CPDFRedaction.saveToNewFile(document, resultsFile);
            if (!saved.isSuccess()) {
                outputListener.println("FAIL : saveToNewFile, " + saved.errorCode + " " + saved.error);
                return;
            }
        } finally {
            document.close();
        }

        CPDFDocument reopened = new CPDFDocument(context);
        reopened.open(resultsFile.getAbsolutePath());
        try {
            CPDFRedaction.VerificationResult verification =
                    CPDFRedaction.verify(reopened, keyword, keywordOptions);
            if (verification.isClean()) {
                outputListener.println("PASS : reopened copy has no remaining \"" + keyword + "\"");
                addFileList(resultsFile.getAbsolutePath());
                outputListener.println("Done. Results saved in RedactTest_SearchMarkApply.pdf");
            } else {
                outputListener.println("FAIL : " + verification.remainingMatches.size()
                        + " match(es) remain after reopening " + verification.error);
            }
        } finally {
            reopened.close();
        }
        printDividingLine();
    }

    /**
     * Erases the page content inside a rectangle with {@link CPDFPage#eraseContent(RectF)}.
     * <ul>
     *     <li>The rectangle is in PDF page space, the same space as annotation rectangles.</li>
     *     <li>Every text run, path or image that intersects the rectangle is removed whole, so
     *     the erased area can be larger than the rectangle.</li>
     *     <li>Annotations and form fields are kept. This is not a secure redaction: use
     *     {@link CPDFRedaction} when hidden content must go as well.</li>
     * </ul>
     */
    private void eraseRegion() {
        outputListener.println();
        outputListener.println("Samples 3 : Erase the page content inside a rectangle");

        CPDFDocument document = new CPDFDocument(context);
        document.open(sourceCopy("RedactTest_Source_EraseRegion.pdf"));
        if (!document.isValid()) {
            outputListener.println("FAIL : could not open CommonFivePage.pdf");
            return;
        }
        File resultsFile = new File(outputDir(), "RedactTest/RedactTest_EraseRegion.pdf");
        String keyword;
        CPDFRedaction.SearchOptions options = new CPDFRedaction.SearchOptions(
                CPDFRedaction.MatchMode.LITERAL, true, false, 0, 0, "erase");
        int before;
        try {
            keyword = pickKeyword(document, 0);
            if (keyword == null) {
                outputListener.println("FAIL : no word found on page 1 to erase");
                return;
            }
            CPDFRedaction.SearchResult hits = CPDFRedaction.search(document, keyword, options);
            if (!hits.isSuccess() || hits.matches.isEmpty()) {
                outputListener.println("FAIL : search \"" + keyword + "\" returned no match, " + hits.error);
                return;
            }
            before = hits.matches.size();
            // The match quads are in PDF page points, which is the space eraseContent expects.
            RectF eraseRect = boundsOf(hits.matches.get(0).getQuadPoints());
            outputListener.println("Erase the area of the first \"" + keyword + "\" : " + eraseRect.toShortString());

            boolean erased = document.pageAtIndex(0).eraseContent(eraseRect);
            outputListener.println("eraseContent returned " + erased);
            if (!erased) {
                outputListener.println("FAIL : eraseContent did not complete");
                return;
            }
            resultsFile.getParentFile().mkdirs();
            if (!document.saveAs(resultsFile.getAbsolutePath(), false)) {
                outputListener.println("FAIL : could not save RedactTest_EraseRegion.pdf");
                return;
            }
        } catch (CPDFDocumentException e) {
            outputListener.println("FAIL : could not save RedactTest_EraseRegion.pdf, " + e.getMessage());
            return;
        } finally {
            document.close();
        }

        CPDFDocument reopened = new CPDFDocument(context);
        reopened.open(resultsFile.getAbsolutePath());
        try {
            CPDFRedaction.SearchResult after = CPDFRedaction.search(reopened, keyword, options);
            int remaining = after.isSuccess() ? after.matches.size() : -1;
            if (remaining >= 0 && remaining < before) {
                outputListener.println("PASS : \"" + keyword + "\" on page 1 : " + before + " -> " + remaining
                        + " after reopening");
                addFileList(resultsFile.getAbsolutePath());
                outputListener.println("Done. Results saved in RedactTest_EraseRegion.pdf");
            } else {
                outputListener.println("FAIL : \"" + keyword + "\" on page 1 : " + before + " -> " + remaining
                        + " after reopening");
            }
        } finally {
            reopened.close();
        }
        printDividingLine();
    }

    /**
     * Copies CommonFivePage.pdf to its own cache file, so the document opened by sample 1 keeps
     * its file and every sample works on an untouched source.
     */
    private String sourceCopy(String saveName) {
        return FileUtils.copyFileFromAssets(context, "CommonFivePage.pdf",
                context.getCacheDir().getAbsolutePath(), saveName, true);
    }

    /** Returns the first word of at least four letters on the page, or null. */
    private String pickKeyword(CPDFDocument document, int pageIndex) {
        CPDFTextPage textPage = document.pageAtIndex(pageIndex).getTextPage();
        if (textPage == null || !textPage.isValid() || textPage.getCountChars() <= 0) {
            return null;
        }
        String text = textPage.getText(new CPDFTextRange(0, textPage.getCountChars()));
        if (text == null) {
            return null;
        }
        for (String word : text.split("[^A-Za-z]+")) {
            if (word.length() >= 4) {
                return word;
            }
        }
        return null;
    }

    /** Bounding rectangle of quad points given as x,y pairs; top is above bottom (PDF space). */
    private RectF boundsOf(float[] quadPoints) {
        float left = Float.MAX_VALUE, bottom = Float.MAX_VALUE;
        float right = -Float.MAX_VALUE, top = -Float.MAX_VALUE;
        for (int i = 0; i + 1 < quadPoints.length; i += 2) {
            left = Math.min(left, quadPoints[i]);
            right = Math.max(right, quadPoints[i]);
            bottom = Math.min(bottom, quadPoints[i + 1]);
            top = Math.max(top, quadPoints[i + 1]);
        }
        return new RectF(left, top, right, bottom);
    }
}
