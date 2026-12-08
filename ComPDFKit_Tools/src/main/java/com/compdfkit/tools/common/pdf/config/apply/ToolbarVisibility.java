/**
 * Copyright © 2014-2026 PDF Technologies, Inc. All Rights Reserved.
 * <p>
 * THIS SOURCE CODE AND ANY ACCOMPANYING DOCUMENTATION ARE PROTECTED BY INTERNATIONAL COPYRIGHT LAW
 * AND MAY NOT BE RESOLD OR REDISTRIBUTED. USAGE IS BOUND TO THE ComPDFKit LICENSE AGREEMENT.
 * UNAUTHORIZED REPRODUCTION OR DISTRIBUTION IS SUBJECT TO CIVIL AND CRIMINAL PENALTIES.
 * This notice may not be removed from this file.
 */

package com.compdfkit.tools.common.pdf.config.apply;

import androidx.annotation.Nullable;

import com.compdfkit.tools.common.pdf.config.CPDFUIVisibilityMode;
import com.compdfkit.tools.common.pdf.config.ModeConfig;
import com.compdfkit.tools.common.pdf.config.ToolbarConfig;
import com.compdfkit.tools.common.views.pdfview.CPreviewMode;

/**
 * Result of evaluating which toolbars a document shows for a given configuration.
 *
 * <p>This is a pure calculation: it reads the mode and toolbar sections and returns the answer
 * without touching any view, which keeps the decision unit-testable. {@link
 * ToolbarVisibilityApplier} is the half that changes views.</p>
 *
 * <p>Only the toolbar of the initial view mode is decided; the other mode toolbars keep the
 * visibility they were inflated with, which is expressed here as {@code null}.</p>
 */
public final class ToolbarVisibility {

    /** Whether the configuration asks for a document without any UI. */
    public final boolean uiHidden;

    /** Whether the main (top) toolbar is shown. Always {@code false} when {@link #uiHidden}. */
    public final boolean mainToolbarVisible;

    /**
     * Visibility of the container holding the bottom toolbars, or {@code null} to keep it
     * unchanged.
     */
    @Nullable
    public final Boolean bottomToolBarVisible;

    /** Visibility of the annotation toolbar, or {@code null} to keep it unchanged. */
    @Nullable
    public final Boolean annotationToolbarVisible;

    /** Visibility of the content editor toolbar, or {@code null} to keep it unchanged. */
    @Nullable
    public final Boolean editorToolbarVisible;

    /** Visibility of the form toolbar, or {@code null} to keep it unchanged. */
    @Nullable
    public final Boolean formToolbarVisible;

    /** Visibility of the signature toolbar, or {@code null} to keep it unchanged. */
    @Nullable
    public final Boolean signatureToolbarVisible;

    private ToolbarVisibility(boolean uiHidden, boolean mainToolbarVisible,
        @Nullable Boolean bottomToolBarVisible, @Nullable Boolean annotationToolbarVisible,
        @Nullable Boolean editorToolbarVisible, @Nullable Boolean formToolbarVisible,
        @Nullable Boolean signatureToolbarVisible) {
        this.uiHidden = uiHidden;
        this.mainToolbarVisible = mainToolbarVisible;
        this.bottomToolBarVisible = bottomToolBarVisible;
        this.annotationToolbarVisible = annotationToolbarVisible;
        this.editorToolbarVisible = editorToolbarVisible;
        this.formToolbarVisible = formToolbarVisible;
        this.signatureToolbarVisible = signatureToolbarVisible;
    }

    /**
     * Evaluates the toolbar state for a configuration.
     *
     * <p>{@link CPDFUIVisibilityMode#NEVER} wins over every individual toolbar flag: nothing is
     * shown. Otherwise the main toolbar follows {@code mainToolbarVisible}, the bottom container
     * opens for any mode other than {@link CPreviewMode#Viewer}, and the toolbar of the initial
     * view mode follows its own flag.</p>
     *
     * @param modeConfig    mode section of the configuration.
     * @param toolbarConfig toolbar section of the configuration.
     * @return the visibility to apply.
     */
    public static ToolbarVisibility of(ModeConfig modeConfig, ToolbarConfig toolbarConfig) {
        if (modeConfig.uiVisibilityMode == CPDFUIVisibilityMode.NEVER) {
            return new ToolbarVisibility(true, false, false, false, false, false, false);
        }
        Boolean bottomToolBar = modeConfig.initialViewMode != CPreviewMode.Viewer
            ? Boolean.TRUE
            : null;
        Boolean annotationToolbar = null;
        Boolean editorToolbar = null;
        Boolean formToolbar = null;
        Boolean signatureToolbar = null;
        switch (modeConfig.initialViewMode) {
            case Annotation:
                annotationToolbar = toolbarConfig.annotationToolbarVisible;
                break;
            case Edit:
                editorToolbar = toolbarConfig.contentEditorToolbarVisible;
                break;
            case Form:
                formToolbar = toolbarConfig.formToolbarVisible;
                break;
            case Signature:
                signatureToolbar = toolbarConfig.signatureToolbarVisible;
                break;
            default:
                break;
        }
        return new ToolbarVisibility(false, toolbarConfig.mainToolbarVisible, bottomToolBar,
            annotationToolbar, editorToolbar, formToolbar, signatureToolbar);
    }
}
