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

import com.compdfkit.core.edit.CPDFEditTextArea;
import com.compdfkit.tools.common.pdf.config.AnnotationsConfig;
import com.compdfkit.tools.common.pdf.config.ContentEditorConfig;

import org.json.JSONObject;

/**
 * Parses the {@code contentEditorConfig} section: available editor types and tools, plus the
 * text style used for newly added text.
 */
final class ContentEditorConfigParser {

    private ContentEditorConfigParser() {
    }

    /**
     * @param json the {@code contentEditorConfig} object, may be {@code null}.
     * @return the parsed section; the model defaults when {@code json} is {@code null}.
     */
    static ContentEditorConfig parse(@Nullable JSONObject json) {
        ContentEditorConfig config = ContentEditorConfig.normal();
        if (json == null) {
            return config;
        }
        config.availableTypes = JsonReader.list(json, "availableTypes",
            ContentEditorConfig.ContentEditorType::fromString);
        config.availableTools = JsonReader.list(json, "availableTools",
            AnnotationsConfig.AnnotationTools::fromString);
        JSONObject initAttributeJson = json.optJSONObject("initAttribute");
        if (initAttributeJson != null) {
            JSONObject textJson = initAttributeJson.optJSONObject("text");
            if (textJson != null) {
                ContentEditorConfig.ContentEditorAttr attributes =
                    new ContentEditorConfig.ContentEditorAttr();
                attributes.text = parseTextAttr(textJson);
                config.initAttribute = attributes;
            }
        }
        return config;
    }

    /**
     * Reads the style of newly added text.
     */
    private static ContentEditorConfig.TextAttr parseTextAttr(JSONObject json) {
        ContentEditorConfig.TextAttr textAttr = new ContentEditorConfig.TextAttr();
        textAttr.setFontColor(JsonReader.string(json, "fontColor", ConfigDefaults.COLOR_BLACK));
        textAttr.setFontColorAlpha(
            JsonReader.integer(json, "fontColorAlpha", ConfigDefaults.ALPHA_OPAQUE));
        textAttr.setFontSize(JsonReader.integer(json, "fontSize", ConfigDefaults.FONT_SIZE));
        textAttr.setBold(JsonReader.bool(json, "isBold", false));
        textAttr.setItalic(JsonReader.bool(json, "isItalic", false));
        textAttr.setFontConfig(JsonReader.font(json));
        textAttr.setAlignment(parseAlignment(json.optString("alignment", "left")));
        return textAttr;
    }

    /**
     * @return the edit text alignment for {@code value}; unknown words mean left.
     */
    private static CPDFEditTextArea.PDFEditAlignType parseAlignment(String value) {
        switch (value) {
            case "center":
                return CPDFEditTextArea.PDFEditAlignType.PDFEditAlignMiddle;
            case "right":
                return CPDFEditTextArea.PDFEditAlignType.PDFEditAlignRight;
            default:
                return CPDFEditTextArea.PDFEditAlignType.PDFEditAlignLeft;
        }
    }
}
