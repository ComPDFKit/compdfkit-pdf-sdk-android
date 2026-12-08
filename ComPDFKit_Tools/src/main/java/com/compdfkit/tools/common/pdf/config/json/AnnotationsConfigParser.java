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
import com.compdfkit.tools.common.pdf.config.AnnotationsConfig;
import com.compdfkit.tools.common.pdf.config.annot.AnnotAttr;
import com.compdfkit.tools.common.pdf.config.annot.AnnotFreetextAttr;
import com.compdfkit.tools.common.pdf.config.annot.AnnotInkAttr;
import com.compdfkit.tools.common.pdf.config.annot.AnnotShapeAttr;
import com.compdfkit.tools.common.pdf.config.annot.AnnotationsAttributes;
import com.compdfkit.tools.common.views.pdfproperties.CAnnotationType;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.Locale;

/**
 * Parses the {@code annotationsConfig} section: available annotation tools, the default style of
 * every annotation type, the automatic dialogs, and which annotation actions are intercepted.
 */
final class AnnotationsConfigParser {

    private AnnotationsConfigParser() {
    }

    /**
     * @param json the {@code annotationsConfig} object, may be {@code null}.
     * @return the parsed section, never {@code null}.
     * @throws IllegalArgumentException when the interception fields are malformed; the caller
     *                                  turns that into a failed parse.
     */
    static AnnotationsConfig parse(@Nullable JSONObject json) {
        AnnotationsConfig annotationsConfig = new AnnotationsConfig();
        if (json == null) {
            return annotationsConfig;
        }
        annotationsConfig.annotationAuthor = JsonReader.string(json, "annotationAuthor", "");
        AnnotationsConfig.InkUndoRedoMode inkUndoRedoMode =
            AnnotationsConfig.InkUndoRedoMode.fromString(json.optString("inkUndoRedoMode", null));
        if (inkUndoRedoMode != null) {
            annotationsConfig.inkUndoRedoMode = inkUndoRedoMode;
        }
        annotationsConfig.availableTypes =
            JsonReader.list(json, "availableTypes", ConfigAliases::annotationToolType);
        annotationsConfig.availableTools = JsonReader.list(json, "availableTools",
            AnnotationsConfig.AnnotationTools::fromString);
        annotationsConfig.initAttribute =
            parseAttributes(json.optJSONObject("initAttribute"));
        annotationsConfig.autoShowSignPicker = JsonReader.bool(json, "autoShowSignPicker", true);
        annotationsConfig.autoShowStampPicker = JsonReader.bool(json, "autoShowStampPicker", true);
        annotationsConfig.autoShowLinkDialog = JsonReader.bool(json, "autoShowLinkDialog", true);
        annotationsConfig.autoShowNoteEditDialog =
            JsonReader.bool(json, "autoShowNoteEditDialog", true);
        annotationsConfig.autoShowPicPicker = JsonReader.bool(json, "autoShowPicPicker", true);
        parseActionInterception(json, annotationsConfig);
        return annotationsConfig;
    }

    /**
     * Reads the default style of every annotation type.
     *
     * @param json the {@code initAttribute} object, may be {@code null}.
     * @return the attributes, never {@code null}; unknown keys are ignored.
     */
    private static AnnotationsAttributes parseAttributes(@Nullable JSONObject json) {
        AnnotationsAttributes attributes = new AnnotationsAttributes();
        if (json == null) {
            return attributes;
        }
        Iterator<String> names = json.keys();
        while (names.hasNext()) {
            String key = names.next();
            JSONObject attrJson = json.optJSONObject(key);
            switch (key.toLowerCase(Locale.ROOT)) {
                case "note":
                    attributes.note = parseAnnotationAttr(CAnnotationType.TEXT, attrJson);
                    break;
                case "highlight":
                    attributes.highlight = parseAnnotationAttr(CAnnotationType.HIGHLIGHT, attrJson);
                    break;
                case "underline":
                    attributes.underline = parseAnnotationAttr(CAnnotationType.UNDERLINE, attrJson);
                    break;
                case "squiggly":
                    attributes.squiggly = parseAnnotationAttr(CAnnotationType.SQUIGGLY, attrJson);
                    break;
                case "strikeout":
                    attributes.strikeout = parseAnnotationAttr(CAnnotationType.STRIKEOUT, attrJson);
                    break;
                case "ink":
                    attributes.ink =
                        (AnnotInkAttr) parseAnnotationAttr(CAnnotationType.INK, attrJson);
                    break;
                case "square":
                    attributes.square =
                        (AnnotShapeAttr) parseAnnotationAttr(CAnnotationType.SQUARE, attrJson);
                    break;
                case "circle":
                    attributes.circle =
                        (AnnotShapeAttr) parseAnnotationAttr(CAnnotationType.CIRCLE, attrJson);
                    break;
                case "line":
                    attributes.line =
                        (AnnotShapeAttr) parseAnnotationAttr(CAnnotationType.LINE, attrJson);
                    break;
                case "arrow":
                    attributes.arrow =
                        (AnnotShapeAttr) parseAnnotationAttr(CAnnotationType.ARROW, attrJson);
                    break;
                case "freetext":
                    attributes.freeText = (AnnotFreetextAttr) parseAnnotationAttr(
                        CAnnotationType.FREETEXT, attrJson);
                    break;
                default:
                    break;
            }
        }
        return attributes;
    }

