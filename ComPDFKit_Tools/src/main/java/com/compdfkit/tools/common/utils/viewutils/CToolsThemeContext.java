/**
 * Copyright © 2014-2026 PDF Technologies, Inc. All Rights Reserved.
 * <p>
 * THIS SOURCE CODE AND ANY ACCOMPANYING DOCUMENTATION ARE PROTECTED BY INTERNATIONAL COPYRIGHT LAW
 * AND MAY NOT BE RESOLD OR REDISTRIBUTED. USAGE IS BOUND TO THE ComPDFKit LICENSE AGREEMENT.
 * UNAUTHORIZED REPRODUCTION OR DISTRIBUTION IS SUBJECT TO CIVIL AND CRIMINAL PENALTIES.
 * This notice may not be removed from this file.
 */

package com.compdfkit.tools.common.utils.viewutils;

import android.content.Context;
import android.content.ContextWrapper;
import android.view.ContextThemeWrapper;

import androidx.annotation.Nullable;
import androidx.annotation.StyleRes;

/**
 * Theme wrapper that remembers which ComPDFKit theme it applies, so views and popups created
 * from it keep the theme of the document view they belong to.
 */
public class CToolsThemeContext extends ContextThemeWrapper {

    @StyleRes
    private final int toolsThemeId;

    public CToolsThemeContext(Context base, @StyleRes int themeId) {
        super(base, themeId);
        this.toolsThemeId = themeId;
    }

    @StyleRes
    public int getToolsThemeId() {
        return toolsThemeId;
    }

    /**
     * @return the theme of the nearest {@link CToolsThemeContext} wrapping {@code context}, or 0.
     */
    @StyleRes
    public static int find(@Nullable Context context) {
        Context current = context;
        while (current != null) {
            if (current instanceof CToolsThemeContext) {
                return ((CToolsThemeContext) current).toolsThemeId;
            }
            if (!(current instanceof ContextWrapper)) {
                return 0;
            }
            Context base = ((ContextWrapper) current).getBaseContext();
            if (base == current) {
                return 0;
            }
            current = base;
        }
        return 0;
    }
}
