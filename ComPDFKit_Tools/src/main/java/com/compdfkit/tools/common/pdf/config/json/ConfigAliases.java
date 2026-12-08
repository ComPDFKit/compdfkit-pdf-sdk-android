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

import com.compdfkit.core.annotation.CPDFAnnotation;
import com.compdfkit.core.annotation.form.CPDFWidget;
import com.compdfkit.tools.common.pdf.config.CPDFEditorConfig;
import com.compdfkit.tools.common.pdf.config.ReaderViewConfig;
import com.compdfkit.tools.common.views.pdfbota.CPDFBOTA;
import com.compdfkit.tools.common.views.pdfproperties.CAnnotationType;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * The string-to-enum mappings of the configuration format, defined once.
 *
 * <p>The JSON still spells values as lower case words ({@code "highlight"}, {@code "bookmarks"},
 * …). Every lookup lower-cases its input, so {@code "Highlight"} and {@code "highlight"} behave
 * the same.</p>
 *
 * <p>Annotation types use <b>two</b> tables on purpose: {@code availableTypes} lists the tools
 * the user can pick, where {@code arrow} and {@code line} are different entries, while
 * {@code interceptAnnotationActions} describes actions on existing annotations, where an arrow is
 * a line and a picture or a signature is a stamp. Merging them would silently change which
 * annotations are intercepted.</p>
 */
final class ConfigAliases {

    /** Annotation tools offered to the user, keyed by the word used in {@code availableTypes}. */
    private static final Map<String, CAnnotationType> ANNOTATION_TOOL_TYPES = new HashMap<>();

    /** Actions that can be intercepted, keyed by the word used in {@code intercept*Actions}. */
    private static final Map<String, CPDFAnnotation.Type> ANNOTATION_ACTION_TYPES = new HashMap<>();

    /** Form widget types, keyed by the word used in the {@code formsConfig} section. */
    private static final Map<String, CPDFWidget.WidgetType> WIDGET_TYPES = new HashMap<>();

    /** Check box / radio button appearances, keyed by {@code checkedStyle}. */
    private static final Map<String, CPDFWidget.CheckStyle> CHECK_STYLES = new HashMap<>();

    /** Page editor menu entries, keyed by the word used in {@code global.pageEditor.menus}. */
    private static final Map<String, CPDFEditorConfig.CPDFEditorMenus> PAGE_EDITOR_MENUS =
        new HashMap<>();

    /** Bottom tab identifiers, keyed by the word used in {@code global.bota.tabs}. */
    private static final Map<String, Integer> BOTA_TABS = new HashMap<>();

    /** Reading display modes, keyed by {@code readerViewConfig.displayMode}. */
    private static final Map<String, ReaderViewConfig.DisplayMode> DISPLAY_MODES =
        new HashMap<>();

    /** Reading themes, keyed by {@code readerViewConfig.themes}. */
    private static final Map<String, ReaderViewConfig.Themes> THEMES = new HashMap<>();

