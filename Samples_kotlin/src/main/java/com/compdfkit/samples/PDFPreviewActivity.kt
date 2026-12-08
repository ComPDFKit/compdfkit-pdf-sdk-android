package com.compdfkit.samples

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.view.View
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.compdfkit.core.document.CPDFDocument
import com.compdfkit.ui.reader.CPDFReaderView
import com.compdfkit.ui.reader.IReaderViewCallback
import java.io.File
import kotlin.math.roundToInt

/**
 * Built-in PDF preview for sample output files. Opens the PDF in a [CPDFReaderView] with
 * vertical continuous scrolling and asks for the password when the file is encrypted.
 */
class PDFPreviewActivity : AppCompatActivity() {

    private var document: CPDFDocument? = null
    private lateinit var reader: CPDFReaderView
    private lateinit var toolbar: Toolbar
    private lateinit var message: TextView
    private var pageCallback: IReaderViewCallback? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pdf_preview)
        toolbar = findViewById(R.id.pdf_preview_toolbar)
        toolbar.setNavigationOnClickListener { finish() }
        toolbar.title = intent.getStringExtra(EXTRA_TITLE)
        message = findViewById(R.id.pdf_preview_message)
        reader = findViewById(R.id.pdf_preview_reader)
        showMessage(intent.getStringExtra(EXTRA_HINT))

        val path = intent.getStringExtra(EXTRA_PATH)
        val opened = CPDFDocument(this)
        document = opened
        val error = if (path == null) CPDFDocument.PDFDocumentError.PDFDocumentErrorFile else opened.open(path)
        when (error) {
            CPDFDocument.PDFDocumentError.PDFDocumentErrorSuccess -> showDocument(opened)
            CPDFDocument.PDFDocumentError.PDFDocumentErrorPassword -> askPassword(opened, path!!, false)
            else -> showMessage(getString(R.string.pdf_preview_open_failed))
        }
    }

    private fun askPassword(opened: CPDFDocument, path: String, retry: Boolean) {
        val input = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            setHint(R.string.pdf_preview_password_hint)
        }
        val padding = (20 * resources.displayMetrics.density).roundToInt()
        val container = FrameLayout(this).apply {
            setPadding(padding, 0, padding, 0)
            addView(input)
        }
        AlertDialog.Builder(this)
            .setTitle(R.string.pdf_preview_password_title)
            .setMessage(if (retry) getString(R.string.pdf_preview_password_wrong) else null)
            .setView(container)
            .setCancelable(false)
            .setPositiveButton(android.R.string.ok) { _, _ ->
                if (opened.open(path, input.text.toString()) == CPDFDocument.PDFDocumentError.PDFDocumentErrorSuccess) {
                    showDocument(opened)
                } else {
                    askPassword(opened, path, true)
                }
            }
            .setNegativeButton(android.R.string.cancel) { _, _ -> finish() }
            .show()
    }

    private fun showDocument(opened: CPDFDocument) {
        reader.setViewMode(CPDFReaderView.ViewMode.ANNOT)
        reader.setDoublePageMode(false)
        reader.setVerticalMode(true)
        reader.setContinueMode(true)
        val pageCount = opened.pageCount
        toolbar.subtitle = getString(R.string.pdf_preview_page, 1, pageCount)
        pageCallback = object : IReaderViewCallback {
            override fun onMoveToChild(pageIndex: Int) {
                toolbar.subtitle = getString(R.string.pdf_preview_page, pageIndex + 1, pageCount)
            }

            override fun onTapMainDocArea() {}

            override fun onEndScroll() {}

            override fun onScrolling() {}

            override fun onRecordLastJumpPageNum(lastPageIndex: Int) {}
        }.also(reader::setReaderViewCallback)
        reader.setPDFDocument(opened)
    }

    private fun showMessage(text: String?) {
        message.text = text
        message.visibility = if (text.isNullOrEmpty()) View.GONE else View.VISIBLE
    }

    override fun onDestroy() {
        pageCallback?.let(reader::removeReaderViewCallback)
        if (reader.pdfDocument != null) {
            reader.setPDFDocument(null)
        }
        super.onDestroy()
        document?.close()
    }

    companion object {
        private const val EXTRA_PATH = "preview_path"
        private const val EXTRA_TITLE = "preview_title"
        private const val EXTRA_HINT = "preview_hint"

        /**
         * Opens the PDF with a custom title and an optional hint shown above the reader.
         * The title defaults to the file name.
         */
        internal fun open(context: Context, path: String, title: String = File(path).name, hint: String? = null) {
            context.startActivity(Intent(context, PDFPreviewActivity::class.java)
                .putExtra(EXTRA_PATH, path)
                .putExtra(EXTRA_TITLE, title)
                .putExtra(EXTRA_HINT, hint))
        }
    }
}
