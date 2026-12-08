/**
 * Copyright © 2014-2026 PDF Technologies, Inc. All Rights Reserved.
 * <p>
 * THIS SOURCE CODE AND ANY ACCOMPANYING DOCUMENTATION ARE PROTECTED BY INTERNATIONAL COPYRIGHT LAW
 * AND MAY NOT BE RESOLD OR REDISTRIBUTED. USAGE IS BOUND TO THE ComPDFKit LICENSE AGREEMENT.
 * UNAUTHORIZED REPRODUCTION OR DISTRIBUTION IS SUBJECT TO CIVIL AND CRIMINAL PENALTIES.
 * This notice may not be removed from this file.
 */

package com.compdfkit.tools.common.pdf.config.apply;

import com.compdfkit.tools.common.pdf.CPDFDocumentFragment;
import com.compdfkit.tools.common.pdf.config.CPDFConfiguration;
import com.compdfkit.tools.common.views.pdfview.CPreviewMode;

/**
 * Puts a document into the initial view mode of its configuration.
 *
 * <p>An unavailable initial mode falls back to {@link CPreviewMode#Viewer}; page editing is
 * opened through the page editor instead of as a preview mode.</p>
 */
public final class ModeConfigApplier {

    private ModeConfigApplier() {
    }

    /**
     * Switches {@code fragment} to the configured initial view mode.
     *
     * @param fragment      target document, its view must already exist.
     * @param configuration configuration to apply, never {@code null}.
     */
    public static void apply(CPDFDocumentFragment fragment, CPDFConfiguration configuration) {
        if (configuration.modeConfig == null) {
            return;
        }
        InitialMode initialMode = InitialMode.of(configuration.modeConfig);
        fragment.setPreviewMode(initialMode.mode);
        if (initialMode.editToolbarInEditMode) {
            fragment.editToolBar.setEditMode(true);
        }
        if (initialMode.openPageEditor) {
            fragment.showPageEdit(true, true);
        }
    }
}
