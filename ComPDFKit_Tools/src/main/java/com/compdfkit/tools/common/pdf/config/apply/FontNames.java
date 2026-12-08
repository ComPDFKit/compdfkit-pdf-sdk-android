/**
 * Copyright © 2014-2026 PDF Technologies, Inc. All Rights Reserved.
 * <p>
 * THIS SOURCE CODE AND ANY ACCOMPANYING DOCUMENTATION ARE PROTECTED BY INTERNATIONAL COPYRIGHT LAW
 * AND MAY NOT BE RESOLD OR REDISTRIBUTED. USAGE IS BOUND TO THE ComPDFKit LICENSE AGREEMENT.
 * UNAUTHORIZED REPRODUCTION OR DISTRIBUTION IS SUBJECT TO CIVIL AND CRIMINAL PENALTIES.
 * This notice may not be removed from this file.
 */

package com.compdfkit.tools.common.pdf.config.apply;

import android.text.TextUtils;

import com.compdfkit.core.annotation.CPDFTextAttribute;
import com.compdfkit.core.document.CPDFSdk;
import com.compdfkit.tools.common.pdf.config.FontConfig;

/**
 * Resolves the PostScript font name the SDK expects from the font settings of a configuration.
 *
 * <p>Configuration files may either spell out a PostScript name directly or describe the font as
 * a family name plus a style name; both are supported here. The resolution needs the SDK to be
 * initialized, so it happens when a configuration is applied rather than when it is parsed.</p>
 */
public final class FontNames {

    private FontNames() {
    }

    /**
     * Resolves the PostScript name for one configured attribute.
     *
     * @param configuredPsName PostScript name from the configuration; when empty the name is
     *                         derived from {@code fontConfig}.
     * @param fontConfig       family and style of the font, may be {@code null}.
     * @return the name to hand to the SDK, never {@code null}.
     */
    public static String resolve(String configuredPsName, FontConfig fontConfig) {
        if (!TextUtils.isEmpty(configuredPsName)) {
            return configuredPsName;
        }
        return resolve(fontConfig);
    }

    /**
     * Resolves the PostScript name from a family / style description.
     *
     * @param fontConfig family and style of the font, may be {@code null}.
     * @return the SDK font name, or the SDK default font name when the SDK is not initialized or
     * no font is configured.
     */
    public static String resolve(FontConfig fontConfig) {
        if (!CPDFSdk.isInitialized() || fontConfig == null) {
            return CPDFTextAttribute.FontNameHelper.Font_Default_Type;
        }
        return CPDFTextAttribute.FontNameHelper.obtainFontName(
            fontConfig.getFamilyName(), fontConfig.getStyleName());
    }
}
