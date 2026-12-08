/**
 * Copyright © 2014-2026 PDF Technologies, Inc. All Rights Reserved.
 * <p>
 * THIS SOURCE CODE AND ANY ACCOMPANYING DOCUMENTATION ARE PROTECTED BY INTERNATIONAL COPYRIGHT LAW
 * AND MAY NOT BE RESOLD OR REDISTRIBUTED. USAGE IS BOUND TO THE ComPDFKit LICENSE AGREEMENT.
 * UNAUTHORIZED REPRODUCTION OR DISTRIBUTION IS SUBJECT TO CIVIL AND CRIMINAL PENALTIES.
 * This notice may not be removed from this file.
 */
package com.compdfkit.tools.common.pdf;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;

import androidx.annotation.Nullable;

import com.compdfkit.tools.R;
import com.compdfkit.tools.common.basic.activity.CPermissionActivity;
import com.compdfkit.tools.common.pdf.config.CPDFConfiguration;

public class CPDFDocumentActivity extends CPermissionActivity {

    public static final String EXTRA_FILE_PATH = CPDFDocumentFragment.EXTRA_FILE_PATH;
    public static final String EXTRA_FILE_PASSWORD = CPDFDocumentFragment.EXTRA_FILE_PASSWORD;
    public static final String EXTRA_CONFIGURATION = CPDFDocumentFragment.EXTRA_CONFIGURATION;
    public static final String EXTRA_PAGE_INDEX = CPDFDocumentFragment.EXTRA_PAGE_INDEX;

    public static void startActivity(Context context, String filePath, String password, CPDFConfiguration configuration){
        Intent intent = new Intent(context, CPDFDocumentActivity.class);
        intent.putExtra(EXTRA_FILE_PATH, filePath);
        intent.putExtra(EXTRA_FILE_PASSWORD, password);
        intent.putExtra(EXTRA_CONFIGURATION, configuration);
        context.startActivity(intent);
    }

    public static void startActivity(Context context, Uri uri, String password, CPDFConfiguration configuration){
        Intent intent = new Intent(context, CPDFDocumentActivity.class);
        intent.setData(uri);
        intent.putExtra(EXTRA_FILE_PASSWORD, password);
        intent.putExtra(EXTRA_CONFIGURATION, configuration);
        context.startActivity(intent);
    }

    /**
     * Opens a PDF document with the built-in default configuration.
     *
     * @param context  context used to start the activity and read the default configuration
     * @param filePath path of the PDF document
     * @param password password of the PDF document, or {@code null} / empty when not encrypted
     */
    public static void startActivity(Context context, String filePath, String password) {
        startActivity(context, filePath, password, CPDFConfigurationUtils.defaultConfig(context));
    }

    /**
     * Opens a PDF document from a {@code content://} URI with the built-in default configuration.
     *
     * @param context  context used to start the activity and read the default configuration
     * @param uri      URI of the PDF document
     * @param password password of the PDF document, or {@code null} / empty when not encrypted
     */
    public static void startActivity(Context context, Uri uri, String password) {
        startActivity(context, uri, password, CPDFConfigurationUtils.defaultConfig(context));
    }


    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        CPDFConfiguration configuration;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            configuration = getIntent().getSerializableExtra(CPDFDocumentFragment.EXTRA_CONFIGURATION, CPDFConfiguration.class);
        } else {
            configuration = (CPDFConfiguration) getIntent().getSerializableExtra(CPDFDocumentFragment.EXTRA_CONFIGURATION);
        }
        if (configuration == null) {
            configuration = CPDFConfigurationUtils.defaultConfig(this);
        }
        int themeId = CPDFApplyConfigUtil.getInstance().getGlobalThemeId(getApplicationContext(), configuration);
        setTheme(themeId);
        setContentView(R.layout.tools_pdf_document_activity);

        if (getIntent() != null && getSupportFragmentManager().findFragmentByTag("documentFragment") == null) {
            Bundle bundle = getIntent().getExtras();
            if (getIntent().getData() != null){
                bundle.putParcelable(CPDFDocumentFragment.EXTRA_FILE_URI, getIntent().getData());
            }
            CPDFDocumentFragment documentFragment = CPDFDocumentFragment.newInstance(bundle);
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragment_container_view, documentFragment, "documentFragment")
                    .commit();
        }
    }
}
