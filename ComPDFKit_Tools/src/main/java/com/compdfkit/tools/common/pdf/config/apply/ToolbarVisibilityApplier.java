/**
 * Copyright © 2014-2026 PDF Technologies, Inc. All Rights Reserved.
 * <p>
 * THIS SOURCE CODE AND ANY ACCOMPANYING DOCUMENTATION ARE PROTECTED BY INTERNATIONAL COPYRIGHT LAW
 * AND MAY NOT BE RESOLD OR REDISTRIBUTED. USAGE IS BOUND TO THE ComPDFKit LICENSE AGREEMENT.
 * UNAUTHORIZED REPRODUCTION OR DISTRIBUTION IS SUBJECT TO CIVIL AND CRIMINAL PENALTIES.
 * This notice may not be removed from this file.
 */

package com.compdfkit.tools.common.pdf.config.apply;

import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.compdfkit.tools.common.pdf.config.ToolbarConfig;

/**
 * Applies a {@link ToolbarVisibility} result to the toolbar views of a document.
 *
 * <p>The decision itself lives in {@link ToolbarVisibility}; this class only translates it into
 * {@code View} visibility and keeps the legacy contract of hiding the toolbar flags inside the
 * configuration when the UI is hidden entirely (the demo's screen manager and the search
 * controller read those flags after the configuration has been applied).</p>
 */
public final class ToolbarVisibilityApplier {

    private ToolbarVisibilityApplier() {
    }

    /**
     * Shows or hides the toolbars of one document.
     *
     * @param mainToolbar       container of the top toolbar, never {@code null}.
     * @param bottomToolBar     container of the bottom toolbars, never {@code null}.
     * @param annotationToolbar annotation mode toolbar, never {@code null}.
     * @param editorToolbar     content editor mode toolbar, never {@code null}.
     * @param formToolbar       form mode toolbar, never {@code null}.
     * @param signatureToolbar  signature mode toolbar, never {@code null}.
     * @param visibility        result of {@link ToolbarVisibility#of}.
     * @param toolbarConfig     configuration the result was computed from; its visible flags are
     *                          cleared when the UI is hidden entirely.
     */
    public static void apply(@NonNull View mainToolbar, @NonNull View bottomToolBar,
        @NonNull View annotationToolbar, @NonNull View editorToolbar, @NonNull View formToolbar,
        @NonNull View signatureToolbar, @NonNull ToolbarVisibility visibility,
        @NonNull ToolbarConfig toolbarConfig) {
        if (visibility.uiHidden) {
            clearToolbarFlags(toolbarConfig);
        }
        setVisibility(mainToolbar, visibility.mainToolbarVisible);
        setVisibility(bottomToolBar, visibility.bottomToolBarVisible);
        setVisibility(annotationToolbar, visibility.annotationToolbarVisible);
        setVisibility(editorToolbar, visibility.editorToolbarVisible);
        setVisibility(formToolbar, visibility.formToolbarVisible);
        setVisibility(signatureToolbar, visibility.signatureToolbarVisible);
    }

    /**
     * Clears every toolbar flag, so code that reads the configuration afterwards sees the same
     * "no UI" state the views show.
     */
    private static void clearToolbarFlags(ToolbarConfig toolbarConfig) {
        toolbarConfig.mainToolbarVisible = false;
        toolbarConfig.annotationToolbarVisible = false;
        toolbarConfig.contentEditorToolbarVisible = false;
        toolbarConfig.formToolbarVisible = false;
        toolbarConfig.signatureToolbarVisible = false;
    }

    private static void setVisibility(View view, @Nullable Boolean visible) {
        if (visible != null) {
            view.setVisibility(visible ? View.VISIBLE : View.GONE);
        }
    }
}
