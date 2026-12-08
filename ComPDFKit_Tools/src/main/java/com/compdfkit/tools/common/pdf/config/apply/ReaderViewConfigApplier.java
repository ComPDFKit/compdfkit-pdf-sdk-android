/**
 * Copyright © 2014-2026 PDF Technologies, Inc. All Rights Reserved.
 * <p>
 * THIS SOURCE CODE AND ANY ACCOMPANYING DOCUMENTATION ARE PROTECTED BY INTERNATIONAL COPYRIGHT LAW
 * AND MAY NOT BE RESOLD OR REDISTRIBUTED. USAGE IS BOUND TO THE ComPDFKit LICENSE AGREEMENT.
 * UNAUTHORIZED REPRODUCTION OR DISTRIBUTION IS SUBJECT TO CIVIL AND CRIMINAL PENALTIES.
 * This notice may not be removed from this file.
 */

package com.compdfkit.tools.common.pdf.config.apply;

import android.content.Context;

import androidx.core.content.ContextCompat;

import com.compdfkit.core.document.CPDFDocument;
import com.compdfkit.tools.R;
import com.compdfkit.tools.common.pdf.config.CPDFConfiguration;
import com.compdfkit.tools.common.pdf.config.CPDFSearchConfig;
import com.compdfkit.tools.common.pdf.config.CreationConfig;
import com.compdfkit.tools.common.pdf.config.ReaderViewConfig;
import com.compdfkit.tools.common.views.pdfview.CPDFViewCtrl;
import com.compdfkit.ui.attribute.CPDFReaderAttribute;
import com.compdfkit.ui.reader.CPDFReaderView;
import com.compdfkit.ui.reader.accessibility.CPDFAccessibilityConfig;

/**
 * Applies the reader view part of a configuration: creation behaviour, page layout, theme
 * colours, search highlight colours and the slider / page indicator.
 *
 * <p>It needs an opened document, so it runs after {@code CPDFDocumentFragment} finished loading
 * the file. Only {@link CPDFViewCtrl} and its reader view are touched, which allows a view that
 * is used without the fragment to apply the same configuration.</p>
 */
public final class ReaderViewConfigApplier {

    private ReaderViewConfigApplier() {
    }

    /**
     * Applies {@code configuration} to {@code pdfView}.
     *
     * @param context       context used to resolve theme colours; the fragment or the view
     *                      context both work.
     * @param pdfView       target view, never {@code null}.
     * @param configuration configuration to apply, never {@code null}.
     */
    public static void apply(Context context, CPDFViewCtrl pdfView,
        CPDFConfiguration configuration) {
        CPDFReaderView readerView = pdfView.getCPdfReaderView();
        CreationConfig creationConfig = configuration.creationConfig != null
            ? configuration.creationConfig
            : new CreationConfig();
        readerView.setContinuousCreation(creationConfig.continuousCreation);
        readerView.setAutoSelectCreatedAnnotation(creationConfig.autoSelectCreatedAnnotation);
        if (configuration.readerViewConfig == null) {
            return;
        }
        ReaderViewConfig readerViewConfig = configuration.readerViewConfig;
        readerView.setLinkHighlight(readerViewConfig.linkHighlight);
        readerView.setFormFieldHighlight(readerViewConfig.formFieldHighlight);
        applyDisplayMode(readerView, readerViewConfig.displayMode);
        readerView.setContinueMode(readerViewConfig.continueMode);
        pdfView.setVerticalMode(readerViewConfig.verticalMode);
        readerView.setCropMode(readerViewConfig.cropMode);
        readerView.setPageSameWidth(readerViewConfig.pageSameWidth);
        readerView.setMinScaleEnable(readerViewConfig.enableMinScale);
        readerView.setEnableDoubleClickScale(readerViewConfig.enableDoubleTapZoom);
        readerView.setAccessibilityConfig(buildAccessibilityConfig(readerViewConfig));
        applyThemeColors(context, pdfView, readerView, readerViewConfig.themes);
        readerView.setPageSpacing(readerViewConfig.pageSpacing);
        readerView.setScale(readerViewConfig.pageScale);
        applyMargins(readerView, readerViewConfig);
        readerView.setAnnotationsVisible(readerViewConfig.annotationsVisible);
        readerView.setEnableAutoTextInput(readerViewConfig.enableCreateEditTextInput);
        applySearchHighlightColors(configuration, readerView);
        CPDFDocument document = readerView.getPDFDocument();
        if (document != null) {
            pdfView.enableSliderBar(readerViewConfig.enableSliderBar);
            pdfView.enablePageIndicator(readerViewConfig.enablePageIndicator);
        }
        pdfView.updateScaleForLayout();
    }

