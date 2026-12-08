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

import com.compdfkit.tools.common.pdf.config.CreationConfig;

import org.json.JSONObject;

/**
 * Parses the {@code creationConfig} section, which controls how new annotations behave right
 * after they are created.
 */
final class CreationConfigParser {

    private CreationConfigParser() {
    }

    /**
     * @param json the {@code creationConfig} object, may be {@code null}.
     * @return the parsed section; the model defaults when {@code json} is {@code null}.
     */
    static CreationConfig parse(@Nullable JSONObject json) {
        CreationConfig creationConfig = new CreationConfig();
        if (json == null) {
            return creationConfig;
        }
        creationConfig.continuousCreation = JsonReader.bool(json, "continuousCreation", true);
        creationConfig.autoSelectCreatedAnnotation =
            JsonReader.bool(json, "autoSelectCreatedAnnotation", true);
        return creationConfig;
    }
}
