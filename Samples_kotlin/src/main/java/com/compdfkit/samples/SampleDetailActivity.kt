/**
 * Copyright © 2014-2026 PDF Technologies, Inc. All Rights Reserved.
 *
 *
 * THIS SOURCE CODE AND ANY ACCOMPANYING DOCUMENTATION ARE PROTECTED BY INTERNATIONAL COPYRIGHT LAW
 * AND MAY NOT BE RESOLD OR REDISTRIBUTED. USAGE IS BOUND TO THE ComPDFKit LICENSE AGREEMENT.
 * UNAUTHORIZED REPRODUCTION OR DISTRIBUTION IS SUBJECT TO CIVIL AND CRIMINAL PENALTIES.
 * This notice may not be removed from this file.
 */
package com.compdfkit.samples

import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.os.Bundle
import android.widget.ScrollView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatTextView
import androidx.appcompat.widget.Toolbar
import com.compdfkit.samples.samples.AnnotationApiSample
import com.compdfkit.samples.util.FileUtils
import com.compdfkit.samples.util.LoggingOutputListener
import com.google.android.material.button.MaterialButton
import java.io.File

open class SampleDetailActivity : AppCompatActivity() {

    private var pdfSamples: PDFSamples? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.fragment_sample_detail)
        val btnRun = findViewById<MaterialButton>(R.id.btn_run)
        val btnOpenFiles = findViewById<MaterialButton>(R.id.btn_open_files)
        val logTextView = findViewById<AppCompatTextView>(R.id.tv_logging)
        val scrollView = findViewById<ScrollView>(R.id.scroll_view)
        val tvDescription = findViewById<AppCompatTextView>(R.id.tv_description)
        val toolBar = findViewById<Toolbar>(R.id.tool_bar)
        toolBar.setNavigationOnClickListener {
            onBackPressed()
        }
        val outputListener = LoggingOutputListener(logTextView, scrollView)
        if (intent.hasExtra(EXTRA_SAMPLE_ID)) {
            pdfSamples = SampleApplication.instance.samplesList[intent.getIntExtra(EXTRA_SAMPLE_ID, 0)]
            toolBar.setNavigationIcon(R.drawable.baseline_arrow_back_24)
            toolBar.setTitle(pdfSamples!!.title)

            tvDescription.text = pdfSamples!!.description
            pdfSamples?.outputFileList?.clear()
        }
        val sharingSample = (pdfSamples as? AnnotationApiSample)?.takeIf { it.usesSharingPreview }
        if (savedInstanceState == null) {
            sharingSample?.clearSharingPreviewFiles()
        }
        btnRun.setOnClickListener {
            Thread {
                pdfSamples?.run(outputListener)
            }.start()
        }
        btnOpenFiles.setOnClickListener {
            if (sharingSample != null) {
                showSharingPreviews(sharingSample.sharingPreviewFiles)
                return@setOnClickListener
            }
            pdfSamples?.let { pdfSamples ->
                pdfSamples.outputFileList.let {
                    AlertDialog.Builder(this)
                            .apply {
                                setTitle(R.string.choose_a_file_to_open)
                                setItems(pdfSamples.outputFileNames) { _: DialogInterface?, which: Int ->
                                    val filePath = it[which]
                                    if (filePath.endsWith(".pdf")) {
                                        PDFPreviewActivity.open(this@SampleDetailActivity, filePath)
                                        return@setItems
                                    }
                                    var mimeType = "application/pdf"
                                    if (filePath.endsWith(".pdf")) {
                                        mimeType = "application/pdf"
                                    } else if (filePath.endsWith("png") || filePath.endsWith("jpg")) {
                                        mimeType = "image/*"
                                    } else if (filePath.endsWith(".xfdf")) {
                                        mimeType = "application/vnd.adobe.xfdf"
                                    }
                                    FileUtils.shareFile(this@SampleDetailActivity, "Open", mimeType, File(filePath))
                                }
                            }.create().show()
                }
            }
        }
    }

    private fun showSharingPreviews(paths: List<String>) {
        if (paths.isEmpty()) {
            Toast.makeText(this, R.string.annotation_sharing_preview_not_ready, Toast.LENGTH_SHORT).show()
            return
        }
        AlertDialog.Builder(this)
            .setTitle(R.string.choose_a_file_to_open)
            .setItems(R.array.annotation_sharing_preview_options) { _, which ->
                val before = which == 0
                PDFPreviewActivity.open(
                    this, paths[which],
                    getString(if (before) R.string.annotation_sharing_before else R.string.annotation_sharing_after),
                    getString(if (before) R.string.annotation_sharing_before_hint else R.string.annotation_sharing_after_hint)
                )
            }
            .show()
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return super.onSupportNavigateUp()
    }

    companion object {
        protected const val EXTRA_SAMPLE_ID = "SAMPLE_ID"
        fun openDetail(context: Context, sampleId: Int) {
            context.startActivity(Intent(context, SampleDetailActivity::class.java).apply {
                putExtra(EXTRA_SAMPLE_ID, sampleId)
            })
        }
    }
}

