/**
 * Copyright © 2014-2026 PDF Technologies, Inc. All Rights Reserved.
 *
 *
 * THIS SOURCE CODE AND ANY ACCOMPANYING DOCUMENTATION ARE PROTECTED BY INTERNATIONAL COPYRIGHT LAW
 * AND MAY NOT BE RESOLD OR REDISTRIBUTED. USAGE IS BOUND TO THE ComPDFKit LICENSE AGREEMENT.
 * UNAUTHORIZED REPRODUCTION OR DISTRIBUTION IS SUBJECT TO CIVIL AND CRIMINAL PENALTIES.
 * This notice may not be removed from this file.
 */
package com.compdfkit.samples.samples

import android.graphics.Color
import android.graphics.RectF
import com.compdfkit.core.annotation.CPDFAnnotation
import com.compdfkit.core.annotation.CPDFRedactAnnotation
import com.compdfkit.core.annotation.CPDFTextAttribute
import com.compdfkit.core.common.CPDFDocumentException
import com.compdfkit.core.document.CPDFDocument
import com.compdfkit.core.document.CPDFRedaction
import com.compdfkit.core.page.CPDFTextRange
import com.compdfkit.samples.PDFSamples
import com.compdfkit.samples.R
import com.compdfkit.samples.util.FileUtils
import com.compdfkit.samples.util.FileUtils.getAssetsTempFile
import com.compdfkit.samples.util.OutputListener
import java.io.File

class PDFRedactTest : PDFSamples() {
    init {
        setTitle(R.string.redact_test_title)
        setDescription(R.string.redact_test_desc)
    }

    override fun run(outputListener: OutputListener?) {
        super.run(outputListener)
        printHead()
        outputListener?.println()
        outputListener?.println("The text need to be redact is : Page1")
        outputListener?.println("Text in the redacted area is :")
        val document = CPDFDocument(context())
        document.open(getAssetsTempFile(context(), "CommonFivePage.pdf"))
        val pdfPage = document.pageAtIndex(0)
        val redactAnnotation = pdfPage.addAnnot(CPDFAnnotation.Type.REDACT) as CPDFRedactAnnotation
        val pageSize = pdfPage.size
        redactAnnotation.rect = kotlin.run {
            val insertRect = RectF(300F, 240F, 400F, 320F)
            //coordinate conversion
            pdfPage.convertRectToPage(false, pageSize.width(), pageSize.height(), insertRect)
        }
        val textAttribute = CPDFTextAttribute(
                CPDFTextAttribute.FontNameHelper.obtainFontName(CPDFTextAttribute.FontNameHelper.FontType.Helvetica, false, false), 14f, Color.YELLOW)
        redactAnnotation.textDa = textAttribute
        redactAnnotation.fillColor = Color.RED
        redactAnnotation.overLayText = "REDACTED"
        redactAnnotation.updateAp()
        redactAnnotation.applyRedaction()
        val resultsFile = File(outputDir(), "RedactTest/RedactTest.pdf")
        saveSamplePDF(document, resultsFile, false)
        outputListener?.println("Done. Results saved in RedactTest.pdf")
        printDividingLine()
        searchMarkApplyRedaction()
        eraseRegion()
        printFooter()
    }

