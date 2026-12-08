package com.compdfkit.samples;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.compdfkit.core.document.CPDFDocument;
import com.compdfkit.ui.reader.CPDFReaderView;
import com.compdfkit.ui.reader.IReaderViewCallback;

import java.io.File;

/**
 * Built-in PDF preview for sample output files. Opens the PDF in a {@link CPDFReaderView} with
 * vertical continuous scrolling and asks for the password when the file is encrypted.
 */
public final class PDFPreviewActivity extends AppCompatActivity {

    private static final String EXTRA_PATH = "preview_path";
    private static final String EXTRA_TITLE = "preview_title";
    private static final String EXTRA_HINT = "preview_hint";
    private CPDFDocument document;
    private CPDFReaderView reader;
    private Toolbar toolbar;
    private TextView message;
    private IReaderViewCallback pageCallback;

    /**
     * Opens the PDF with its file name as the title.
     */
    static void open(Context context, String path) {
        open(context, path, new File(path).getName(), null);
    }

    /**
     * Opens the PDF with a custom title and an optional hint shown above the reader.
     */
    static void open(Context context, String path, String title, @Nullable String hint) {
        context.startActivity(new Intent(context, PDFPreviewActivity.class)
                .putExtra(EXTRA_PATH, path)
                .putExtra(EXTRA_TITLE, title)
                .putExtra(EXTRA_HINT, hint));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pdf_preview);
        toolbar = findViewById(R.id.pdf_preview_toolbar);
        toolbar.setNavigationOnClickListener(view -> finish());
        toolbar.setTitle(getIntent().getStringExtra(EXTRA_TITLE));
        message = findViewById(R.id.pdf_preview_message);
        reader = findViewById(R.id.pdf_preview_reader);
        showMessage(getIntent().getStringExtra(EXTRA_HINT));

        String path = getIntent().getStringExtra(EXTRA_PATH);
        document = new CPDFDocument(this);
        CPDFDocument.PDFDocumentError error = path == null
                ? CPDFDocument.PDFDocumentError.PDFDocumentErrorFile : document.open(path);
        if (error == CPDFDocument.PDFDocumentError.PDFDocumentErrorSuccess) {
            showDocument();
        } else if (error == CPDFDocument.PDFDocumentError.PDFDocumentErrorPassword) {
            askPassword(path, false);
        } else {
            showMessage(getString(R.string.pdf_preview_open_failed));
        }
    }

    private void askPassword(String path, boolean retry) {
        EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        input.setHint(R.string.pdf_preview_password_hint);
        FrameLayout container = new FrameLayout(this);
        int padding = Math.round(20 * getResources().getDisplayMetrics().density);
        container.setPadding(padding, 0, padding, 0);
        container.addView(input);
        new AlertDialog.Builder(this)
                .setTitle(R.string.pdf_preview_password_title)
                .setMessage(retry ? getString(R.string.pdf_preview_password_wrong) : null)
                .setView(container)
                .setCancelable(false)
                .setPositiveButton(android.R.string.ok, (dialog, which) -> {
                    if (document.open(path, input.getText().toString())
                            == CPDFDocument.PDFDocumentError.PDFDocumentErrorSuccess) {
                        showDocument();
                    } else {
                        askPassword(path, true);
                    }
                })
                .setNegativeButton(android.R.string.cancel, (dialog, which) -> finish())
                .show();
    }

    private void showDocument() {
        reader.setViewMode(CPDFReaderView.ViewMode.ANNOT);
        reader.setDoublePageMode(false);
        reader.setVerticalMode(true);
        reader.setContinueMode(true);
        int pageCount = document.getPageCount();
        toolbar.setSubtitle(getString(R.string.pdf_preview_page, 1, pageCount));
        pageCallback = new IReaderViewCallback() {
            @Override
            public void onMoveToChild(int pageIndex) {
                toolbar.setSubtitle(getString(R.string.pdf_preview_page, pageIndex + 1, pageCount));
            }

            @Override
            public void onTapMainDocArea() {}

            @Override
            public void onEndScroll() {}

            @Override
            public void onScrolling() {}

            @Override
            public void onRecordLastJumpPageNum(int lastPageIndex) {}
        };
        reader.setReaderViewCallback(pageCallback);
        reader.setPDFDocument(document);
    }

    private void showMessage(@Nullable String text) {
        message.setText(text);
        message.setVisibility(TextUtils.isEmpty(text) ? View.GONE : View.VISIBLE);
    }

    @Override
    protected void onDestroy() {
        if (pageCallback != null) {
            reader.removeReaderViewCallback(pageCallback);
        }
        if (reader.getPDFDocument() != null) {
            reader.setPDFDocument(null);
        }
        super.onDestroy();
        if (document != null) {
            document.close();
        }
    }
}
