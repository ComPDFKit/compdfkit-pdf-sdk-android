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
import android.view.View;

import com.compdfkit.tools.common.pdf.config.CPDFConfiguration;
import com.compdfkit.tools.common.pdf.config.CPDFUiStyleConfig;
import com.compdfkit.tools.common.pdf.config.ContextMenuConfig;
import com.compdfkit.tools.common.pdf.config.FontConfig;
import com.compdfkit.tools.common.pdf.config.apply.AnnotationStyleApplier;
import com.compdfkit.tools.common.pdf.config.apply.ContentEditorApplier;
import com.compdfkit.tools.common.pdf.config.apply.FontNames;
import com.compdfkit.tools.common.pdf.config.apply.FormStyleApplier;
import com.compdfkit.tools.common.pdf.config.apply.ModeConfigApplier;
import com.compdfkit.tools.common.pdf.config.apply.ReaderUiStyleApplier;
import com.compdfkit.tools.common.pdf.config.apply.ReaderViewConfigApplier;
import com.compdfkit.tools.common.pdf.config.apply.ToolbarVisibility;
import com.compdfkit.tools.common.pdf.config.apply.ToolbarVisibilityApplier;
import com.compdfkit.ui.reader.CPDFReaderView;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Compatibility facade for applying a configuration and for reading the context menu sections.
 *
 * <p>Applying a configuration is now done by
 * {@link com.compdfkit.tools.common.pdf.config.apply.CPDFConfigApplier}, which runs in two
 * explicit steps instead of six ad-hoc calls; the apply methods here forward to the same code so
 * existing integrations keep working. Reading the context menus of the document that owns a
 * {@code View} remains the supported API.</p>
 *
 * <p>The instance also remembers the configuration and theme that were applied last. That is
 * only meaningful with a single document view per Activity; use
 * {@link CPDFInstanceContext#configOf(View)} for anything else.</p>
 */
public class CPDFApplyConfigUtil {

    private CPDFConfiguration configuration;

    private int themeId;

    private static CPDFApplyConfigUtil instance;

    public static CPDFApplyConfigUtil getInstance() {
        if (instance == null) {
            instance = new CPDFApplyConfigUtil();
        }
        return instance;
    }

    /**
     * @return the configuration most recently applied to any document view.
     * @deprecated With several document views in one Activity this is not the configuration of
     * a specific view. Use {@link CPDFInstanceContext#configOf(View)} or
     * {@code CPDFViewCtrl#getCPDFConfiguration()} instead.
     */
    @Deprecated
    public CPDFConfiguration getConfiguration() {
        return configuration;
    }

    /**
     * Records the configuration as the "last applied" one; called by
     * {@code CPDFConfigApplier} and kept public for integrations that do the same.
     */
    public void setConfiguration(CPDFConfiguration configuration) {
        this.configuration = configuration;
    }

    /**
     * @return the theme most recently resolved for any document view.
     * @deprecated Use {@link CPDFInstanceContext#themeIdOf(View)} or
     * {@link CPDFThemeResolver#resolve(Context, CPDFConfiguration)} instead.
     */
    @Deprecated
    public int getGlobalThemeId() {
        if (themeId == 0) {
            themeId = com.compdfkit.tools.R.style.ComPDFKit_Theme_Light;
        }
        return themeId;
    }

    /**
     * Applies the reader view, annotation, content editor and form defaults.
     *
     * @deprecated Use {@link com.compdfkit.tools.common.pdf.config.apply.CPDFConfigApplier}
     * {@code #applyOnDocumentReady}, which also applies the initial mode and the UI style.
     */
    @Deprecated
    public void applyConfiguration(CPDFDocumentFragment fragment,
        CPDFConfiguration configuration) {
        this.configuration = configuration;
        ReaderViewConfigApplier.apply(fragment.getContext(), fragment.pdfView, configuration);
        AnnotationStyleApplier.apply(fragment.pdfView, fragment.annotationToolbar,
            configuration.annotationsConfig);
        ContentEditorApplier.apply(fragment.pdfView, fragment.editToolBar,
            configuration.contentEditorConfig);
        FormStyleApplier.apply(fragment.pdfView, fragment.formToolBar, configuration.formsConfig);
    }

    /**
     * Switches the fragment to the configured initial view mode.
     *
     * @deprecated Use {@link ModeConfigApplier#apply}.
     */
    @Deprecated
    public void applyModeConfig(CPDFDocumentFragment fragment, CPDFConfiguration configuration) {
        ModeConfigApplier.apply(fragment, configuration);
    }

    /**
     * Applies the toolbar visibility of the configuration.
     *
     * @deprecated Use {@code CPDFConfigApplier#applyOnCreateView}.
     */
    @Deprecated
    public void appleUiConfig(CPDFDocumentFragment fragment, CPDFConfiguration configuration) {
        ToolbarVisibility visibility =
            ToolbarVisibility.of(configuration.modeConfig, configuration.toolbarConfig);
        ToolbarVisibilityApplier.apply(fragment.flTool, fragment.flBottomToolBar,
            fragment.annotationToolbar, fragment.editToolBar, fragment.formToolBar,
            fragment.signatureToolBar, visibility, configuration.toolbarConfig);
    }

    /**
     * Same as {@link #appleUiConfig}; the correctly spelled name for new code.
     *
     * @deprecated Use {@code CPDFConfigApplier#applyOnCreateView}.
     */
    @Deprecated
    public void applyUiConfig(CPDFDocumentFragment fragment, CPDFConfiguration configuration) {
        appleUiConfig(fragment, configuration);
    }

    /**
     * Applies the {@code uiStyle} section to a reader view.
     *
     * @deprecated Use {@link ReaderUiStyleApplier#apply}.
     */
    @Deprecated
    public void applyReaderViewUiStyle(CPDFReaderView readerView,
        CPDFUiStyleConfig uiStyleConfig) {
        ReaderUiStyleApplier.apply(readerView, uiStyleConfig);
    }

    /**
     * @deprecated Use {@link FontNames#resolve(String, FontConfig)}.
     */
    @Deprecated
    public String resolvePsName(FontConfig fontConfig) {
        return FontNames.resolve(fontConfig);
    }

    /**
     * Resolves the theme for {@code configuration}. Also records it as the legacy global theme
     * returned by {@link #getGlobalThemeId()}.
     */
    public int getGlobalThemeId(Context context, CPDFConfiguration configuration) {
        themeId = CPDFThemeResolver.resolve(context, configuration);
        return themeId;
    }

    /** @deprecated Use {@link #getContextMenuConfig(View)}. */
    @Deprecated
    public ContextMenuConfig getContextMenuConfig() {
        return contextMenuOf(configuration);
    }

    /** @deprecated Use {@link #getGlobalContextMenuConfig(View)}. */
    @Deprecated
    public Map<String, List<ContextMenuConfig.ContextMenuActionItem>> getGlobalContextMenuConfig() {
        return menusOf(configuration, MENU_GLOBAL);
    }

    /** @deprecated Use {@link #getViewModeContextMenuConfig(View)}. */
    @Deprecated
    public Map<String, List<ContextMenuConfig.ContextMenuActionItem>> getViewModeContextMenuConfig() {
        return menusOf(configuration, MENU_VIEW);
    }

    /** @deprecated Use {@link #getAnnotationModeContextMenuConfig(View)}. */
    @Deprecated
    public Map<String, List<ContextMenuConfig.ContextMenuActionItem>> getAnnotationModeContextMenuConfig() {
        return menusOf(configuration, MENU_ANNOTATION);
    }

    /** @deprecated Use {@link #getContentEditorModeContextMenuConfig(View)}. */
    @Deprecated
    public Map<String, List<ContextMenuConfig.ContextMenuActionItem>> getContentEditorModeContextMenuConfig() {
        return menusOf(configuration, MENU_CONTENT_EDITOR);
    }

    /** @deprecated Use {@link #getFormsModeContextMenuConfig(View)}. */
    @Deprecated
    public Map<String, List<ContextMenuConfig.ContextMenuActionItem>> getFormsModeContextMenuConfig() {
        return menusOf(configuration, MENU_FORMS);
    }

    /** @deprecated Use {@link #getSignatureModeContextMenuConfig(View)}. */
    @Deprecated
    public Map<String, List<ContextMenuConfig.ContextMenuActionItem>> getSignatureModeContextMenuConfig() {
        return menusOf(configuration, MENU_SIGNATURE);
    }

    // The overloads below read the configuration of the document view that owns {@code view}.

    public ContextMenuConfig getContextMenuConfig(View view) {
        return contextMenuOf(CPDFInstanceContext.configOf(view));
    }

    public Map<String, List<ContextMenuConfig.ContextMenuActionItem>> getGlobalContextMenuConfig(View view) {
        return menusOf(CPDFInstanceContext.configOf(view), MENU_GLOBAL);
    }

    public Map<String, List<ContextMenuConfig.ContextMenuActionItem>> getViewModeContextMenuConfig(View view) {
        return menusOf(CPDFInstanceContext.configOf(view), MENU_VIEW);
    }

    public Map<String, List<ContextMenuConfig.ContextMenuActionItem>> getAnnotationModeContextMenuConfig(View view) {
        return menusOf(CPDFInstanceContext.configOf(view), MENU_ANNOTATION);
    }

    public Map<String, List<ContextMenuConfig.ContextMenuActionItem>> getContentEditorModeContextMenuConfig(View view) {
        return menusOf(CPDFInstanceContext.configOf(view), MENU_CONTENT_EDITOR);
    }

    public Map<String, List<ContextMenuConfig.ContextMenuActionItem>> getFormsModeContextMenuConfig(View view) {
        return menusOf(CPDFInstanceContext.configOf(view), MENU_FORMS);
    }

    public Map<String, List<ContextMenuConfig.ContextMenuActionItem>> getSignatureModeContextMenuConfig(View view) {
        return menusOf(CPDFInstanceContext.configOf(view), MENU_SIGNATURE);
    }

    private static final int MENU_GLOBAL = 0;
    private static final int MENU_VIEW = 1;
    private static final int MENU_ANNOTATION = 2;
    private static final int MENU_CONTENT_EDITOR = 3;
    private static final int MENU_FORMS = 4;
    private static final int MENU_SIGNATURE = 5;

    private static ContextMenuConfig contextMenuOf(CPDFConfiguration configuration) {
        return configuration == null ? null : configuration.contextMenuConfig;
    }

    private static Map<String, List<ContextMenuConfig.ContextMenuActionItem>> menusOf(
        CPDFConfiguration configuration, int mode) {
        if (configuration == null) {
            return new HashMap<>();
        }
        ContextMenuConfig contextMenuConfig = configuration.contextMenuConfig;
        switch (mode) {
            case MENU_VIEW:
                return contextMenuConfig.viewMode;
            case MENU_ANNOTATION:
                return contextMenuConfig.annotationMode;
            case MENU_CONTENT_EDITOR:
                return contextMenuConfig.contentEditorMode;
            case MENU_FORMS:
                return contextMenuConfig.formMode;
            case MENU_SIGNATURE:
                return contextMenuConfig.signatureMode;
            case MENU_GLOBAL:
            default:
                return contextMenuConfig.global;
        }
    }
}