    /**
     * Reads the default style of one annotation type.
     *
     * @param annotationType type whose fields are filled.
     * @param json           the style object; must not be {@code null}.
     * @return the style, or {@code null} for a type that has no defaults.
     */
    private static AnnotAttr parseAnnotationAttr(CAnnotationType annotationType, JSONObject json) {
        switch (annotationType) {
            case TEXT:
            case HIGHLIGHT:
            case UNDERLINE:
            case SQUIGGLY:
            case STRIKEOUT: {
                AnnotAttr attr = new AnnotAttr();
                attr.setColor(JsonReader.string(json, "color", ConfigDefaults.COLOR_BLACK));
                attr.setAlpha(JsonReader.integer(json, "alpha", ConfigDefaults.ALPHA_OPAQUE));
                return attr;
            }
            case INK: {
                AnnotInkAttr inkAttr = new AnnotInkAttr();
                inkAttr.setColor(JsonReader.string(json, "color", ConfigDefaults.COLOR_BLACK));
                inkAttr.setAlpha(JsonReader.integer(json, "alpha", ConfigDefaults.ALPHA_OPAQUE));
                inkAttr.setBorderWidth(JsonReader.number(json, "borderWidth",
                    ConfigDefaults.ANNOTATION_BORDER_WIDTH));
                // Known bug kept on purpose: eraserWidth is read from borderWidth.
                inkAttr.setEraserWidth(JsonReader.number(json, "borderWidth",
                    ConfigDefaults.ANNOTATION_BORDER_WIDTH));
                return inkAttr;
            }
            case SQUARE:
            case CIRCLE: {
                AnnotShapeAttr shapeAttr = new AnnotShapeAttr();
                shapeAttr.setFillColor(
                    JsonReader.string(json, "fillColor", ConfigDefaults.COLOR_BLACK));
                shapeAttr.setBorderColor(
                    JsonReader.string(json, "borderColor", ConfigDefaults.COLOR_BLACK));
                shapeAttr.setColorAlpha(
                    JsonReader.integer(json, "colorAlpha", ConfigDefaults.ALPHA_OPAQUE));
                shapeAttr.setBorderWidth(JsonReader.number(json, "borderWidth",
                    ConfigDefaults.ANNOTATION_BORDER_WIDTH));
                parseBorderStyle(json.optJSONObject("borderStyle"), shapeAttr);
                shapeAttr.setBorderEffectType("solid".equals(
                        JsonReader.string(json, "bordEffectType", "solid"))
                    ? CPDFAnnotation.CPDFBorderEffectType.CPDFBorderEffectTypeSolid
                    : CPDFAnnotation.CPDFBorderEffectType.CPDFBorderEffectTypeCloudy);
                parseLineEnds(json, shapeAttr);
                return shapeAttr;
            }
            case LINE:
            case ARROW: {
                AnnotShapeAttr lineAttr = new AnnotShapeAttr();
                // Known bug kept on purpose: fillColor is read from borderColor.
                lineAttr.setFillColor(
                    JsonReader.string(json, "borderColor", ConfigDefaults.COLOR_BLACK));
                lineAttr.setBorderColor(
                    JsonReader.string(json, "borderColor", ConfigDefaults.COLOR_BLACK));
                lineAttr.setBorderAlpha(
                    JsonReader.integer(json, "borderAlpha", ConfigDefaults.ALPHA_OPAQUE));
                lineAttr.setBorderWidth(JsonReader.number(json, "borderWidth",
                    ConfigDefaults.ANNOTATION_BORDER_WIDTH));
                parseBorderStyle(json.optJSONObject("borderStyle"), lineAttr);
                parseLineEnds(json, lineAttr);
                return lineAttr;
            }
            case FREETEXT: {
                AnnotFreetextAttr freetextAttr = new AnnotFreetextAttr();
                freetextAttr.setFontColor(
                    JsonReader.string(json, "fontColor", ConfigDefaults.COLOR_BLACK));
                freetextAttr.setFontColorAlpha(
                    JsonReader.integer(json, "fontColorAlpha", ConfigDefaults.ALPHA_OPAQUE));
                freetextAttr.setFontSize(
                    JsonReader.integer(json, "fontSize", ConfigDefaults.FONT_SIZE));
                freetextAttr.setAlignment(AnnotFreetextAttr.Alignment.fromString(
                    json.optString("alignment", AnnotFreetextAttr.Alignment.LEFT.name())));
                freetextAttr.setFontConfig(JsonReader.font(json));
                return freetextAttr;
            }
            default:
                return null;
        }
    }

