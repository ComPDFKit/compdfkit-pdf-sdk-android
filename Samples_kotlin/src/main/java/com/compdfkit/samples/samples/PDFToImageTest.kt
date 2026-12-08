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

import android.graphics.Bitmap
import android.graphics.Color
import com.compdfkit.core.document.CPDFDocument
import com.compdfkit.core.page.CPDFProgressiveRenderOptions
import com.compdfkit.core.page.CPDFProgressiveRenderStatus
import com.compdfkit.samples.PDFSamples
import com.compdfkit.samples.R
import com.compdfkit.samples.util.FileUtils.getAssetsTempFile
import com.compdfkit.samples.util.FileUtils.getNameWithoutExtension
import com.compdfkit.samples.util.OutputListener
import com.compdfkit.ui.utils.CPDFBitmapUtils
import java.io.File

class PDFToImageTest : PDFSamples() {
    init {
        setTitle(R.string.pdf_to_image_test_title)
        setDescription(R.string.pdf_to_image_test_desc)
    }

    override fun run(outputListener: OutputListener?) {
        super.run(outputListener)
        printHead()
        outputListener?.println()
        val document = CPDFDocument(context())
        val assetsName = "CommonFivePage.pdf"
        document.open(getAssetsTempFile(context(), assetsName))
        // Render each page of the document as an image
        for (i in 0 until document.pageCount) {
            // page size
            val size = document.getPageSize(i)
            val bitmap = Bitmap.createBitmap(size.width().toInt(), size.height().toInt(), Bitmap.Config.ARGB_8888)
            val success = document.renderPageAtIndex(
                    bitmap,
                    i, size.width().toInt(), size.height().toInt(),
                    0,
                    0, size.width().toInt(), size.height().toInt(),
                    Color.WHITE,
                    255,
                    0,
                    true,
                    true
            )
            if (success) {
                val file = File(outputDir(), "PDFToImageTest/" + getNameWithoutExtension(assetsName) + "/PDFToImageTest" + i + ".png")
                file.parentFile?.mkdirs()
                // save bitmap
                CPDFBitmapUtils.saveBitmap(bitmap, file.absolutePath)
                outputListener?.println("Done.")
                if (file.exists()) {
                    outputListener?.println("Done. Results saved in " + file.name)
                    addFileList(file.absolutePath)
                }
            }
        }
        printDividingLine()
        progressiveRenderSample(document, getNameWithoutExtension(assetsName))
        document.close()
        printFooter()
    }

    /**
     * Renders the first page in time-sliced steps with a progressive render session.
     * Each step renders for about one time slice and returns TO_BE_CONTINUED until the page is
     * complete. Do not modify the page while the session is open: page content changes close it.
     */
    private fun progressiveRenderSample(document: CPDFDocument, outputName: String) {
        outputListener?.println("Progressive render: page 1")
        val page = document.pageAtIndex(0)
        val size = page.size
        val options = CPDFProgressiveRenderOptions.Builder(size.width().toInt(), size.height().toInt())
                .setBackgroundColor(Color.WHITE)
                .setRenderAnnotations(true)
                .setRenderForms(true)
                // render about 4 ms per step
                .setTimeSliceMs(4)
                .build()
        val session = page.startProgressiveRender(options)
        if (session == null) {
            outputListener?.println("FAIL: startProgressiveRender returned null")
            return
        }
        // use {} closes the session; it keeps the page and the document reachable until closed.
        session.use {
            var status = it.start()
            var steps = 1
            while (status == CPDFProgressiveRenderStatus.TO_BE_CONTINUED) {
                // A viewer could show the partial result here with it.copyTo(previewBitmap).
                status = it.continueRender()
                steps++
            }
            outputListener?.println("Render steps: $steps, final status: $status")
            outputListener?.println((if (status == CPDFProgressiveRenderStatus.DONE) "PASS: " else "FAIL: ")
                    + "progressive render finished with DONE")
            if (status == CPDFProgressiveRenderStatus.DONE) {
                val bitmap = it.bitmap ?: return
                val file = File(outputDir(), "PDFToImageTest/$outputName/ProgressiveRender0.png")
                file.parentFile?.mkdirs()
                CPDFBitmapUtils.saveBitmap(bitmap, file.absolutePath)
                bitmap.recycle()
                if (file.exists()) {
                    outputListener?.println("Done. Results saved in " + file.name)
                    addFileList(file.absolutePath)
                }
            }
        }
    }
}