/**
 * Copyright © 2014-2026 PDF Technologies, Inc. All Rights Reserved.
 * <p>
 * THIS SOURCE CODE AND ANY ACCOMPANYING DOCUMENTATION ARE PROTECTED BY INTERNATIONAL COPYRIGHT LAW
 * AND MAY NOT BE RESOLD OR REDISTRIBUTED. USAGE IS BOUND TO THE ComPDFKit LICENSE AGREEMENT.
 * UNAUTHORIZED REPRODUCTION OR DISTRIBUTION IS SUBJECT TO CIVIL AND CRIMINAL PENALTIES.
 * This notice may not be removed from this file.
 */

package com.compdfkit.tools.common.pdf.config.json;

import androidx.annotation.Nullable;

import com.compdfkit.core.annotation.form.CPDFWidget;
import com.compdfkit.tools.common.pdf.config.CPDFConfiguration;
import com.compdfkit.tools.common.pdf.config.ContextMenuConfig;

import org.json.JSONObject;

/**
 * Turns a configuration JSON document into a {@link CPDFConfiguration}.
 *
 * <p>This is the only public entry of the {@code json} package; the section parsers next to it
 * are package-private. {@code CPDFConfigurationUtils.fromJson} keeps its signature and delegates
 * here, so callers do not move.</p>
 */
public final class CPDFConfigurationParser {

    private static final String LOG_TAG = "CPDFConfiguration";

    private CPDFConfigurationParser() {
    }

    /**
     * Parses a configuration document.
     *
     * <p>Sections that are absent keep the model defaults. A document that cannot be parsed at
     * all — malformed JSON, an unparsable colour, a malformed interception field — yields
     * {@code null}, which is the behaviour callers already handle.</p>
     *
     * @param json the configuration document.
     * @return the parsed configuration, or {@code null} when it is invalid.
     */
    @Nullable
    public static CPDFConfiguration parse(String json) {
        try {
            CPDFConfiguration configuration = new CPDFConfiguration();
            JSONObject root = new JSONObject(json);
            configuration.modeConfig =
                ModeConfigParser.parse(root.optJSONObject("modeConfig"));
            configuration.toolbarConfig =
                ToolbarConfigParser.parse(root.optJSONObject("toolbarConfig"));
            configuration.annotationsConfig =
                AnnotationsConfigParser.parse(root.optJSONObject("annotationsConfig"));
            configuration.contentEditorConfig =
                ContentEditorConfigParser.parse(root.optJSONObject("contentEditorConfig"));
            configuration.formsConfig =
                FormsConfigParser.parse(root.optJSONObject("formsConfig"));
            configuration.creationConfig =
                CreationConfigParser.parse(root.optJSONObject("creationConfig"));
            configuration.readerViewConfig =
                ReaderViewConfigParser.parse(root.optJSONObject("readerViewConfig"));
            configuration.globalConfig =
                GlobalConfigParser.parse(root.optJSONObject("global"));
            configuration.contextMenuConfig =
                parseContextMenu(root.optJSONObject("contextMenuConfig"));
            return configuration;
        } catch (Exception e) {
            android.util.Log.e(LOG_TAG, "Invalid configuration", e);
            return null;
        }
    }

    /**
     * Reads the context menu section; {@code ContextMenuConfig} parses itself.
     */
    private static ContextMenuConfig parseContextMenu(@Nullable JSONObject json) {
        return json == null ? new ContextMenuConfig() : ContextMenuConfig.fromJson(json);
    }

    /**
     * Maps a form widget name to its type.
     *
     * <p>Public because {@code CPDFConfigurationUtils.getWidgetType} is part of the published
     * API; the alias table itself stays package-private here.</p>
     *
     * @param key widget name as written in the configuration.
     * @return the matching type, or {@link CPDFWidget.WidgetType#Widget_Unknown}.
     */
    public static CPDFWidget.WidgetType widgetType(String key) {
        return ConfigAliases.widgetType(key);
    }
}
