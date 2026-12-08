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

import com.compdfkit.tools.common.pdf.config.CPDFUiStyleConfig;
import com.compdfkit.tools.common.pdf.config.ReaderViewConfig;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Arrays;

/**
 * Parses the {@code readerViewConfig} section: page layout, reading theme, accessibility switches
 * and the {@code uiStyle} block.
 */
final class ReaderViewConfigParser {

    private ReaderViewConfigParser() {
    }

    /**
     * @param json the {@code readerViewConfig} object, may be {@code null}.
     * @return the parsed section; the model defaults when {@code json} is {@code null}.
     */
    static ReaderViewConfig parse(@Nullable JSONObject json) {
        if (json == null) {
            return new ReaderViewConfig();
        }
        ReaderViewConfig config = new ReaderViewConfig();
        config.linkHighlight = JsonReader.bool(json, "linkHighlight", true);
        config.formFieldHighlight = JsonReader.bool(json, "formFieldHighlight", true);
        config.displayMode = parseDisplayMode(json.optString("displayMode", "singlePage"));
        config.verticalMode = JsonReader.bool(json, "verticalMode", true);
        config.continueMode = JsonReader.bool(json, "continueMode", true);
        config.cropMode = JsonReader.bool(json, "cropMode", false);
        ReaderViewConfig.Themes themes = ConfigAliases.themes(json.optString("themes", "light"));
        if (themes != null) {
            config.themes = themes;
        }
        config.enableSliderBar = JsonReader.bool(json, "enableSliderBar", true);
        config.enablePageIndicator = JsonReader.bool(json, "enablePageIndicator", true);
        config.pageSpacing = JsonReader.integer(json, "pageSpacing", 10);
        config.pageScale = JsonReader.number(json, "pageScale", 1.0);
        config.pageSameWidth = JsonReader.bool(json, "pageSameWidth", true);
        config.enableMinScale = JsonReader.bool(json, "enableMinScale", true);
        config.annotationsVisible = JsonReader.bool(json, "annotationsVisible", true);
        config.enableCreateEditTextInput =
            JsonReader.bool(json, "enableCreateEditTextInput", true);
        config.enableCreateImagePickerDialog =
            JsonReader.bool(json, "enableCreateImagePickerDialog", true);
        config.enableDoubleTapZoom = JsonReader.bool(json, "enableDoubleTapZoom", true);
        parseAccessibility(json.optJSONObject("accessibilityConfig"), config.accessibilityConfig);
        parseMargins(json.optJSONArray("margins"), config);
        config.uiStyle = parseUiStyle(json.optJSONObject("uiStyle"));
        return config;
    }

    /**
     * @return the display mode for {@code value}; unknown words mean a single page, matching the
     * model default.
     */
    private static ReaderViewConfig.DisplayMode parseDisplayMode(String value) {
        ReaderViewConfig.DisplayMode mode = ConfigAliases.displayMode(value);
        return mode != null ? mode : ReaderViewConfig.DisplayMode.SinglePage;
    }

    /**
     * Reads the accessibility switches into the model, which is never {@code null}.
     */
    private static void parseAccessibility(@Nullable JSONObject json,
        ReaderViewConfig.AccessibilityConfig accessibilityConfig) {
        if (json == null) {
            return;
        }
        accessibilityConfig.keyboardNavigationEnabled =
            JsonReader.bool(json, "keyboardNavigationEnabled", false);
        accessibilityConfig.talkBackEnabled = JsonReader.bool(json, "talkBackEnabled", false);
    }

    /**
     * Reads the page margins; they are only used when all four values are given, in the order
     * left, top, right, bottom.
     */
    private static void parseMargins(@Nullable JSONArray array, ReaderViewConfig config) {
        if (array == null || array.length() != 4) {
            return;
        }
        int left = array.optInt(0, 0);
        int top = array.optInt(1, 0);
        int right = array.optInt(2, 0);
        int bottom = array.optInt(3, 0);
        config.margins = new ArrayList<>(Arrays.asList(left, top, right, bottom));
    }

