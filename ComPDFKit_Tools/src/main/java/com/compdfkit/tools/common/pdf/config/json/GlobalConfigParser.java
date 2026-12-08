/**
 * Copyright © 2014-2026 PDF Technologies, Inc. All Rights Reserved.
 * <p>
 * THIS SOURCE CODE AND ANY ACCOMPANYING DOCUMENTATION ARE PROTECTED BY INTERNATIONAL COPYRIGHT LAW
 * AND MAY NOT BE RESOLD OR REDISTRIBUTED. USAGE IS BOUND TO THE ComPDFKit LICENSE AGREEMENT.
 * UNAUTHORIZED REPRODUCTION OR DISTRIBUTION IS SUBJECT TO CIVIL AND CRIMINAL PENALTIES.
 * This notice may not be removed from this file.
 */

package com.compdfkit.tools.common.pdf.config.json;

import android.text.TextUtils;

import androidx.annotation.Nullable;

import com.compdfkit.tools.common.pdf.config.CPDFEditorConfig;
import com.compdfkit.tools.common.pdf.config.CPDFWatermarkConfig;
import com.compdfkit.tools.common.pdf.config.GlobalConfig;
import com.compdfkit.tools.common.pdf.config.bota.CPDFBotaAnnotationMenu;
import com.compdfkit.tools.common.pdf.config.bota.CPDFBotaConfig;
import com.compdfkit.tools.common.pdf.config.bota.CPDFBotaGlobalMenuItem;
import com.compdfkit.tools.common.pdf.config.bota.CPDFBotaItemMenu;
import com.compdfkit.tools.common.pdf.config.bota.CPDFBotaMenusConfig;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Parses the {@code global} section: save behaviour, theme mode, watermark, thumbnail, signature
 * type, search highlight colours, page editor menus and the bottom tabs (BOTA).
 */
final class GlobalConfigParser {

    private GlobalConfigParser() {
    }

    /**
     * @param json the {@code global} object, may be {@code null}.
     * @return the parsed section, never {@code null}.
     * @throws IllegalArgumentException when a search colour cannot be parsed; the caller turns
     *                                  that into a failed parse.
     */
    static GlobalConfig parse(@Nullable JSONObject json) {
        GlobalConfig globalConfig = new GlobalConfig();
        if (json == null) {
            return globalConfig;
        }
        globalConfig.themeMode = GlobalConfig.CThemeMode.fromString(
            JsonReader.string(json, "themeMode", "light"));
        globalConfig.fileSaveExtraFontSubset =
            JsonReader.bool(json, "fileSaveExtraFontSubset", true);
        globalConfig.useSaveIncremental = JsonReader.bool(json, "useSaveIncremental", true);
        globalConfig.enableExitSaveTips = JsonReader.bool(json, "enableExitSaveTips", true);
        parseWatermark(json.optJSONObject("watermark"), globalConfig.watermark);
        parseThumbnail(json.optJSONObject("thumbnail"), globalConfig);
        globalConfig.signatureType = GlobalConfig.CSignatureType.fromString(
            JsonReader.string(json, "signatureType", "manual"));
        globalConfig.enableErrorTips = JsonReader.bool(json, "enableErrorTips", true);
        globalConfig.bota = parseBota(json.optJSONObject("bota"));
        parseSearch(json.optJSONObject("search"), globalConfig);
        parsePageEditor(json.optJSONObject("pageEditor"), globalConfig);
        return globalConfig;
    }

    /**
     * Reads the watermark defaults; the watermark model always exists.
     */
    private static void parseWatermark(@Nullable JSONObject json,
        CPDFWatermarkConfig watermark) {
        if (json == null) {
            return;
        }
        watermark.types = new ArrayList<>();
        JSONArray types = json.optJSONArray("types");
        if (types != null) {
            for (int i = 0; i < types.length(); i++) {
                String type = types.optString(i, null);
                if (type != null && (type.equalsIgnoreCase("text")
                    || type.equalsIgnoreCase("image"))) {
                    String normalized = type.toLowerCase(Locale.ROOT);
                    if (!watermark.types.contains(normalized)) {
                        watermark.types.add(normalized);
                    }
                }
            }
        }
        watermark.saveAsNewFile = JsonReader.bool(json, "saveAsNewFile", true);
        watermark.outsideBackgroundColor = JsonReader.string(json, "outsideBackgroundColor", "");
        watermark.text = JsonReader.string(json, "text", "");
        watermark.image = JsonReader.string(json, "image", "");
        watermark.textSize = JsonReader.integer(json, "textSize", 30);
        watermark.textColor = JsonReader.string(json, "textColor", ConfigDefaults.COLOR_BLACK);
        watermark.scale = json.optDouble("scale", 1.0);
        watermark.rotation = JsonReader.integer(json, "rotation", 0);
        watermark.opacity = JsonReader.integer(json, "opacity", ConfigDefaults.ALPHA_OPAQUE);
        watermark.isFront = JsonReader.bool(json, "isFront", false);
        watermark.isTilePage = JsonReader.bool(json, "isTilePage", false);
    }

    /**
     * Reads the thumbnail page defaults.
     */
    private static void parseThumbnail(@Nullable JSONObject json, GlobalConfig globalConfig) {
        if (json == null) {
            return;
        }
        globalConfig.thumbnail.title = JsonReader.string(json, "title", "");
        globalConfig.thumbnail.backgroundColor =
            JsonReader.string(json, "backgroundColor", "");
        globalConfig.thumbnail.editMode = JsonReader.bool(json, "editMode", true);
    }

