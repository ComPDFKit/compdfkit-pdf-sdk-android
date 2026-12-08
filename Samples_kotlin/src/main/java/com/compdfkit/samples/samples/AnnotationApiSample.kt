package com.compdfkit.samples.samples

import android.graphics.RectF
import androidx.annotation.StringRes
import com.compdfkit.core.annotation.CPDFAnnotation
import com.compdfkit.core.annotation.CPDFStampAnnotation
import com.compdfkit.core.document.CPDFDocument
import com.compdfkit.core.page.CPDFPage
import com.compdfkit.samples.PDFSamples
import com.compdfkit.samples.R
import com.compdfkit.samples.util.OutputListener
import org.json.JSONObject
import java.io.File

class AnnotationApiSample(private val scenario: Scenario) : PDFSamples() {

    enum class Scenario { SHARING, DATA_AND_FLAGS }

    val usesSharingPreview: Boolean get() = scenario == Scenario.SHARING

    @Volatile
    var sharingPreviewFiles: List<String> = emptyList()
        private set

    init {
        val sharing = scenario == Scenario.SHARING
        setTitle(if (sharing) R.string.annotation_sharing_title else R.string.annotation_data_flags_title)
        setDescription(if (sharing) R.string.annotation_sharing_desc else R.string.annotation_data_flags_desc)
    }

    fun clearSharingPreviewFiles() {
        sharingPreviewFiles = emptyList()
    }

    @Synchronized
    override fun run(outputListener: OutputListener?) {
        clearSharingPreviewFiles()
        super.run(outputListener)
        printHead()
        try {
            val directory = verified(outputDir()?.takeIf { it.isDirectory }, R.string.annotation_sample_directory_ready)
            val before = File(directory, "AnnotationSharingBefore.pdf")
            val output = File(
                directory,
                if (usesSharingPreview) "AnnotationSharingAfter.pdf" else "AnnotationDataAndFlags.pdf"
            )
            val document = verified(
                CPDFDocument.createDocument(context())?.takeIf { it.isValid },
                R.string.annotation_sample_document_created
            )
            val expectedFlags = try {
                addPage(document, 0)
                if (scenario == Scenario.SHARING) {
                    addPage(document, 1)
                    addPage(document, 2)
                }
                val first = document.pageAtIndex(0)
                val stamp = verified(
                    first.addAnnot(CPDFAnnotation.Type.STAMP) as? CPDFStampAnnotation,
                    R.string.annotation_sample_stamp_created
                )
                verify(
                    stamp.setStandardStamp(CPDFStampAnnotation.StandardStamp.APPROVED)
                        && stamp.setRect(RectF(60f, 780f, 260f, 720f)) && stamp.updateAp(),
                    R.string.annotation_sample_appearance_created
                )
                val flags = if (usesSharingPreview) {
                    demonstrateSharing(document, first, stamp, before)
                    0
                } else {
                    demonstrateDataAndFlags(stamp)
                }
                verify(document.saveAs(output.absolutePath, false, true), R.string.annotation_sample_saved)
                flags
            } finally {
                document.close()
            }

            val reopened = CPDFDocument(context())
            try {
                verify(
                    reopened.open(output.absolutePath) == CPDFDocument.PDFDocumentError.PDFDocumentErrorSuccess,
                    R.string.annotation_sample_reopened
                )
                if (usesSharingPreview) {
                    verifySharingAfter(reopened)
                } else {
                    val saved = onlyAnnotation(reopened.pageAtIndex(0))
                    verify(saved.customData?.optString(STATUS) == APPROVED, R.string.annotation_sample_json_round_trip)
                    verify(saved.flags == expectedFlags, R.string.annotation_sample_flags_round_trip)
                }
            } finally {
                reopened.close()
            }
            if (usesSharingPreview) {
                verifySharingBefore(before)
                sharingPreviewFiles = listOf(before.absolutePath, output.absolutePath)
            } else {
                addFileList(output.absolutePath)
            }
            printFooter()
        } catch (error: Exception) {
            outputListener?.println(context().getString(R.string.annotation_sample_failed, error.localizedMessage))
            printDividingLine()
        }
    }

