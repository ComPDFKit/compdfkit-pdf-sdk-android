/**
 * Copyright © 2014-2026 PDF Technologies, Inc. All Rights Reserved.
 * <p>
 * THIS SOURCE CODE AND ANY ACCOMPANYING DOCUMENTATION ARE PROTECTED BY INTERNATIONAL COPYRIGHT LAW
 * AND MAY NOT BE RESOLD OR REDISTRIBUTED. USAGE IS BOUND TO THE ComPDFKit LICENSE AGREEMENT.
 * UNAUTHORIZED REPRODUCTION OR DISTRIBUTION IS SUBJECT TO CIVIL AND CRIMINAL PENALTIES.
 * This notice may not be removed from this file.
 */

package com.compdfkit.tools.common.utils.viewutils;


import android.app.Dialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.content.res.TypedArray;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.ContextThemeWrapper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;

import androidx.annotation.IntRange;
import androidx.annotation.Nullable;
import androidx.annotation.StyleRes;
import androidx.appcompat.content.res.AppCompatResources;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;

import com.compdfkit.tools.common.pdf.CPDFApplyConfigUtil;
import com.compdfkit.tools.common.pdf.CPDFInstanceContext;
import com.google.android.material.shape.MaterialShapeDrawable;

public class CViewUtils {

    public static Drawable loadDrawableFromAttributes(Context context, TypedArray typedArray, int index, int defValue) {
        Drawable drawable = null;
        try {
            int resId = typedArray.getResourceId(index, defValue);
            if (resId != -1) {
                drawable = AppCompatResources.getDrawable(context, resId);
            }
            return drawable;
        } catch (Exception e) {
            return null;
        }
    }

    public static int getActionBarSize(Context context){
        TypedValue tv = new TypedValue();
        if (context.getTheme().resolveAttribute(android.R.attr.actionBarSize, tv, true)) {
            int actionBarHeight = TypedValue.complexToDimensionPixelSize(tv.data,context.getResources().getDisplayMetrics());
            return actionBarHeight;
        }else {
            return 0;
        }
    }

    public static int getAttrColor(Context context, int resId){
        TypedValue tv = new TypedValue();
        if (context.getTheme().resolveAttribute(resId, tv, true)) {
            int colorRes = tv.resourceId;
            return ContextCompat.getColor(context, colorRes);
        }else {
            return Color.WHITE;
        }
    }

    public static void applyViewBackground(View view, int defaultColor) {
        int color;
        if (view.getBackground() != null && view.getBackground() instanceof ColorDrawable) {
            ColorDrawable colorDrawable = (ColorDrawable) view.getBackground();
            color = colorDrawable.getColor();
        } else {
            color = defaultColor;
        }
        MaterialShapeDrawable materialShapeDrawable = new MaterialShapeDrawable();
        materialShapeDrawable.setFillColor(ColorStateList.valueOf(color));
        materialShapeDrawable.initializeElevationOverlay(view.getContext());
        materialShapeDrawable.setElevation(ViewCompat.getElevation(view));
        ViewCompat.setBackground(view, materialShapeDrawable);
    }

    public static void applyViewBackground(View view) {

        applyViewBackground(view, getThemeAttrData(view.getContext().getTheme(), android.R.attr.colorPrimary));
    }

    public static void showKeyboard(View view) {
        view.postDelayed(() -> {
            view.setFocusable(true);
            view.setFocusableInTouchMode(true);
            view.requestFocus();
            InputMethodManager imm = (InputMethodManager) view.getContext().getApplicationContext().getSystemService(Context.INPUT_METHOD_SERVICE);
            imm.showSoftInput(view, InputMethodManager.SHOW_FORCED);
        }, 200);
    }

    public static void hideKeyboard(View view) {
        InputMethodManager inputMethodManager = (InputMethodManager) view.getContext().getApplicationContext().getSystemService(Context.INPUT_METHOD_SERVICE);
        inputMethodManager.hideSoftInputFromWindow(view.getWindowToken(), 0);
    }

    public static void hideKeyboard(@Nullable Dialog dialog) {
        if (dialog != null) {
            View view = dialog.getCurrentFocus();
            if (view instanceof EditText) {
                InputMethodManager mInputMethodManager = (InputMethodManager) dialog.getContext().getSystemService(Context.INPUT_METHOD_SERVICE)  ;
                mInputMethodManager.hideSoftInputFromWindow(view.getWindowToken(), InputMethodManager.RESULT_UNCHANGED_SHOWN);
            }
        }
    }

