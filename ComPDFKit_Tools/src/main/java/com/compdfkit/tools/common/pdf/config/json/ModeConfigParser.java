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

import com.compdfkit.tools.common.pdf.config.CPDFUIVisibilityMode;
import com.compdfkit.tools.common.pdf.config.ModeConfig;
import com.compdfkit.tools.common.views.pdfview.CPreviewMode;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Locale;

/**
 * Parses the {@code modeConfig} section: which modes are available and which one a document opens
 * in, plus whether the UI is shown at all.
 */
final class ModeConfigParser {

    private ModeConfigParser() {
    }

    /**
     * @param json the {@code modeConfig} object, may be {@code null}.
     * @return the parsed section; the model defaults when {@code json} is {@code null}.
     */
    static ModeConfig parse(@Nullable JSONObject json) {
        if (json == null) {
            return ModeConfig.normal();
        }
        ModeConfig modeConfig = ModeConfig.normal();
        modeConfig.uiVisibilityMode = parseVisibilityMode(
            json.optString("uiVisibilityMode", "automatic"));
        CPreviewMode initialMode = CPreviewMode.fromAlias(json.optString("initialViewMode"));
        modeConfig.initialViewMode = initialMode != null ? initialMode : CPreviewMode.Viewer;
        modeConfig.availableViewModes = parseAvailableModes(
            json.optJSONArray("availableViewModes"));
        return modeConfig;
    }

    /**
     * @return the visibility mode for {@code value}; unknown words mean {@code automatic}.
     */
    private static CPDFUIVisibilityMode parseVisibilityMode(String value) {
        switch (value.toLowerCase(Locale.ROOT)) {
            case "always":
                return CPDFUIVisibilityMode.ALWAYS;
            case "never":
                return CPDFUIVisibilityMode.NEVER;
            default:
                return CPDFUIVisibilityMode.AUTOMATIC;
        }
    }

    /**
     * Parses the list of modes the user may switch to.
     *
     * <p>A missing or empty array means "viewer only"; an array with entries keeps only the
     * entries it recognizes, so an array of unknown words yields an empty list — the same result
     * as before the refactor.</p>
     */
    private static ArrayList<CPreviewMode> parseAvailableModes(@Nullable JSONArray array) {
        ArrayList<CPreviewMode> modes = new ArrayList<>();
        if (array != null && array.length() > 0) {
            for (int i = 0; i < array.length(); i++) {
                CPreviewMode mode = CPreviewMode.fromAlias(array.optString(i, ""));
                if (mode != null) {
                    modes.add(mode);
                }
            }
        } else {
            modes.add(CPreviewMode.Viewer);
        }
        return modes;
    }
}