    static {
        ANNOTATION_TOOL_TYPES.put("note", CAnnotationType.TEXT);
        ANNOTATION_TOOL_TYPES.put("highlight", CAnnotationType.HIGHLIGHT);
        ANNOTATION_TOOL_TYPES.put("underline", CAnnotationType.UNDERLINE);
        ANNOTATION_TOOL_TYPES.put("squiggly", CAnnotationType.SQUIGGLY);
        ANNOTATION_TOOL_TYPES.put("strikeout", CAnnotationType.STRIKEOUT);
        ANNOTATION_TOOL_TYPES.put("ink", CAnnotationType.INK);
        ANNOTATION_TOOL_TYPES.put("ink_eraser", CAnnotationType.INK_ERASER);
        ANNOTATION_TOOL_TYPES.put("square", CAnnotationType.SQUARE);
        ANNOTATION_TOOL_TYPES.put("circle", CAnnotationType.CIRCLE);
        ANNOTATION_TOOL_TYPES.put("line", CAnnotationType.LINE);
        ANNOTATION_TOOL_TYPES.put("arrow", CAnnotationType.ARROW);
        ANNOTATION_TOOL_TYPES.put("freetext", CAnnotationType.FREETEXT);
        ANNOTATION_TOOL_TYPES.put("signature", CAnnotationType.SIGNATURE);
        ANNOTATION_TOOL_TYPES.put("stamp", CAnnotationType.STAMP);
        ANNOTATION_TOOL_TYPES.put("pictures", CAnnotationType.PIC);
        ANNOTATION_TOOL_TYPES.put("link", CAnnotationType.LINK);
        ANNOTATION_TOOL_TYPES.put("sound", CAnnotationType.SOUND);

        ANNOTATION_ACTION_TYPES.put("note", CPDFAnnotation.Type.TEXT);
        ANNOTATION_ACTION_TYPES.put("link", CPDFAnnotation.Type.LINK);
        ANNOTATION_ACTION_TYPES.put("highlight", CPDFAnnotation.Type.HIGHLIGHT);
        ANNOTATION_ACTION_TYPES.put("underline", CPDFAnnotation.Type.UNDERLINE);
        ANNOTATION_ACTION_TYPES.put("strikeout", CPDFAnnotation.Type.STRIKEOUT);
        ANNOTATION_ACTION_TYPES.put("squiggly", CPDFAnnotation.Type.SQUIGGLY);
        ANNOTATION_ACTION_TYPES.put("square", CPDFAnnotation.Type.SQUARE);
        ANNOTATION_ACTION_TYPES.put("circle", CPDFAnnotation.Type.CIRCLE);
        ANNOTATION_ACTION_TYPES.put("line", CPDFAnnotation.Type.LINE);
        ANNOTATION_ACTION_TYPES.put("arrow", CPDFAnnotation.Type.LINE);
        ANNOTATION_ACTION_TYPES.put("ink", CPDFAnnotation.Type.INK);
        ANNOTATION_ACTION_TYPES.put("freetext", CPDFAnnotation.Type.FREETEXT);
        ANNOTATION_ACTION_TYPES.put("stamp", CPDFAnnotation.Type.STAMP);
        ANNOTATION_ACTION_TYPES.put("pic", CPDFAnnotation.Type.STAMP);
        ANNOTATION_ACTION_TYPES.put("signature", CPDFAnnotation.Type.STAMP);
        ANNOTATION_ACTION_TYPES.put("sound", CPDFAnnotation.Type.SOUND);
        ANNOTATION_ACTION_TYPES.put("redact", CPDFAnnotation.Type.REDACT);

        WIDGET_TYPES.put("textfield", CPDFWidget.WidgetType.Widget_TextField);
        WIDGET_TYPES.put("checkbox", CPDFWidget.WidgetType.Widget_CheckBox);
        WIDGET_TYPES.put("radiobutton", CPDFWidget.WidgetType.Widget_RadioButton);
        WIDGET_TYPES.put("listbox", CPDFWidget.WidgetType.Widget_ListBox);
        WIDGET_TYPES.put("combobox", CPDFWidget.WidgetType.Widget_ComboBox);
        WIDGET_TYPES.put("signaturesfields", CPDFWidget.WidgetType.Widget_SignatureFields);
        WIDGET_TYPES.put("pushbutton", CPDFWidget.WidgetType.Widget_PushButton);

        CHECK_STYLES.put("circle", CPDFWidget.CheckStyle.CK_Circle);
        CHECK_STYLES.put("cross", CPDFWidget.CheckStyle.CK_Cross);
        CHECK_STYLES.put("diamond", CPDFWidget.CheckStyle.CK_Diamond);
        CHECK_STYLES.put("square", CPDFWidget.CheckStyle.CK_Square);
        CHECK_STYLES.put("star", CPDFWidget.CheckStyle.CK_Star);

        PAGE_EDITOR_MENUS.put("insertpage", CPDFEditorConfig.CPDFEditorMenus.INSERT_PAGE);
        PAGE_EDITOR_MENUS.put("replacepage", CPDFEditorConfig.CPDFEditorMenus.REPLACE_PAGE);
        PAGE_EDITOR_MENUS.put("extractpage", CPDFEditorConfig.CPDFEditorMenus.EXTRACT_PAGE);
        PAGE_EDITOR_MENUS.put("copypage", CPDFEditorConfig.CPDFEditorMenus.COPY_PAGE);
        PAGE_EDITOR_MENUS.put("rotatepage", CPDFEditorConfig.CPDFEditorMenus.ROTATE_PAGE);
        PAGE_EDITOR_MENUS.put("deletepage", CPDFEditorConfig.CPDFEditorMenus.DELETE_PAGE);

        BOTA_TABS.put("outline", CPDFBOTA.OUTLINE);
        BOTA_TABS.put("bookmark", CPDFBOTA.BOOKMARKS);
        BOTA_TABS.put("bookmarks", CPDFBOTA.BOOKMARKS);
        BOTA_TABS.put("annotation", CPDFBOTA.ANNOTATION);
        BOTA_TABS.put("annotations", CPDFBOTA.ANNOTATION);

        DISPLAY_MODES.put("singlepage", ReaderViewConfig.DisplayMode.SinglePage);
        DISPLAY_MODES.put("doublepage", ReaderViewConfig.DisplayMode.DoublePage);
        DISPLAY_MODES.put("coverpage", ReaderViewConfig.DisplayMode.CoverPage);

        THEMES.put("light", ReaderViewConfig.Themes.Light);
        THEMES.put("dark", ReaderViewConfig.Themes.Dark);
        THEMES.put("sepia", ReaderViewConfig.Themes.Sepia);
        THEMES.put("reseda", ReaderViewConfig.Themes.Reseda);
    }

