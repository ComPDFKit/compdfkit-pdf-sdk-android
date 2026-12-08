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
import com.compdfkit.tools.common.pdf.config.FormsConfig;
import com.compdfkit.tools.common.pdf.config.annot.AnnotFreetextAttr;
import com.compdfkit.tools.common.pdf.config.forms.FormsAttr;
import com.compdfkit.tools.common.pdf.config.forms.FormsCheckBoxAttr;
import com.compdfkit.tools.common.pdf.config.forms.FormsComboBoxAttr;
import com.compdfkit.tools.common.pdf.config.forms.FormsListBoxAttr;
import com.compdfkit.tools.common.pdf.config.forms.FormsPushButtonAttr;
import com.compdfkit.tools.common.pdf.config.forms.FormsRadioButtonAttr;
import com.compdfkit.tools.common.pdf.config.forms.FormsTextFieldAttr;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Parses the {@code formsConfig} section: available widget types and tools, the default style of
 * every widget type, the creation option dialogs and which widget actions are intercepted.
 */
final class FormsConfigParser {

    private FormsConfigParser() {
    }

    /**
     * @param json the {@code formsConfig} object, may be {@code null}.
     * @return the parsed section; the model defaults when {@code json} is {@code null}.
     */
    static FormsConfig parse(@Nullable JSONObject json) {
        if (json == null) {
            return FormsConfig.normal();
        }
        FormsConfig formsConfig = new FormsConfig();
        formsConfig.availableTypes = parseAvailableTypes(json.optJSONArray("availableTypes"));
        formsConfig.availableTools =
            JsonReader.list(json, "availableTools", FormsConfig.FormsTools::fromString);
        parseAttributes(json.optJSONObject("initAttribute"), formsConfig);
        formsConfig.showCreateListBoxOptionsDialog =
            JsonReader.bool(json, "showCreateListBoxOptionsDialog", true);
        formsConfig.showCreateComboBoxOptionsDialog =
            JsonReader.bool(json, "showCreateComboBoxOptionsDialog", true);
        formsConfig.showCreatePushButtonOptionsDialog =
            JsonReader.bool(json, "showCreatePushButtonOptionsDialog", true);
        formsConfig.interceptAllFormWidgetActions =
            JsonReader.bool(json, "interceptAllFormWidgetActions", false);
        parseInterceptedWidgets(json.optJSONArray("interceptFormWidgetActions"), formsConfig);
        return formsConfig;
    }

    /**
     * Reads the widget types offered to the user.
     *
     * <p>Unknown words become {@link CPDFWidget.WidgetType#Widget_Unknown} and are kept, which is
     * a known bug preserved by this refactor (locked by the {@code unknown-values} snapshot).</p>
     */
    private static List<CPDFWidget.WidgetType> parseAvailableTypes(@Nullable JSONArray array) {
        List<CPDFWidget.WidgetType> types = new ArrayList<>();
        if (array == null) {
            return types;
        }
        for (int i = 0; i < array.length(); i++) {
            types.add(ConfigAliases.widgetType(array.optString(i)));
        }
        return types;
    }

