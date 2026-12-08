/**
 * Copyright © 2014-2026 PDF Technologies, Inc. All Rights Reserved.
 * <p>
 * THIS SOURCE CODE AND ANY ACCOMPANYING DOCUMENTATION ARE PROTECTED BY INTERNATIONAL COPYRIGHT LAW
 * AND MAY NOT BE RESOLD OR REDISTRIBUTED. USAGE IS BOUND TO THE ComPDFKit LICENSE AGREEMENT.
 * UNAUTHORIZED REPRODUCTION OR DISTRIBUTION IS SUBJECT TO CIVIL AND CRIMINAL PENALTIES.
 * This notice may not be removed from this file.
 */

package com.compdfkit.pdfviewer.home;

import android.content.res.Configuration;
import android.os.Bundle;
import android.widget.LinearLayout;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentManager;

import com.compdfkit.pdfviewer.R;
import com.compdfkit.pdfviewer.home.datas.FunDatas;
import com.compdfkit.tools.common.pdf.CPDFDocumentFragment;
import com.compdfkit.tools.common.pdf.config.CPDFConfiguration;
import com.compdfkit.tools.common.pdf.config.GlobalConfig;
import com.compdfkit.tools.common.pdf.config.ReaderViewConfig;
import com.compdfkit.tools.common.utils.CFileUtils;
import com.compdfkit.tools.common.views.pdfview.CPreviewMode;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Shows two {@link CPDFDocumentFragment}s in one Activity, each with its own configuration:
 * side by side on tablets and in landscape, stacked on phones in portrait.
 * <p>
 * The Activity owns the back press: it lets each document run its own exit flow (for example
 * asking to save changes) one after the other, and finishes once both have exited.
 */
public class MultipleDocumentsActivity extends AppCompatActivity {

    private static final String TAG_FIRST_DOCUMENT = "firstDocumentFragment";

    private static final String TAG_SECOND_DOCUMENT = "secondDocumentFragment";

    private static final String FIRST_DOCUMENT_ASSET = "ComPDFKit_Annotations_Sample_File.pdf";

    private static final String SECOND_DOCUMENT_ASSET = "ComPDFKit_Forms_Sample_File.pdf";

    /** Document fragment tags in the order their exit flows run. */
    private static final String[] DOCUMENT_TAGS = {TAG_FIRST_DOCUMENT, TAG_SECOND_DOCUMENT};

    private final Set<String> exitedDocuments = new LinkedHashSet<>();

    private LinearLayout llDocuments;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_multiple_documents);
        llDocuments = findViewById(R.id.ll_documents);
        updateDocumentsOrientation();

        FragmentManager fragmentManager = getSupportFragmentManager();
        if (fragmentManager.findFragmentByTag(TAG_FIRST_DOCUMENT) == null) {
            CPDFDocumentFragment firstFragment = CPDFDocumentFragment.newInstance(
                CFileUtils.getAssetsTempFile(this, FIRST_DOCUMENT_ASSET, FIRST_DOCUMENT_ASSET),
                "", createFirstConfiguration());
            CPDFDocumentFragment secondFragment = CPDFDocumentFragment.newInstance(
                CFileUtils.getAssetsTempFile(this, SECOND_DOCUMENT_ASSET, SECOND_DOCUMENT_ASSET),
                "", createSecondConfiguration());
            fragmentManager.beginTransaction()
                .replace(R.id.fragment_first_document, firstFragment, TAG_FIRST_DOCUMENT)
                .replace(R.id.fragment_second_document, secondFragment, TAG_SECOND_DOCUMENT)
                .commitNow();
        }
        for (String tag : DOCUMENT_TAGS) {
            setUpDocumentFragment(tag);
        }

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                continueExit();
            }
        });
    }

    @Override
    public void onConfigurationChanged(@NonNull Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        updateDocumentsOrientation();
    }

    /**
     * First document: vertical scrolling, single page, light theme, Viewer and Annotation modes,
     * opened in Annotation mode.
     */
    private CPDFConfiguration createFirstConfiguration() {
        CPDFConfiguration configuration = FunDatas.getConfiguration(this, CPreviewMode.Annotation);
        configuration.readerViewConfig.verticalMode = true;
        configuration.readerViewConfig.displayMode = ReaderViewConfig.DisplayMode.SinglePage;
        configuration.readerViewConfig.themes = ReaderViewConfig.Themes.Light;
        configuration.globalConfig.themeMode = GlobalConfig.CThemeMode.Light;
        configuration.modeConfig.availableViewModes =
            new ArrayList<>(Arrays.asList(CPreviewMode.Viewer, CPreviewMode.Annotation));
        return configuration;
    }

    /**
     * Second document: horizontal scrolling, single page, dark theme, Viewer and Form modes,
     * opened in Form mode.
     */
    private CPDFConfiguration createSecondConfiguration() {
        CPDFConfiguration configuration = FunDatas.getConfiguration(this, CPreviewMode.Form);
        configuration.readerViewConfig.verticalMode = false;
        configuration.readerViewConfig.displayMode = ReaderViewConfig.DisplayMode.SinglePage;
        configuration.readerViewConfig.themes = ReaderViewConfig.Themes.Dark;
        configuration.globalConfig.themeMode = GlobalConfig.CThemeMode.Dark;
        configuration.modeConfig.availableViewModes =
            new ArrayList<>(Arrays.asList(CPreviewMode.Viewer, CPreviewMode.Form));
        return configuration;
    }

    private void setUpDocumentFragment(String tag) {
        CPDFDocumentFragment fragment = findDocumentFragment(tag);
        if (fragment == null) {
            return;
        }
        // Both documents are visible at once, so the Activity decides who handles back.
        fragment.setBackPressedHandlingEnabled(false);
        fragment.setOnExitRequestListener(() -> {
            exitedDocuments.add(tag);
            continueExit();
        });
    }

    /**
     * Runs the exit flow of the next document that has not exited yet, or finishes the Activity
     * when every document has exited.
     */
    private void continueExit() {
        for (String tag : DOCUMENT_TAGS) {
            if (exitedDocuments.contains(tag)) {
                continue;
            }
            CPDFDocumentFragment fragment = findDocumentFragment(tag);
            if (fragment != null) {
                fragment.handleBackPressed();
                return;
            }
        }
        finish();
    }

    @Nullable
    private CPDFDocumentFragment findDocumentFragment(String tag) {
        return (CPDFDocumentFragment) getSupportFragmentManager().findFragmentByTag(tag);
    }

    private void updateDocumentsOrientation() {
        boolean sideBySide = getResources().getBoolean(R.bool.multiple_documents_side_by_side);
        llDocuments.setOrientation(sideBySide ? LinearLayout.HORIZONTAL : LinearLayout.VERTICAL);
    }
}