    private ConfigAliases() {
    }

    /**
     * @return the annotation tool for {@code value}, or {@code null} when it is not a tool.
     */
    @Nullable
    static CAnnotationType annotationToolType(String value) {
        return ANNOTATION_TOOL_TYPES.get(normalize(value));
    }

    /**
     * @return the annotation type an interception entry refers to, or {@code null}.
     */
    @Nullable
    static CPDFAnnotation.Type annotationActionType(String value) {
        return ANNOTATION_ACTION_TYPES.get(normalize(value));
    }

    /**
     * @return the widget type for {@code key}; unknown keys map to {@link
     * CPDFWidget.WidgetType#Widget_Unknown} (kept from the original implementation, where callers
     * rely on that placeholder).
     */
    static CPDFWidget.WidgetType widgetType(String key) {
        CPDFWidget.WidgetType type = WIDGET_TYPES.get(normalize(key));
        return type != null ? type : CPDFWidget.WidgetType.Widget_Unknown;
    }

    /**
     * @return the check appearance for {@code key}, or {@link CPDFWidget.CheckStyle#CK_Check}
     * when it is unknown.
     */
    static CPDFWidget.CheckStyle checkStyle(String key) {
        CPDFWidget.CheckStyle style = CHECK_STYLES.get(normalize(key));
        return style != null ? style : CPDFWidget.CheckStyle.CK_Check;
    }

    /**
     * @return the page editor menu for {@code value}, or {@code null} when it is not a menu.
     */
    @Nullable
    static CPDFEditorConfig.CPDFEditorMenus pageEditorMenu(String value) {
        return PAGE_EDITOR_MENUS.get(normalize(value));
    }

    /**
     * @return the bottom tab identifier for {@code value}, or {@code null} when it is not a tab.
     */
    @Nullable
    static Integer botaTab(String value) {
        return BOTA_TABS.get(normalize(value));
    }

    /**
     * @return the display mode for {@code value}, or {@code null} when it is unknown.
     */
    @Nullable
    static ReaderViewConfig.DisplayMode displayMode(String value) {
        return DISPLAY_MODES.get(normalize(value));
    }

    /**
     * @return the reading theme for {@code value}, or {@code null} when it is unknown.
     */
    @Nullable
    static ReaderViewConfig.Themes themes(String value) {
        return THEMES.get(normalize(value));
    }

    private static String normalize(String value) {
        return value.toLowerCase(Locale.ROOT);
    }
}
