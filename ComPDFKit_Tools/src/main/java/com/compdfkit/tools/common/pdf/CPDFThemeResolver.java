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

import androidx.annotation.Nullable;
import androidx.annotation.StyleRes;

import com.compdfkit.tools.R;
import com.compdfkit.tools.common.pdf.config.CPDFConfiguration;
import com.compdfkit.tools.common.utils.viewutils.CViewUtils;

/**
 * Resolves the Tools theme for a configuration without touching any global state.
 */
public final class CPDFThemeResolver {

    private CPDFThemeResolver() {
    }

    /**
     * @return {@code ComPDFKit_Theme_Light} or {@code ComPDFKit_Theme_Dark} for the configured
     * theme mode; the system mode follows the dark mode of {@code context}.
     */
    @StyleRes
    public static int resolve(@Nullable Context context, @Nullable CPDFConfiguration configuration) {
        if (configuration == null || configuration.globalConfig == null
            || configuration.globalConfig.themeMode == null) {
            return R.style.ComPDFKit_Theme_Light;
        }
        switch (configuration.globalConfig.themeMode) {
            case Light:
                return R.style.ComPDFKit_Theme_Light;
            case Dark:
                return R.style.ComPDFKit_Theme_Dark;
            default:
                return context != null && CViewUtils.isDarkMode(context)
                    ? R.style.ComPDFKit_Theme_Dark
                    : R.style.ComPDFKit_Theme_Light;
        }
    }
}
