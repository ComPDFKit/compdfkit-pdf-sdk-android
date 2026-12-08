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

import com.compdfkit.tools.common.pdf.CPDFApplyConfigUtil;
import com.compdfkit.tools.common.pdf.CPDFDocumentFragment;
import com.compdfkit.tools.common.pdf.config.CPDFConfiguration;
import com.compdfkit.tools.common.pdf.config.ToolbarConfig;
import com.compdfkit.tools.common.views.pdfview.CPDFViewCtrl;

/**
 * Single entry point that applies a {@link CPDFConfiguration} to a document fragment.
 *
 * <p>The configuration is applied in two steps because the two halves depend on different
 * things:</p>
 * <ul>
 *   <li>{@link #applyOnCreateView} runs while the fragment inflates its layout. It only touches
 *   view visibility, which needs nothing from the document.</li>
 *   <li>{@link #applyOnDocumentReady} runs after the document finished opening. Reader view
 *   settings, annotation / form / content editor defaults, the initial view mode and the UI
 *   style all need an opened document.</li>
 * </ul>
 *
 * <p>{@code CPDFDocumentFragment} calls only these two methods; the individual appliers stay
 * available for callers that assemble the SDK views themselves.</p>
 */
public final class CPDFConfigApplier {

    private CPDFConfigApplier() {
    }

    /**
     * Applies the parts of the configuration that do not depend on the document.
     *
     * <p>Must be called after the fragment inflated its layout and published its instance
     * context, and before the document is opened, so no view is shown with a wrong visibility
     * during loading.</p>
     *
     * @param fragment      fragment whose toolbars receive the configuration; its layout must
     *                      already exist.
     * @param configuration configuration to apply, never {@code null}.
     */
    public static void applyOnCreateView(@NonNull CPDFDocumentFragment fragment,
        @NonNull CPDFConfiguration configuration) {
        ToolbarVisibility visibility =
            ToolbarVisibility.of(configuration.modeConfig, configuration.toolbarConfig);
        ToolbarConfig toolbarConfig = configuration.toolbarConfig;
        ToolbarVisibilityApplier.apply(fragment.flTool, fragment.flBottomToolBar,
            fragment.annotationToolbar, fragment.editToolBar, fragment.formToolBar,
            fragment.signatureToolBar, visibility, toolbarConfig);
    }

    /**
     * Applies the parts of the configuration that need an opened document.
     *
     * <p>Order matters and is kept from the previous implementation: reader view, annotation
     * defaults, content editor defaults, form defaults, initial view mode, UI style.</p>
     *
     * @param fragment      fragment whose document receives the configuration; the document must
     *                      be open.
     * @param configuration configuration to apply, never {@code null}.
     */
    public static void applyOnDocumentReady(@NonNull CPDFDocumentFragment fragment,
        @NonNull CPDFConfiguration configuration) {
        // Kept for compatibility: customer code and the Flutter / RN plugins still read the
        // "last applied configuration" from the deprecated global accessor.
        CPDFApplyConfigUtil.getInstance().setConfiguration(configuration);
        CPDFViewCtrl pdfView = fragment.pdfView;
        ReaderViewConfigApplier.apply(fragment.getContext(), pdfView, configuration);
        AnnotationStyleApplier.apply(pdfView, fragment.annotationToolbar,
            configuration.annotationsConfig);
        ContentEditorApplier.apply(pdfView, fragment.editToolBar,
            configuration.contentEditorConfig);
        FormStyleApplier.apply(pdfView, fragment.formToolBar, configuration.formsConfig);
        ModeConfigApplier.apply(fragment, configuration);
        ReaderUiStyleApplier.apply(pdfView.getCPdfReaderView(),
            configuration.readerViewConfig.uiStyle);
    }
}
