/**
 * Copyright © 2014-2026 PDF Technologies, Inc. All Rights Reserved.
 * <p>
 * THIS SOURCE CODE AND ANY ACCOMPANYING DOCUMENTATION ARE PROTECTED BY INTERNATIONAL COPYRIGHT LAW
 * AND MAY NOT BE RESOLD OR REDISTRIBUTED. USAGE IS BOUND TO THE ComPDFKit LICENSE AGREEMENT.
 * UNAUTHORIZED REPRODUCTION OR DISTRIBUTION IS SUBJECT TO CIVIL AND CRIMINAL PENALTIES.
 * This notice may not be removed from this file.
 */

package com.compdfkit.tools.common.pdf.config.json;

import android.graphics.Color;

import androidx.annotation.Nullable;

import com.compdfkit.tools.common.pdf.config.FontConfig;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * Small helpers for reading a configuration JSON object.
 *
 * <p>Each method mirrors the {@code JSONObject.optXxx} call it replaces, including the fallback
 * when the key is missing or has the wrong type, so moving a section onto these helpers cannot
 * change what the parser produces.</p>
 */
final class JsonReader {

    /** Maps one raw JSON string to a model value; returning {@code null} skips the entry. */
    interface Mapper<T> {
        @Nullable
        T map(String value);
    }

    private JsonReader() {
    }

    /**
     * @return the string at {@code key}, or {@code fallback} when it is missing.
     */
    static String string(JSONObject json, String key, String fallback) {
        return json.optString(key, fallback);
    }

    /**
     * Safely reads a string field, avoiding the Android {@code org.json.JSONObject.optString}
     * behavior that converts an explicit JSON {@code null} into the literal {@code "null"}.
     *
     * @return the string value for {@code key}, or {@code fallback} when {@code json} is null,
     * the key is missing, or the value is an explicit JSON {@code null}.
     */
    static String nonNullString(@Nullable JSONObject json, String key, String fallback) {
        if (json == null || json.isNull(key)) {
            return fallback;
        }
        return json.optString(key, fallback);
    }

    /**
     * @return the boolean at {@code key}, or {@code fallback} when it is missing.
     */
    static boolean bool(JSONObject json, String key, boolean fallback) {
        return json.optBoolean(key, fallback);
    }

    /**
     * @return the integer at {@code key}, or {@code fallback} when it is missing.
     */
    static int integer(JSONObject json, String key, int fallback) {
        return json.optInt(key, fallback);
    }

    /**
     * @return the number at {@code key} as a float, or {@code fallback} when it is missing.
     */
    static float number(JSONObject json, String key, double fallback) {
        return (float) json.optDouble(key, fallback);
    }

    /**
     * Parses the colour at {@code key}, written as {@code #AARRGGBB} / {@code #RRGGBB}.
     *
     * @throws IllegalArgumentException when the value cannot be parsed; the caller turns that
     *                                  into a failed parse, as before.
     */
    static int color(JSONObject json, String key, String fallback) {
        return Color.parseColor(json.optString(key, fallback));
    }

    /**
     * Reads a numeric array.
     *
     * @return the values in order; an empty array when {@code array} is {@code null}.
     */
    static float[] floatArray(@Nullable JSONArray array) {
        if (array == null) {
            return new float[0];
        }
        float[] values = new float[array.length()];
        for (int i = 0; i < array.length(); i++) {
            values[i] = (float) array.optDouble(i, 0.0);
        }
        return values;
    }

    /**
     * Reads the font of a block that describes it as {@code familyName} / {@code styleName}.
     *
     * @return the font with the configured names, or the defaults when they are missing.
     */
    static FontConfig font(JSONObject json) {
        FontConfig fontConfig = new FontConfig();
        fontConfig.setFamilyName(string(json, "familyName", ConfigDefaults.FONT_FAMILY));
        fontConfig.setStyleName(string(json, "styleName", ConfigDefaults.FONT_STYLE));
        return fontConfig;
    }

    /**
     * Reads a string array and maps every entry to a model value.
     *
     * @param json   object holding the array; may be {@code null}.
     * @param key    key of the array.
     * @param mapper conversion for one entry; {@code null} results are dropped.
     * @return the mapped values, never {@code null}.
     */
    static <T> List<T> list(@Nullable JSONObject json, String key, Mapper<T> mapper) {
        JSONArray array = json == null ? null : json.optJSONArray(key);
        if (array == null) {
            return new ArrayList<>();
        }
        List<T> values = new ArrayList<>(array.length());
        for (int i = 0; i < array.length(); i++) {
            T value = mapper.map(array.optString(i));
            if (value != null) {
                values.add(value);
            }
        }
        return values;
    }
}