    public static boolean isLandScape(Context context) {
        return context.getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE;
    }

    public static boolean isPad(Context context) {
        return (context.getResources().getConfiguration().screenLayout
                & Configuration.SCREENLAYOUT_SIZE_MASK)
                >= Configuration.SCREENLAYOUT_SIZE_LARGE;
    }

    public static int getThemeAttrResourceId(Resources.Theme theme, int resId){
        try {
            TypedValue typedValue = new TypedValue();
            boolean result = theme.resolveAttribute(resId, typedValue, true );
            if (result){
                return typedValue.resourceId;
            }else {
                return 0;
            }
        }catch (Exception e){
            return 0;
        }
    }
    public static int getThemeAttrData(Resources.Theme theme, int resId){
        try {
            TypedValue typedValue = new TypedValue();
            boolean result = theme.resolveAttribute(resId, typedValue, true);
            int data = typedValue.data;
            if (result){
                return data;
            }else {
                return 0;
            }
        }catch (Exception e){
            return 0;
        }
    }

    public static boolean isDarkMode(Context context){
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q){
            int uiMode = context.getResources().getConfiguration().uiMode;
            return (uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        }else {
            return false;
        }
    }

    public static int getColor(int color,@IntRange(from = 0, to = 255) int alpha){
        return Color.argb(alpha,Color.red(color),Color.green(color),Color.blue(color));
    }

    public static @Nullable FragmentActivity getFragmentActivity(Context context) {
        if (context instanceof FragmentActivity){
            return (FragmentActivity) context;
        }
        Context baseContext = (context instanceof ContextThemeWrapper)
                ? ((ContextThemeWrapper) context).getBaseContext()
                : context;
        if (baseContext instanceof FragmentActivity){
            return (FragmentActivity) baseContext;
        }else {
            return null;
        }
    }

    /**
     * Fragment argument holding the ComPDFKit theme of the document view a dialog belongs to.
     */
    public static final String EXTRA_TOOLS_THEME_ID = "compdfkit_tools_theme_id";

    public static int getThemeStyle(Context context, int themeResId){
        return getThemeStyle(context, themeResId, 0);
    }

    /**
     * @param preferredThemeId theme of the owning document view, or 0 when unknown.
     */
    public static int getThemeStyle(Context context, int themeResId, @StyleRes int preferredThemeId){
        if (preferredThemeId != 0) {
            // UI bound to a document view resolves like that view's own layout: the document
            // theme is layered over the host theme (see CToolsThemeContext), so two documents
            // with different themes in one Activity each get their own dialog style. This also
            // gives non-ComPDFKit hosts (Flutter, React Native) the configured SDK theme.
            Resources.Theme layered = context.getResources().newTheme();
            layered.setTo(context.getTheme());
            layered.applyStyle(preferredThemeId, true);
            int styleId = CViewUtils.getThemeAttrResourceId(layered, themeResId);
            if (styleId != 0) {
                return styleId;
            }
        }

        // Prefer the host Activity's active theme only when it is a ComPDFKit theme.
        // This preserves day/night resource resolution and customized ComPDFKit themes
        // for standalone integrations such as PDFViewer.
        Resources.Theme hostTheme = context.getTheme();
        if (isComPDFKitTheme(hostTheme)) {
            int styleId = CViewUtils.getThemeAttrResourceId(hostTheme, themeResId);
            if (styleId != 0) {
                return styleId;
            }
        }

        // Other hosts (Flutter, React Native, plain AppCompat apps) may still resolve standard
        // attributes such as dialogTheme, so use the theme of the document view this UI belongs
        // to; the configured SDK theme remains the fallback for UI that cannot be traced to a
        // document view.
        int themeId = resolveToolsThemeId(context, preferredThemeId);
        Resources.Theme mTheme = context.getResources().newTheme();
        mTheme.applyStyle(themeId, true);
        return CViewUtils.getThemeAttrResourceId(mTheme, themeResId);
    }

    private static boolean isComPDFKitTheme(Resources.Theme theme) {
        return CViewUtils.getThemeAttrResourceId(theme,
            com.compdfkit.tools.R.attr.compdfkit_BottomSheetDialog_Theme) != 0;
    }