    /**
     * The 3.3.0 redaction workflow: search the text, review the matches, turn them into pending
     * redaction marks, apply them, save to a new file and verify the saved copy.
     *  - [CPDFRedaction.mark] only creates pending marks; nothing is removed until
     *    [CPDFRedaction.apply] runs. Applying cannot be undone.
     *  - [CPDFRedaction.saveToNewFile] refuses to overwrite the source or an existing file.
     *  - Page indices in [CPDFRedaction.SearchOptions] are zero-based and inclusive; `-1` as the
     *    last page means "up to the final page".
     */
    private fun searchMarkApplyRedaction() {
        outputListener?.println()
        outputListener?.println("Samples 2 : Search, mark, apply and verify with CPDFRedaction")

        val document = CPDFDocument(context())
        document.open(sourceCopy("RedactTest_Source_SearchMarkApply.pdf"))
        if (!document.isValid) {
            outputListener?.println("FAIL : could not open CommonFivePage.pdf")
            return
        }
        val resultsFile = File(outputDir(), "RedactTest/RedactTest_SearchMarkApply.pdf")
        // Literal, case sensitive, whole word search on the first page only.
        val keywordOptions = CPDFRedaction.SearchOptions(
            CPDFRedaction.MatchMode.LITERAL, true, false, 0, 0, "keyword"
        )
        val keyword = pickKeyword(document, 0) ?: run {
            outputListener?.println("FAIL : no word found on page 1 to redact")
            document.close()
            return
        }
        try {
            // Regex search with one of the built-in patterns. The sample file may contain none.
            val emailPattern = CPDFRedaction.getCommonPattern(CPDFRedaction.CommonPattern.EMAIL)
            val regexOptions = CPDFRedaction.SearchOptions(
                CPDFRedaction.MatchMode.REGEX, false, false, 0, -1, "email"
            )
            val emails = CPDFRedaction.search(document, emailPattern, regexOptions)
            outputListener?.println(
                "Regex search with CommonPattern.EMAIL : " +
                    if (emails.isSuccess) "${emails.matches.size} match(es)" else "failed, ${emails.error}"
            )

            val hits = CPDFRedaction.search(document, keyword, keywordOptions)
            if (!hits.isSuccess || hits.matches.isEmpty()) {
                outputListener?.println("FAIL : search \"$keyword\" returned no match, ${hits.error}")
                return
            }
            outputListener?.println("Search \"$keyword\" on page 1 : ${hits.matches.size} match(es)")

            // Black fill, red outline, overlay text. Components are RGB values in [0, 1].
            val style = CPDFRedaction.MarkStyle(0F, 0F, 0F, 1F, 0F, 0F, "REDACTED")
            // The last argument is the coverage ratio in (0, 1] used to de-duplicate against
            // existing redaction marks.
            val marks = CPDFRedaction.mark(document, hits, style, 1F)
            outputListener?.println(
                "Pending redaction marks created : ${marks.annotationsCreated}, skipped : ${marks.skippedRegions.size}"
            )

            val applied = CPDFRedaction.apply(document, CPDFRedaction.ApplyOptions())
            if (!applied.isSuccess) {
                outputListener?.println(
                    "FAIL : apply, ${applied.errorCode} ${applied.error}, failed pages ${applied.failedPages}"
                )
                return
            }
            outputListener?.println("Redactions applied on ${applied.pagesApplied} of ${applied.pagesTotal} page(s)")

            resultsFile.parentFile?.mkdirs()
            if (resultsFile.exists()) {
                resultsFile.delete()
            }
            val saved = CPDFRedaction.saveToNewFile(document, resultsFile)
            if (!saved.isSuccess) {
                outputListener?.println("FAIL : saveToNewFile, ${saved.errorCode} ${saved.error}")
                return
            }
        } finally {
            document.close()
        }

        val reopened = CPDFDocument(context())
        reopened.open(resultsFile.absolutePath)
        try {
            val verification = CPDFRedaction.verify(reopened, keyword, keywordOptions)
            if (verification.isClean) {
                outputListener?.println("PASS : reopened copy has no remaining \"$keyword\"")
                addFileList(resultsFile.absolutePath)
                outputListener?.println("Done. Results saved in RedactTest_SearchMarkApply.pdf")
            } else {
                outputListener?.println(
                    "FAIL : ${verification.remainingMatches.size} match(es) remain after reopening ${verification.error}"
                )
            }
        } finally {
            reopened.close()
        }
        printDividingLine()
    }