    /**
     * Reads the shared {@code borderStyle} block: style word and dash gap.
     */
    private static void parseBorderStyle(@Nullable JSONObject json, AnnotShapeAttr shapeAttr) {
        if (json == null) {
            return;
        }
        AnnotShapeAttr.ShapeBorderStyle borderStyle = new AnnotShapeAttr.ShapeBorderStyle();
        AnnotShapeAttr.ShapeBorderStyle.StyleType styleType =
            AnnotShapeAttr.ShapeBorderStyle.StyleType.fromString(json.optString("style"));
        if (styleType != null) {
            borderStyle.borderStyle = styleType;
        }
        borderStyle.dashGap = JsonReader.number(json, "dashGap", 0.0);
        shapeAttr.setBorderStyle(borderStyle);
    }

    /**
     * Reads the start and tail line types of a line or arrow.
     */
    private static void parseLineEnds(JSONObject json, AnnotShapeAttr shapeAttr) {
        shapeAttr.setStartLineType(AnnotShapeAttr.AnnotLineType.fromString(
            json.optString("startLineType", AnnotShapeAttr.AnnotLineType.None.name())));
        shapeAttr.setTailLineType(AnnotShapeAttr.AnnotLineType.fromString(
            json.optString("tailLineType", AnnotShapeAttr.AnnotLineType.None.name())));
    }

    /**
     * Reads which annotation actions are intercepted, accepting both the current list form and
     * the deprecated per-type flags.
     *
     * @throws IllegalArgumentException when the fields have the wrong JSON type or name an
     *                                  unsupported annotation action.
     */
    private static void parseActionInterception(JSONObject json,
        AnnotationsConfig annotationsConfig) {
        if (json.has("interceptNoteAction") || json.has("interceptLinkAction")) {
            android.util.Log.w("CPDFConfiguration", "interceptNoteAction/interceptLinkAction "
                + "are deprecated; use annotation all/list fields.");
        }
        if (!json.has("interceptAllAnnotationActions")
            && !json.has("interceptAnnotationActions")) {
            annotationsConfig.interceptNoteAction =
                JsonReader.bool(json, "interceptNoteAction", false);
            annotationsConfig.interceptLinkAction =
                JsonReader.bool(json, "interceptLinkAction", false);
            return;
        }
        Object all = json.opt("interceptAllAnnotationActions");
        if (json.has("interceptAllAnnotationActions") && !(all instanceof Boolean)) {
            throw new IllegalArgumentException("interceptAllAnnotationActions must be a boolean");
        }
        annotationsConfig.interceptAllAnnotationActions = Boolean.TRUE.equals(all);
        annotationsConfig.interceptAnnotationActions = new ArrayList<>();
        if (!json.has("interceptAnnotationActions")) {
            return;
        }
        JSONArray types = json.optJSONArray("interceptAnnotationActions");
        if (types == null) {
            throw new IllegalArgumentException("interceptAnnotationActions must be an array");
        }
        for (int i = 0; i < types.length(); i++) {
            Object value = types.opt(i);
            if (!(value instanceof String)) {
                throw new IllegalArgumentException("Annotation action type must be a string");
            }
            CPDFAnnotation.Type type = ConfigAliases.annotationActionType((String) value);
            if (type == null) {
                throw new IllegalArgumentException(
                    "Unsupported annotation action type: " + value);
            }
            if (!annotationsConfig.interceptAnnotationActions.contains(type)) {
                annotationsConfig.interceptAnnotationActions.add(type);
            }
        }
    }
}