    public static LayoutInflater getThemeLayoutInflater(Context context){
        int themeId = resolveToolsThemeId(context, 0);
        Context wrapper = new ContextThemeWrapper(context, themeId);
        LayoutInflater themedInflater = LayoutInflater.from(context).cloneInContext(wrapper);
        return themedInflater;
    }

    @SuppressWarnings("deprecation")
    private static int resolveToolsThemeId(Context context, @StyleRes int preferredThemeId) {
        if (preferredThemeId != 0) {
            return preferredThemeId;
        }
        int contextThemeId = CToolsThemeContext.find(context);
        if (contextThemeId != 0) {
            return contextThemeId;
        }
        return CPDFApplyConfigUtil.getInstance().getGlobalThemeId();
    }

    /**
     * Theme of the document view {@code fragment} belongs to: its {@link #EXTRA_TOOLS_THEME_ID}
     * argument, or that of the nearest parent fragment carrying one or hosting a document view.
     *
     * @return the theme, or 0 when unknown.
     */
    @StyleRes
    public static int findToolsThemeId(@Nullable Fragment fragment) {
        Fragment current = fragment;
        while (current != null) {
            Bundle args = current.getArguments();
            if (args != null && args.getInt(EXTRA_TOOLS_THEME_ID, 0) != 0) {
                return args.getInt(EXTRA_TOOLS_THEME_ID);
            }
            CPDFInstanceContext instanceContext = CPDFInstanceContext.get(current.getView());
            if (instanceContext != null && instanceContext.getThemeId() != 0) {
                return instanceContext.getThemeId();
            }
            current = current.getParentFragment();
        }
        return 0;
    }

    /**
     * Gives {@code target} (typically a dialog shown on the Activity) the theme of the document
     * view that owns {@code source}. Must be called before the fragment is shown.
     */
    public static void bindToolsTheme(@Nullable Fragment target, @Nullable View source) {
        CPDFInstanceContext instanceContext = CPDFInstanceContext.get(source);
        int themeId = instanceContext != null ? instanceContext.getThemeId() : 0;
        if (themeId == 0) {
            themeId = source != null ? CToolsThemeContext.find(source.getContext()) : 0;
        }
        putToolsThemeId(target, themeId);
    }

    /**
     * Same as {@link #bindToolsTheme(Fragment, View)}, for callers that only have the context of
     * a view inside the document view (for example {@code readerView.getContext()}).
     */
    public static void bindToolsTheme(@Nullable Fragment target, @Nullable Context source) {
        putToolsThemeId(target, CToolsThemeContext.find(source));
    }

    /**
     * Same as {@link #bindToolsTheme(Fragment, View)}, for dialogs opened from a fragment that
     * belongs to a document view (for example a BOTA page).
     */
    public static void bindToolsTheme(@Nullable Fragment target, @Nullable Fragment source) {
        putToolsThemeId(target, findToolsThemeId(source));
    }

    private static void putToolsThemeId(@Nullable Fragment target, @StyleRes int themeId) {
        if (target == null || themeId == 0) {
            return;
        }
        Bundle args = target.getArguments() != null ? target.getArguments() : new Bundle();
        args.putInt(EXTRA_TOOLS_THEME_ID, themeId);
        target.setArguments(args);
    }

    public static boolean isInDesktopWindowMode(FragmentActivity activity) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            if (activity.isInMultiWindowMode()) return true;
        }

        Rect bounds = new Rect();
        activity.getWindowManager().getDefaultDisplay().getRectSize(bounds);

        DisplayMetrics dm = new DisplayMetrics();
        activity.getWindowManager().getDefaultDisplay().getMetrics(dm);

        return bounds.width() < dm.widthPixels || bounds.height() < dm.heightPixels;
    }


    public static int getAlphaFromHex(String hexColor) {
        if (hexColor == null) {
            return 255;
        }

        hexColor = hexColor.replace("#", "").trim();

        if (hexColor.length() == 6) {
            return 255; // defalut alpha
        } else if (hexColor.length() == 8) {
            String alphaStr = hexColor.substring(0, 2);
            return Integer.parseInt(alphaStr, 16);
        } else {
            return 255;
        }
    }
}