    /**
     * Reads the default style of every widget type found in {@code initAttribute}.
     *
     * @param json        the {@code initAttribute} object, may be {@code null}.
     * @param formsConfig section receiving the attributes.
     */
    private static void parseAttributes(@Nullable JSONObject json, FormsConfig formsConfig) {
        if (json == null) {
            return;
        }
        Iterator<String> keys = json.keys();
        while (keys.hasNext()) {
            String key = keys.next();
            JSONObject attrJson = json.optJSONObject(key);
            CPDFWidget.WidgetType widgetType = ConfigAliases.widgetType(key);
            if (attrJson == null) {
                continue;
            }
            FormsAttr formsAttr = parseWidgetAttr(widgetType, attrJson);
            switch (widgetType) {
                case Widget_TextField:
                    formsConfig.initAttribute.textField = (FormsTextFieldAttr) formsAttr;
                    break;
                case Widget_CheckBox:
                    formsConfig.initAttribute.checkBox = (FormsCheckBoxAttr) formsAttr;
                    break;
                case Widget_RadioButton:
                    formsConfig.initAttribute.radioButton = (FormsRadioButtonAttr) formsAttr;
                    break;
                case Widget_ListBox:
                    formsConfig.initAttribute.listBox = (FormsListBoxAttr) formsAttr;
                    break;
                case Widget_ComboBox:
                    formsConfig.initAttribute.comboBox = (FormsComboBoxAttr) formsAttr;
                    break;
                case Widget_PushButton:
                    formsConfig.initAttribute.pushButton = (FormsPushButtonAttr) formsAttr;
                    break;
                case Widget_SignatureFields:
                    formsConfig.initAttribute.signatureFields = formsAttr;
                    break;
                default:
                    break;
            }
        }
    }

