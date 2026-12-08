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

import com.compdfkit.tools.common.pdf.config.CustomToolbarItem;
import com.compdfkit.tools.common.pdf.config.ToolbarConfig;
import com.compdfkit.tools.common.views.CPDFToolBarMenuHelper.ToolBarAction;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * Parses the {@code toolbarConfig} section: which actions the toolbars hold, custom items, and
 * which toolbars are visible.
 */
final class ToolbarConfigParser {

    private ToolbarConfigParser() {
    }

    /**
     * @param json the {@code toolbarConfig} object, may be {@code null}.
     * @return the parsed section; the model defaults when {@code json} is {@code null}.
     */
    static ToolbarConfig parse(@Nullable JSONObject json) {
        if (json == null) {
            return ToolbarConfig.normal();
        }
        ToolbarConfig toolbarConfig = new ToolbarConfig();
        toolbarConfig.toolbarLeftItems =
            JsonReader.list(json, "toolbarLeftItems", ToolBarAction::fromString);
        toolbarConfig.toolbarRightItems =
            JsonReader.list(json, "toolbarRightItems", ToolBarAction::fromString);
        toolbarConfig.availableMenus =
            JsonReader.list(json, "availableMenus", ToolBarAction::fromString);
        toolbarConfig.customToolbarLeftItems = parseCustomItems(json, "customToolbarLeftItems");
        toolbarConfig.customToolbarRightItems = parseCustomItems(json, "customToolbarRightItems");
        toolbarConfig.customMoreMenuItems = parseCustomItems(json, "customMoreMenuItems");
        toolbarConfig.mainToolbarVisible = JsonReader.bool(json, "mainToolbarVisible", true);
        toolbarConfig.mainToolbarTitleVisible =
            JsonReader.bool(json, "mainToolbarTitleVisible", true);
        toolbarConfig.annotationToolbarVisible =
            JsonReader.bool(json, "annotationToolbarVisible", true);
        toolbarConfig.contentEditorToolbarVisible =
            JsonReader.bool(json, "contentEditorToolbarVisible", true);
        toolbarConfig.formToolbarVisible = JsonReader.bool(json, "formToolbarVisible", true);
        toolbarConfig.signatureToolbarVisible =
            JsonReader.bool(json, "signatureToolbarVisible", true);
        toolbarConfig.showInkToggleButton = JsonReader.bool(json, "showInkToggleButton", true);
        return toolbarConfig;
    }

    /**
     * Parses one list of custom toolbar items.
     *
     * @param json object holding the list.
     * @param key  key of the list.
     * @return the items, never {@code null}.
     */
    private static List<CustomToolbarItem> parseCustomItems(JSONObject json, String key) {
        List<CustomToolbarItem> items = new ArrayList<>();
        JSONArray array = json.optJSONArray(key);
        if (array == null) {
            return items;
        }
        for (int i = 0; i < array.length(); i++) {
            JSONObject itemJson = array.optJSONObject(i);
            if (itemJson == null) {
                continue;
            }
            CustomToolbarItem item = new CustomToolbarItem();
            item.identifier = itemJson.optString("identifier", "");
            item.title = itemJson.optString("title", "");
            item.icon = itemJson.optString("icon", "");
            item.action = ToolBarAction.fromString(itemJson.optString("action", ""));
            items.add(item);
        }
        return items;
    }
}