    /**
     * Reads the search highlight colours.
     */
    private static void parseSearch(@Nullable JSONObject json, GlobalConfig globalConfig) {
        if (json == null) {
            return;
        }
        JSONObject normalKeyword = json.optJSONObject("normalKeyword");
        if (normalKeyword != null) {
            globalConfig.search.normalKeyword.fillColor =
                JsonReader.color(normalKeyword, "fillColor", "#77FFFF00");
            globalConfig.search.normalKeyword.borderColor =
                JsonReader.color(normalKeyword, "borderColor", "#00000000");
        }
        JSONObject focusKeyword = json.optJSONObject("focusKeyword");
        if (focusKeyword != null) {
            globalConfig.search.focusKeyword.fillColor =
                JsonReader.color(focusKeyword, "fillColor", "#77FF0000");
            globalConfig.search.focusKeyword.borderColor =
                JsonReader.color(focusKeyword, "borderColor", "#00000000");
        }
    }

    /**
     * Reads the page editor menu list; a missing list keeps the model default.
     */
    private static void parsePageEditor(@Nullable JSONObject json, GlobalConfig globalConfig) {
        if (json == null) {
            return;
        }
        JSONArray menusJson = json.optJSONArray("menus");
        if (menusJson == null) {
            return;
        }
        List<CPDFEditorConfig.CPDFEditorMenus> menus = new ArrayList<>();
        for (int i = 0; i < menusJson.length(); i++) {
            String menu = menusJson.optString(i, null);
            if (menu == null) {
                continue;
            }
            CPDFEditorConfig.CPDFEditorMenus editorMenu = ConfigAliases.pageEditorMenu(menu);
            if (editorMenu != null) {
                menus.add(editorMenu);
            }
        }
        globalConfig.pageEditor.menus = menus;
    }

    /**
     * Reads the bottom tab configuration.
     *
     * @return the parsed tabs and menus; an empty model when {@code json} is {@code null}.
     */
    private static CPDFBotaConfig parseBota(@Nullable JSONObject json) {
        CPDFBotaConfig botaConfig = new CPDFBotaConfig();
        if (json == null) {
            return botaConfig;
        }
        List<Integer> tabs = new ArrayList<>();
        JSONArray tabsJson = json.optJSONArray("tabs");
        if (tabsJson != null) {
            for (int i = 0; i < tabsJson.length(); i++) {
                String tab = tabsJson.optString(i, null);
                if (tab == null) {
                    continue;
                }
                Integer tabId = ConfigAliases.botaTab(tab);
                if (tabId != null) {
                    tabs.add(tabId);
                }
            }
        }
        if (!tabs.isEmpty()) {
            botaConfig.tabs = tabs;
        }
        JSONObject menusJson = json.optJSONObject("menus");
        if (menusJson != null) {
            botaConfig.menus = parseBotaMenus(menusJson);
        }
        return botaConfig;
    }

    /**
     * Reads the annotation menus of the bottom tabs.
     */
    private static CPDFBotaMenusConfig parseBotaMenus(JSONObject json) {
        CPDFBotaMenusConfig menus = new CPDFBotaMenusConfig();
        JSONObject annotationsJson = json.optJSONObject("annotations");
        if (annotationsJson == null) {
            return menus;
        }
        CPDFBotaAnnotationMenu annotations = new CPDFBotaAnnotationMenu();
        JSONArray globalArray = annotationsJson.optJSONArray("global");
        if (globalArray != null) {
            List<CPDFBotaGlobalMenuItem> globalItems = new ArrayList<>();
            for (int i = 0; i < globalArray.length(); i++) {
                JSONObject itemJson = globalArray.optJSONObject(i);
                if (itemJson == null) {
                    continue;
                }
                String id = itemJson.optString("id", null);
                if (TextUtils.isEmpty(id)) {
                    continue;
                }
                globalItems.add(new CPDFBotaGlobalMenuItem(id));
            }
            annotations.setGlobal(globalItems);
        }
        JSONArray itemArray = annotationsJson.optJSONArray("item");
        if (itemArray != null) {
            List<CPDFBotaItemMenu> items = new ArrayList<>();
            for (int i = 0; i < itemArray.length(); i++) {
                JSONObject itemJson = itemArray.optJSONObject(i);
                if (itemJson == null) {
                    continue;
                }
                String id = itemJson.optString("id", null);
                if (TextUtils.isEmpty(id)) {
                    continue;
                }
                CPDFBotaItemMenu item = new CPDFBotaItemMenu();
                item.setId(id);
                JSONArray subMenusArray = itemJson.optJSONArray("subMenus");
                if (subMenusArray != null) {
                    List<String> subMenus = new ArrayList<>();
                    for (int j = 0; j < subMenusArray.length(); j++) {
                        String subMenu = subMenusArray.optString(j, null);
                        if (subMenu != null) {
                            subMenus.add(subMenu);
                        }
                    }
                    item.setSubMenus(subMenus);
                }
                items.add(item);
            }
            annotations.setItem(items);
        }
        menus.setAnnotations(annotations);
        return menus;
    }
}