    private fun demonstrateSharing(document: CPDFDocument, first: CPDFPage, source: CPDFAnnotation, before: File) {
        val second = document.pageAtIndex(1)
        val third = document.pageAtIndex(2)
        setStatus(source, DRAFT)
        val reference = verified(second.addAnnotReference(source), R.string.annotation_sample_reference_added)
        val copy = verified(first.copyAnnot(source, third)?.takeIf { it.setName(COPY) },
            R.string.annotation_sample_copy_created)

        setStatus(source, APPROVED)
        verify(status(reference) == APPROVED && status(copy) == DRAFT, R.string.annotation_sample_shared_only)
        setStatus(copy, COPY)
        verify(status(source) == APPROVED && status(reference) == APPROVED, R.string.annotation_sample_copy_only)

        verify(document.saveAs(before.absolutePath, false, true), R.string.annotation_sharing_before_saved)
        verify(
            second.removeAnnotReference(reference) && second.annotations.isEmpty()
                && status(source) == APPROVED && status(copy) == COPY,
            R.string.annotation_sample_reference_removed
        )
    }

    private fun demonstrateDataAndFlags(annotation: CPDFAnnotation): Int {
        setStatus(annotation, APPROVED)
        verify(annotation.setPrint(true), R.string.annotation_sample_print_set)
        val baseline = annotation.flags
        val lockedContents = CPDFAnnotation.Flags.PDFAnnotationFlagLockedContents
        verify(
            annotation.addFlags(lockedContents) && annotation.hasFlags(lockedContents)
                && annotation.flags == (baseline or lockedContents),
            R.string.annotation_sample_flag_added
        )
        val expected = baseline and lockedContents.inv()
        verify(
            annotation.removeFlags(lockedContents) && !annotation.hasFlags(lockedContents)
                && annotation.isPrint && annotation.flags == expected,
            R.string.annotation_sample_flag_removed
        )
        verify(
            annotation.setLockedContents(true) && annotation.flags == (expected or lockedContents),
            R.string.annotation_sample_flag_final
        )
        return expected or lockedContents
    }

    private fun verifySharingBefore(before: File) {
        val document = CPDFDocument(context())
        try {
            verify(
                document.open(before.absolutePath) == CPDFDocument.PDFDocumentError.PDFDocumentErrorSuccess,
                R.string.annotation_sample_reopened
            )
            verify(document.pageCount == 3, R.string.annotation_sample_three_pages)
            val source = onlyAnnotation(document.pageAtIndex(0))
            val reference = onlyAnnotation(document.pageAtIndex(1))
            val copy = onlyAnnotation(document.pageAtIndex(2))
            verify(
                source.equal(reference) && !source.equal(copy)
                    && status(source) == APPROVED && status(reference) == APPROVED && status(copy) == COPY,
                R.string.annotation_sharing_before_verified
            )
        } finally {
            document.close()
        }
    }

    private fun verifySharingAfter(document: CPDFDocument) {
        verify(document.pageCount == 3, R.string.annotation_sample_three_pages)
        verify(
            status(onlyAnnotation(document.pageAtIndex(0))) == APPROVED
                && document.pageAtIndex(1).annotations.isEmpty()
                && status(onlyAnnotation(document.pageAtIndex(2))) == COPY,
            R.string.annotation_sample_sharing_round_trip
        )
    }

    private fun addPage(document: CPDFDocument, index: Int) {
        verify(document.insertBlankPage(index, 595f, 842f) != null, R.string.annotation_sample_page_created)
    }

    private fun onlyAnnotation(page: CPDFPage): CPDFAnnotation {
        val annotations = page.annotations
        verify(annotations.size == 1, R.string.annotation_sample_one_annotation)
        return annotations.first()
    }

    private fun setStatus(annotation: CPDFAnnotation, status: String) {
        verify(annotation.setCustomData(JSONObject().put(STATUS, status)), R.string.annotation_sample_json_written)
    }

    private fun status(annotation: CPDFAnnotation): String? = annotation.customData?.optString(STATUS)

    private fun verify(condition: Boolean, @StringRes message: Int) {
        val text = context().getString(message)
        check(condition) { text }
        outputListener?.println(text)
    }

    private fun <T : Any> verified(value: T?, @StringRes message: Int): T {
        val text = context().getString(message)
        checkNotNull(value) { text }
        outputListener?.println(text)
        return value
    }

    private companion object {
        const val STATUS = "status"
        const val DRAFT = "draft"
        const val APPROVED = "approved"
        const val COPY = "independent-copy"
    }
}