    /**
     * Maps the configured display mode onto the two reader switches that define it.
     */
    private static void applyDisplayMode(CPDFReaderView readerView,
        ReaderViewConfig.DisplayMode displayMode) {
        switch (displayMode) {
            case SinglePage:
                readerView.setDoublePageMode(false);
                readerView.setCoverPageMode(false);
                break;
            case DoublePage:
                readerView.setDoublePageMode(true);
                readerView.setCoverPageMode(false);
                break;
            case CoverPage:
                readerView.setDoublePageMode(true);
                readerView.setCoverPageMode(true);
                break;
            default:
                break;
        }
    }

    /**
     * Builds the accessibility switches, falling back to the defaults of the model when the
     * section is missing.
     */
    private static CPDFAccessibilityConfig buildAccessibilityConfig(
        ReaderViewConfig readerViewConfig) {
        ReaderViewConfig.AccessibilityConfig accessibilityConfig =
            readerViewConfig.accessibilityConfig != null
                ? readerViewConfig.accessibilityConfig
                : new ReaderViewConfig.AccessibilityConfig();
        return CPDFAccessibilityConfig.newBuilder()
            .setKeyboardNavigationEnabled(accessibilityConfig.keyboardNavigationEnabled)
            .setTalkBackEnabled(accessibilityConfig.talkBackEnabled)
            .build();
    }

    /**
     * Sets the page background for the configured reading theme.
     */
    private static void applyThemeColors(Context context, CPDFViewCtrl pdfView,
        CPDFReaderView readerView, ReaderViewConfig.Themes themes) {
        switch (themes) {
            case Dark:
                readerView.setReadBackgroundColor(
                    ContextCompat.getColor(context, R.color.tools_themes_dark));
                pdfView.setBackgroundColor(ContextCompat.getColor(context,
                    R.color.tools_pdf_view_ctrl_background_color_dark));
                break;
            case Sepia:
                readerView.setReadBackgroundColor(
                    ContextCompat.getColor(context, R.color.tools_themes_sepia));
                pdfView.setBackgroundColor(ContextCompat.getColor(context,
                    R.color.tools_pdf_view_ctrl_background_color_sepia));
                break;
            case Reseda:
                readerView.setReadBackgroundColor(
                    ContextCompat.getColor(context, R.color.tools_themes_reseda));
                pdfView.setBackgroundColor(ContextCompat.getColor(context,
                    R.color.tools_pdf_view_ctrl_background_color_reseda));
                break;
            default:
                readerView.setReadBackgroundColor(
                    ContextCompat.getColor(context, R.color.tools_themes_light));
                pdfView.setBackgroundColor(
                    ContextCompat.getColor(context, R.color.tools_pdf_view_ctrl_background_color));
                break;
        }
    }

    /**
     * Applies the page margins when all four of them are configured.
     */
    private static void applyMargins(CPDFReaderView readerView, ReaderViewConfig config) {
        if (config.margins == null || config.margins.size() != 4) {
            return;
        }
        int left = config.margins.get(0);
        int top = config.margins.get(1);
        int right = config.margins.get(2);
        int bottom = config.margins.get(3);
        readerView.setReaderViewHorizontalMargin(left, right);
        readerView.setReaderViewTopMargin(top);
        readerView.setReaderViewBottomMargin(bottom);
    }

    /**
     * Applies the search result highlight colours of the global section.
     */
    private static void applySearchHighlightColors(CPDFConfiguration configuration,
        CPDFReaderView readerView) {
        CPDFSearchConfig searchConfig = configuration.globalConfig.search;
        CPDFReaderAttribute readerAttribute = readerView.getReaderAttribute();
        readerAttribute.normalKeyWordColor = searchConfig.normalKeyword.fillColor;
        readerAttribute.normalKeywordStrokeColor = searchConfig.normalKeyword.borderColor;
        readerAttribute.focusedKeyWordColor = searchConfig.focusKeyword.fillColor;
        readerAttribute.focusedKeywordStrokeColor = searchConfig.focusKeyword.borderColor;
        readerAttribute.onload();
    }
}
