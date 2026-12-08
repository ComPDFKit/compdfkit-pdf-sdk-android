/**
 * Copyright © 2014-2026 PDF Technologies, Inc. All Rights Reserved.
 * <p>
 * THIS SOURCE CODE AND ANY ACCOMPANYING DOCUMENTATION ARE PROTECTED BY INTERNATIONAL COPYRIGHT LAW
 * AND MAY NOT BE RESOLD OR REDISTRIBUTED. USAGE IS BOUND TO THE ComPDFKit LICENSE AGREEMENT.
 * UNAUTHORIZED REPRODUCTION OR DISTRIBUTION IS SUBJECT TO CIVIL AND CRIMINAL PENALTIES.
 * This notice may not be removed from this file.
 */

package com.compdfkit.tools.common.pdf.config.apply;

import androidx.annotation.NonNull;

import com.compdfkit.tools.common.pdf.config.ModeConfig;
import com.compdfkit.tools.common.views.pdfview.CPreviewMode;

/**
 * The view mode a document opens in, derived from its {@link ModeConfig}.
 *
 * <p>Pure value: it describes what to do without touching a view, which keeps the decision —
 * including the fallback for an initial mode that is not available — testable on its own.
 * {@link ModeConfigApplier} carries it out.</p>
 */
public final class InitialMode {

    /** View mode to switch to. */
    public final CPreviewMode mode;

    /** Whether the content editor toolbar should start in edit mode. */
    public final boolean editToolbarInEditMode;

    /** Whether the page editor should be opened as a screen of its own. */
    public final boolean openPageEditor;

    private InitialMode(CPreviewMode mode, boolean editToolbarInEditMode, boolean openPageEditor) {
        this.mode = mode;
        this.editToolbarInEditMode = editToolbarInEditMode;
        this.openPageEditor = openPageEditor;
    }

    /**
     * Resolves the mode to open with.
     *
     * <p>Page editing is not a view mode: the document opens as a viewer and the page editor is
     * opened on top. Any other initial mode that is not listed in
     * {@link ModeConfig#availableViewModes} falls back to the viewer with the content editor
     * toolbar in edit mode.</p>
     *
     * @param modeConfig configuration to read, never {@code null}.
     * @return what the caller should switch to.
     */
    @NonNull
    public static InitialMode of(@NonNull ModeConfig modeConfig) {
        CPreviewMode initialViewMode = modeConfig.initialViewMode;
        if (initialViewMode == CPreviewMode.PageEdit) {
            return new InitialMode(CPreviewMode.Viewer, false, true);
        }
        if (!modeConfig.availableViewModes.contains(initialViewMode)) {
            return new InitialMode(CPreviewMode.Viewer, true, false);
        }
        return new InitialMode(initialViewMode, initialViewMode == CPreviewMode.Edit, false);
    }

    @Override
    public String toString() {
        return "InitialMode{mode=" + mode
            + ", editToolbarInEditMode=" + editToolbarInEditMode
            + ", openPageEditor=" + openPageEditor + '}';
    }
}