    /**
     * Parses the {@code uiStyle} block.
     *
     * <p>Each block is read with {@code getJSONObject}, so a missing block stops the parse and the
     * blocks after it keep their defaults. This is a known bug that the refactor preserves on
     * purpose (locked by the {@code partial-ui-style} snapshot); it is fixed in its own issue.</p>
     *
     * @param json the {@code uiStyle} object, may be {@code null}.
     * @return the parsed styles, partially filled when a block is missing.
     */
    private static CPDFUiStyleConfig parseUiStyle(@Nullable JSONObject json) {
        CPDFUiStyleConfig uiStyleConfig = new CPDFUiStyleConfig();
        if (json == null) {
            return uiStyleConfig;
        }
        try {
            uiStyleConfig.bookmarkIcon = json.optString("bookmarkIcon", "");
            JSONObject iconsJson = json.getJSONObject("icons");
            uiStyleConfig.icons = new CPDFUiStyleConfig.Icons(
                iconsJson.optString("selectTextLeftIcon", ""),
                iconsJson.optString("selectTextRightIcon", ""),
                iconsJson.optString("selectTextIcon", ""),
                iconsJson.optString("rotationAnnotationIcon", ""));
            uiStyleConfig.selectTextColor = json.optString("selectTextColor", "#33000000");
            uiStyleConfig.displayPageRect = parseDisplayPageRect(
                json.getJSONObject("displayPageRect"));
            uiStyleConfig.screenshot = parseScreenshot(json.getJSONObject("screenshot"));
            uiStyleConfig.formPreview = parseFormPreview(json.getJSONObject("formPreview"));
            uiStyleConfig.defaultBorderStyle =
                parseBorderStyle(json.getJSONObject("defaultBorderStyle"));
            uiStyleConfig.focusBorderStyle =
                parseFocusBorderStyle(json.getJSONObject("focusBorderStyle"));
            uiStyleConfig.cropImageStyle = parseBorderStyle(json.getJSONObject("cropImageStyle"));
        } catch (Exception e) {
            return uiStyleConfig;
        }
        return uiStyleConfig;
    }

    /**
     * Reads the frame drawn around the current page.
     */
    private static CPDFUiStyleConfig.RectStyle parseDisplayPageRect(JSONObject json) {
        return new CPDFUiStyleConfig.RectStyle(
            json.optString("fillColor", "#4D1460F3"),
            json.optString("borderColor", "#1460F3"),
            json.optInt("borderWidth", 5),
            JsonReader.floatArray(json.optJSONArray("borderDashPattern")));
    }

    /**
     * Reads the frame drawn while a screenshot is taken.
     */
    private static CPDFUiStyleConfig.ScreenshotRectStyle parseScreenshot(JSONObject json) {
        return new CPDFUiStyleConfig.ScreenshotRectStyle(
            json.optString("outsideColor", "#80000000"),
            json.optString("fillColor", "#CCE5E5FF"),
            json.optString("borderColor", "#FF0000FF"),
            json.optInt("borderWidth", 5),
            JsonReader.floatArray(json.optJSONArray("borderDashPattern")));
    }

    /**
     * Reads the overlay drawn on a form field while it is being edited.
     */
    private static CPDFUiStyleConfig.FormPreview parseFormPreview(JSONObject json) {
        return new CPDFUiStyleConfig.FormPreview(
            json.optString("style", "fill"),
            json.optInt("strokeWidth", 2),
            json.optString("color", "#4D1460F3"));
    }

    /**
     * Reads a plain border style block.
     */
    private static CPDFUiStyleConfig.BorderStyle parseBorderStyle(JSONObject json) {
        return new CPDFUiStyleConfig.BorderStyle(
            json.optString("borderColor", "#FF888888"),
            json.optInt("borderWidth", 2),
            JsonReader.floatArray(json.optJSONArray("borderDashPattern")));
    }

    /**
     * Reads the focus border style block, which adds a node colour.
     */
    private static CPDFUiStyleConfig.FocusBorderStyle parseFocusBorderStyle(JSONObject json) {
        return new CPDFUiStyleConfig.FocusBorderStyle(
            json.optString("borderColor", "#FF2C69DE"),
            json.optInt("borderWidth", 2),
            JsonReader.floatArray(json.optJSONArray("borderDashPattern")),
            json.optString("nodeColor", "#FF2C69DE"));
    }
}