    /**
     * Reads the default style of one widget type.
     *
     * @param widgetType type whose fields are filled.
     * @param json       the style object.
     * @return the style, or {@code null} for {@link CPDFWidget.WidgetType#Widget_Unknown}.
     */
    private static FormsAttr parseWidgetAttr(CPDFWidget.WidgetType widgetType, JSONObject json) {
        switch (widgetType) {
            case Widget_TextField: {
                FormsTextFieldAttr attr = new FormsTextFieldAttr();
                attr.setFillColor(JsonReader.string(json, "fillColor", ConfigDefaults.COLOR_BLACK));
                attr.setBorderColor(
                    JsonReader.string(json, "borderColor", ConfigDefaults.COLOR_WHITE));
                attr.setBorderWidth(JsonReader.number(json, "borderWidth",
                    ConfigDefaults.FORM_BORDER_WIDTH));
                attr.setFontColor(
                    JsonReader.string(json, "fontColor", ConfigDefaults.COLOR_BLACK));
                attr.setFontSize(JsonReader.integer(json, "fontSize", ConfigDefaults.FONT_SIZE));
                attr.setFontConfig(JsonReader.font(json));
                attr.setAlignment(AnnotFreetextAttr.Alignment.fromString(json.optString(
                    "alignment", AnnotFreetextAttr.Alignment.LEFT.name())));
                attr.setMultiline(JsonReader.bool(json, "multiline", true));
                return attr;
            }
            case Widget_CheckBox: {
                FormsCheckBoxAttr attr = new FormsCheckBoxAttr();
                attr.setFillColor(JsonReader.string(json, "fillColor", ConfigDefaults.COLOR_BLACK));
                attr.setBorderColor(
                    JsonReader.string(json, "borderColor", ConfigDefaults.COLOR_WHITE));
                attr.setBorderWidth(JsonReader.number(json, "borderWidth",
                    ConfigDefaults.FORM_BORDER_WIDTH));
                attr.setCheckedColor(
                    JsonReader.string(json, "checkedColor", ConfigDefaults.COLOR_BLACK));
                attr.isChecked = JsonReader.bool(json, "isChecked", false);
                attr.checkedStyle = ConfigAliases.checkStyle(json.optString("checkedStyle",
                    FormsCheckBoxAttr.CheckedStyle.Check.name()));
                return attr;
            }
            case Widget_RadioButton: {
                FormsRadioButtonAttr attr = new FormsRadioButtonAttr();
                attr.setFillColor(JsonReader.string(json, "fillColor", ConfigDefaults.COLOR_BLACK));
                attr.setBorderColor(
                    JsonReader.string(json, "borderColor", ConfigDefaults.COLOR_WHITE));
                attr.setBorderWidth(JsonReader.number(json, "borderWidth",
                    ConfigDefaults.FORM_BORDER_WIDTH));
                attr.setCheckedColor(
                    JsonReader.string(json, "checkedColor", ConfigDefaults.COLOR_BLACK));
                attr.isChecked = JsonReader.bool(json, "isChecked", false);
                attr.checkedStyle = ConfigAliases.checkStyle(json.optString("checkedStyle",
                    FormsCheckBoxAttr.CheckedStyle.Check.name()));
                return attr;
            }
            case Widget_ListBox: {
                FormsListBoxAttr attr = new FormsListBoxAttr();
                attr.setFillColor(JsonReader.string(json, "fillColor", ConfigDefaults.COLOR_BLACK));
                attr.setBorderColor(
                    JsonReader.string(json, "borderColor", ConfigDefaults.COLOR_WHITE));
                attr.setBorderWidth(JsonReader.number(json, "borderWidth",
                    ConfigDefaults.FORM_BORDER_WIDTH));
                attr.setFontColor(
                    JsonReader.string(json, "fontColor", ConfigDefaults.COLOR_BLACK));
                attr.setFontSize(JsonReader.integer(json, "fontSize", ConfigDefaults.FONT_SIZE));
                attr.setFontConfig(JsonReader.font(json));
                return attr;
            }
            case Widget_ComboBox: {
                FormsComboBoxAttr attr = new FormsComboBoxAttr();
                attr.setFillColor(JsonReader.string(json, "fillColor", ConfigDefaults.COLOR_BLACK));
                attr.setBorderColor(
                    JsonReader.string(json, "borderColor", ConfigDefaults.COLOR_WHITE));
                attr.setBorderWidth(JsonReader.number(json, "borderWidth",
                    ConfigDefaults.FORM_BORDER_WIDTH));
                attr.setFontColor(
                    JsonReader.string(json, "fontColor", ConfigDefaults.COLOR_BLACK));
                attr.setFontSize(JsonReader.integer(json, "fontSize", ConfigDefaults.FONT_SIZE));
                attr.setFontConfig(JsonReader.font(json));
                return attr;
            }
            case Widget_PushButton: {
                FormsPushButtonAttr attr = new FormsPushButtonAttr();
                attr.setFillColor(JsonReader.string(json, "fillColor", ConfigDefaults.COLOR_BLACK));
                attr.setBorderColor(
                    JsonReader.string(json, "borderColor", ConfigDefaults.COLOR_WHITE));
                attr.setBorderWidth(JsonReader.number(json, "borderWidth",
                    ConfigDefaults.FORM_BORDER_WIDTH));
                attr.setFontColor(
                    JsonReader.string(json, "fontColor", ConfigDefaults.COLOR_BLACK));
                attr.setFontSize(JsonReader.integer(json, "fontSize", ConfigDefaults.FONT_SIZE));
                attr.setTitle(JsonReader.string(json, "title", ""));
                attr.setFontConfig(JsonReader.font(json));
                return attr;
            }
            case Widget_SignatureFields: {
                FormsAttr attr = new FormsAttr();
                attr.setFillColor(JsonReader.string(json, "fillColor", ConfigDefaults.COLOR_BLACK));
                attr.setBorderColor(
                    JsonReader.string(json, "borderColor", ConfigDefaults.COLOR_WHITE));
                attr.setBorderWidth(JsonReader.number(json, "borderWidth",
                    ConfigDefaults.FORM_BORDER_WIDTH));
                return attr;
            }
            default:
                return null;
        }
    }

    /**
     * Reads the widget types whose actions are intercepted; unknown types are skipped.
     */
    private static void parseInterceptedWidgets(@Nullable JSONArray array, FormsConfig config) {
        if (array == null) {
            return;
        }
        config.interceptFormWidgetActions = new ArrayList<>();
        for (int i = 0; i < array.length(); i++) {
            CPDFWidget.WidgetType widgetType = ConfigAliases.widgetType(array.optString(i));
            if (widgetType != CPDFWidget.WidgetType.Widget_Unknown) {
                config.interceptFormWidgetActions.add(widgetType);
            }
        }
    }
}