    /**
     * Erases the page content inside a rectangle with `CPDFPage.eraseContent(RectF)`.
     *  - The rectangle is in PDF page space, the same space as annotation rectangles.
     *  - Every text run, path or image that intersects the rectangle is removed whole, so the
     *    erased area can be larger than the rectangle.
     *  - Annotations and form fields are kept. This is not a secure redaction: use
     *    [CPDFRedaction] when hidden content must go as well.
     */
    private fun eraseRegion() {
        outputListener?.println()
        outputListener?.println("Samples 3 : Erase the page content inside a rectangle")

        val document = CPDFDocument(context())
        document.open(sourceCopy("RedactTest_Source_EraseRegion.pdf"))
        if (!document.isValid) {
            outputListener?.println("FAIL : could not open CommonFivePage.pdf")
            return
        }
        val resultsFile = File(outputDir(), "RedactTest/RedactTest_EraseRegion.pdf")
        val options = CPDFRedaction.SearchOptions(
            CPDFRedaction.MatchMode.LITERAL, true, false, 0, 0, "erase"
        )
        val keyword = pickKeyword(document, 0) ?: run {
            outputListener?.println("FAIL : no word found on page 1 to erase")
            document.close()
            return
        }
        var before = 0
        try {
            val hits = CPDFRedaction.search(document, keyword, options)
            if (!hits.isSuccess || hits.matches.isEmpty()) {
                outputListener?.println("FAIL : search \"$keyword\" returned no match, ${hits.error}")
                return
            }
            before = hits.matches.size
            // The match quads are in PDF page points, which is the space eraseContent expects.
            val eraseRect = boundsOf(hits.matches[0].quadPoints)
            outputListener?.println("Erase the area of the first \"$keyword\" : ${eraseRect.toShortString()}")

            val erased = document.pageAtIndex(0).eraseContent(eraseRect)
            outputListener?.println("eraseContent returned $erased")
            if (!erased) {
                outputListener?.println("FAIL : eraseContent did not complete")
                return
            }
            resultsFile.parentFile?.mkdirs()
            if (!document.saveAs(resultsFile.absolutePath, false)) {
                outputListener?.println("FAIL : could not save RedactTest_EraseRegion.pdf")
                return
            }
        } catch (e: CPDFDocumentException) {
            outputListener?.println("FAIL : could not save RedactTest_EraseRegion.pdf, ${e.message}")
            return
        } finally {
            document.close()
        }

        val reopened = CPDFDocument(context())
        reopened.open(resultsFile.absolutePath)
        try {
            val after = CPDFRedaction.search(reopened, keyword, options)
            val remaining = if (after.isSuccess) after.matches.size else -1
            if (remaining in 0 until before) {
                outputListener?.println("PASS : \"$keyword\" on page 1 : $before -> $remaining after reopening")
                addFileList(resultsFile.absolutePath)
                outputListener?.println("Done. Results saved in RedactTest_EraseRegion.pdf")
            } else {
                outputListener?.println("FAIL : \"$keyword\" on page 1 : $before -> $remaining after reopening")
            }
        } finally {
            reopened.close()
        }
        printDividingLine()
    }

    /**
     * Copies CommonFivePage.pdf to its own cache file, so the document opened by sample 1 keeps
     * its file and every sample works on an untouched source.
     */
    private fun sourceCopy(saveName: String): String? = FileUtils.copyFileFromAssets(
        context(), "CommonFivePage.pdf", context().cacheDir.absolutePath, saveName, true
    )

    /** Returns the first word of at least four letters on the page, or null. */
    private fun pickKeyword(document: CPDFDocument, pageIndex: Int): String? {
        val textPage = document.pageAtIndex(pageIndex).textPage
        if (textPage == null || !textPage.isValid || textPage.countChars <= 0) {
            return null
        }
        val text = textPage.getText(CPDFTextRange(0, textPage.countChars)) ?: return null
        return text.split(Regex("[^A-Za-z]+")).firstOrNull { it.length >= 4 }
    }

    /** Bounding rectangle of quad points given as x,y pairs; top is above bottom (PDF space). */
    private fun boundsOf(quadPoints: FloatArray): RectF {
        var left = Float.MAX_VALUE
        var bottom = Float.MAX_VALUE
        var right = -Float.MAX_VALUE
        var top = -Float.MAX_VALUE
        var i = 0
        while (i + 1 < quadPoints.size) {
            left = minOf(left, quadPoints[i])
            right = maxOf(right, quadPoints[i])
            bottom = minOf(bottom, quadPoints[i + 1])
            top = maxOf(top, quadPoints[i + 1])
            i += 2
        }
        return RectF(left, top, right, bottom)
    }
}