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
import android.text.TextUtils;

import androidx.annotation.Nullable;

import com.compdfkit.core.annotation.form.CPDFWidget;
import com.compdfkit.tools.common.pdf.config.CPDFConfiguration;
import com.compdfkit.tools.common.pdf.config.json.CPDFConfigurationParser;
import com.compdfkit.tools.common.utils.CFileUtils;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

/**
 * Public entry points for building a {@link CPDFConfiguration}.
 *
 * <p>Parsing itself lives in {@link CPDFConfigurationParser}; this class keeps the method names
 * and semantics that integrations and the Flutter / RN plugins call, so the split of the parser
 * into section classes stays invisible to them:</p>
 * <ul>
 *   <li>{@link #fromJson} parses a document and returns {@code null} when it is invalid,</li>
 *   <li>{@link #normalConfig} reads a document from the app's assets,</li>
 *   <li>{@link #defaultConfig} returns the configuration shipped inside ComPDFKit_Tools,</li>
 *   <li>{@link #copy} produces an independent copy of a configuration,</li>
 *   <li>{@link #getWidgetType} maps a form widget name to its type.</li>
 * </ul>
 */
public class CPDFConfigurationUtils {

    private static final String LOG_TAG = "CPDFConfiguration";

    /**
     * Reads a configuration document from the app's assets and parses it.
     *
     * @param context  context used to open the asset.
     * @param fileName asset name, for example {@code tools_default_configuration.json}.
     * @return the parsed configuration, or {@code null} when the asset is empty or invalid.
     */
    public static CPDFConfiguration normalConfig(Context context, String fileName) {
        String json = CFileUtils.readStringFromAssets(context, fileName);
        if (!TextUtils.isEmpty(json)) {
            return fromJson(json);
        }
        return null;
    }

    /**
     * Asset file name of the configuration shipped inside {@code ComPDFKit_Tools}.
     * <p>
     * An application can override it by placing a file with the same name in its own
     * {@code src/main/assets} directory. See {@link #defaultConfig(Context)}.
     */
    public static final String DEFAULT_CONFIGURATION_ASSET = "tools_default_configuration.json";

    /**
     * Returns the built-in default configuration.
     *
     * <p>Reads {@value #DEFAULT_CONFIGURATION_ASSET} from the application assets. The file shipped
     * with {@code ComPDFKit_Tools} is used unless the application provides its own file with the
     * same name.
     *
     * <p>Every call returns a new, independent instance, so the caller may modify the returned
     * configuration without affecting other callers.
     *
     * @param context context used to read the assets
     * @return the default configuration, or {@code null} when the asset cannot be read or parsed
     */
    public static CPDFConfiguration defaultConfig(Context context) {
        // normalConfig() parses a fresh object graph on every call; copy() keeps the
        // independence guarantee explicit should the parse result ever be cached.
        return copy(normalConfig(context, DEFAULT_CONFIGURATION_ASSET));
    }

    /**
     * Deep copy of {@code configuration}, so the copy can be changed without affecting other
     * holders of the original. Returns the original when it cannot be copied.
     */
    @Nullable
    public static CPDFConfiguration copy(@Nullable CPDFConfiguration configuration) {
        if (configuration == null) {
            return null;
        }
        try {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
                out.writeObject(configuration);
            }
            try (ObjectInputStream in = new ObjectInputStream(
                new ByteArrayInputStream(bytes.toByteArray()))) {
                return (CPDFConfiguration) in.readObject();
            }
        } catch (Exception e) {
            android.util.Log.w(LOG_TAG, "Configuration copy failed, sharing the original", e);
            return configuration;
        }
    }

    /**
     * Parses a configuration document.
     *
     * @param json the configuration document.
     * @return the parsed configuration, or {@code null} when it is invalid.
     */
    public static CPDFConfiguration fromJson(String json) {
        return CPDFConfigurationParser.parse(json);
    }

    /**
     * Maps a form widget name, as written in the configuration, to its widget type.
     *
     * @param key widget name, case-insensitive.
     * @return the matching type, or {@link CPDFWidget.WidgetType#Widget_Unknown}.
     */
    public static CPDFWidget.WidgetType getWidgetType(String key) {
        return CPDFConfigurationParser.widgetType(key);
    }
}
