/**
 * Copyright © 2014-2026 PDF Technologies, Inc. All Rights Reserved.
 * <p>
 * THIS SOURCE CODE AND ANY ACCOMPANYING DOCUMENTATION ARE PROTECTED BY INTERNATIONAL COPYRIGHT LAW
 * AND MAY NOT BE RESOLD OR REDISTRIBUTED. USAGE IS BOUND TO THE ComPDFKit LICENSE AGREEMENT.
 * UNAUTHORIZED REPRODUCTION OR DISTRIBUTION IS SUBJECT TO CIVIL AND CRIMINAL PENALTIES.
 * This notice may not be removed from this file.
 */

package com.compdfkit.tools.common.pdf.config.apply;

import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.text.TextUtils;

import com.compdfkit.core.edit.CPDFEditConfig.Builder;
import com.compdfkit.core.edit.CPDFEditManager;
import com.compdfkit.tools.common.pdf.config.CPDFUiStyleConfig;
import com.compdfkit.tools.common.pdf.config.CPDFUiStyleConfig.BorderStyle;
import com.compdfkit.tools.common.pdf.config.CPDFUiStyleConfig.FocusBorderStyle;
import com.compdfkit.tools.common.pdf.config.CPDFUiStyleConfig.FormPreview;
import com.compdfkit.tools.common.pdf.config.CPDFUiStyleConfig.Icons;
import com.compdfkit.tools.common.pdf.config.CPDFUiStyleConfig.RectStyle;
import com.compdfkit.tools.common.pdf.config.CPDFUiStyleConfig.ScreenshotRectStyle;
import com.compdfkit.tools.common.utils.image.CBitmapUtil;
import com.compdfkit.tools.common.utils.viewutils.CViewUtils;
import com.compdfkit.ui.attribute.CPDFReaderAttribute;
import com.compdfkit.ui.reader.CPDFReaderView;

/**
 * Applies the {@code uiStyle} section of the reader view configuration: selection icons, the
 * selection, screenshot, form preview and border styles, and the bookmark icon.
 *
 * <p>The values are handed to the SDK's edit configuration; every block is optional and a
 * missing block keeps the SDK default.</p>
 */
public final class ReaderUiStyleApplier {

    private ReaderUiStyleApplier() {
    }

    /**
     * Applies {@code uiStyleConfig} to {@code readerView}.
     *
     * @param readerView    target reader view, never {@code null}.
     * @param uiStyleConfig style block to apply; must not be {@code null} because the caller
     *                      reads it from a parsed configuration.
     */
    public static void apply(CPDFReaderView readerView, CPDFUiStyleConfig uiStyleConfig) {
        CPDFEditManager editManager = readerView.getEditManager();
        Builder builder = editManager.getEditConfigBuilder();
        applyIcons(readerView, builder, uiStyleConfig.icons);
        applySelectTextColor(builder, uiStyleConfig.selectTextColor);
        applyDisplayPageRect(builder, uiStyleConfig.displayPageRect);
        applyScreenshot(builder, uiStyleConfig.screenshot);
        applyFormPreview(builder, uiStyleConfig.formPreview);
        applyDefaultBorderStyle(builder, uiStyleConfig.defaultBorderStyle);
        applyFocusBorderStyle(builder, uiStyleConfig.focusBorderStyle);
        applyCropImageStyle(builder, uiStyleConfig.cropImageStyle);
        editManager.updateEditConfig(builder.build());
        applyBookmarkIcon(readerView, uiStyleConfig.bookmarkIcon);
    }

    /**
     * Sets the drawables used for text selection and rotation handles.
     */
    private static void applyIcons(CPDFReaderView readerView, Builder builder, Icons icons) {
        if (icons == null) {
            return;
        }
        int selectTextLeftIconResId =
            CBitmapUtil.getBitmapResId(readerView.getContext(), icons.selectTextLeftIcon);
        if (selectTextLeftIconResId != 0) {
            builder.setSelectLeftDrawableRes(selectTextLeftIconResId);
        }
        int selectTextRightIconResId =
            CBitmapUtil.getBitmapResId(readerView.getContext(), icons.selectTextRightIcon);
        if (selectTextRightIconResId != 0) {
            builder.setSelectRightDrawableRes(selectTextRightIconResId);
        }
        int selectTextIconResId =
            CBitmapUtil.getBitmapResId(readerView.getContext(), icons.selectTextIcon);
        if (selectTextIconResId != 0) {
            builder.setSelectDrawableRes(selectTextIconResId);
        }
        int rotationAnnotationIconResId =
            CBitmapUtil.getBitmapResId(readerView.getContext(), icons.rotationAnnotationIcon);
        if (rotationAnnotationIconResId != 0) {
            builder.setRotateAnnotationDrawableRes(rotationAnnotationIconResId);
        }
    }

    /**
     * Sets the text selection colour.
     */
    private static void applySelectTextColor(Builder builder, String selectTextColor) {
        if (!TextUtils.isEmpty(selectTextColor)) {
            builder.setSelectTextColor(Color.parseColor(selectTextColor));
        }
    }

    /**
     * Sets the frame drawn around the page that is currently displayed.
     */
    private static void applyDisplayPageRect(Builder builder, RectStyle rectStyle) {
        if (rectStyle == null) {
            return;
        }
        builder.setDisplayPageRectBorderColor(rectStyle.getBorderColor("#1460F3"));
        builder.setDisplayPageRectBorderAlpha(CViewUtils.getAlphaFromHex(rectStyle.borderColor));
        builder.setDisplayPageRectBorderWidth(rectStyle.borderWidth);
        builder.setDisplayPageRectFillColor(rectStyle.getFillColor("#4D1460F3"));
        builder.setDisplayPageRectFillAlpha(CViewUtils.getAlphaFromHex(rectStyle.fillColor));
        builder.setDisplayPageRectDashArr(rectStyle.borderDashPattern);
    }

    /**
     * Sets the frame drawn while a screenshot is being taken.
     */
    private static void applyScreenshot(Builder builder, ScreenshotRectStyle screenshot) {
        if (screenshot == null) {
            return;
        }
        builder.setScreenshotOutsideColor(screenshot.getOutSideColor("#00000000"));
        builder.setScreenshotBorderColor(screenshot.getBorderColor("#FF0000FF"));
        builder.setScreenshotBorderDash(screenshot.borderDashPattern);
        builder.setScreenshotRectColor(screenshot.getFillColor("#CCE5E5FF"));
        builder.setScreenshotBorderWidth(screenshot.borderWidth);
    }

    /**
     * Sets the overlay drawn on top of a form field while it is being edited.
     */
    private static void applyFormPreview(Builder builder, FormPreview formPreview) {
        if (formPreview == null) {
            return;
        }
        Paint paint = new Paint();
        paint.setAntiAlias(true);
        paint.setColor(formPreview.getColor("#4D1460F3"));
        paint.setStrokeWidth(formPreview.strokeWidth);
        switch (formPreview.style) {
            case "stroke":
                paint.setStyle(Paint.Style.STROKE);
                break;
            case "fill_and_stroke":
                paint.setStyle(Paint.Style.FILL_AND_STROKE);
                break;
            default:
                paint.setStyle(Paint.Style.FILL);
                break;
        }
        builder.setFormPreviewPaint(paint);
    }

    /**
     * Sets the border style used by newly created annotations.
     */
    private static void applyDefaultBorderStyle(Builder builder, BorderStyle borderStyle) {
        if (borderStyle == null) {
            return;
        }
        builder.setDefalutBoardColor(borderStyle.getBorderColor("#FF888888"));
        builder.setDefalutBoardWidth(borderStyle.borderWidth);
        builder.setDefaultBorderDashArr(borderStyle.borderDashPattern);
    }

    /**
     * Sets the border style of the currently focused annotation.
     */
    private static void applyFocusBorderStyle(Builder builder, FocusBorderStyle focusBorderStyle) {
        if (focusBorderStyle == null) {
            return;
        }
        builder.setFocusBorderColor(focusBorderStyle.getBorderColor("#FF2C69DE"));
        builder.setFocusBorderWidth(focusBorderStyle.borderWidth);
        builder.setFocusBorderDashArr(focusBorderStyle.borderDashPattern);
        builder.setTouchNodeColor(focusBorderStyle.getNodeColor("#FF2C69DE"));
    }

    /**
     * Sets the border style of the crop image frame.
     */
    private static void applyCropImageStyle(Builder builder, BorderStyle cropImageStyle) {
        if (cropImageStyle == null) {
            return;
        }
        builder.setCropImageBorderColor(cropImageStyle.getBorderColor("#FF2C69DE"));
        builder.setCropImageBorderWidth(cropImageStyle.borderWidth);
        builder.setCropImageBorderDashArr(cropImageStyle.borderDashPattern);
    }

    /**
     * Sets a custom bitmap for bookmarks, when one is configured and can be decoded.
     */
    private static void applyBookmarkIcon(CPDFReaderView readerView, String bookmarkIcon) {
        if (TextUtils.isEmpty(bookmarkIcon)) {
            return;
        }
        int bookmarkTag = CBitmapUtil.getBitmapResId(readerView.getContext(), bookmarkIcon);
        if (bookmarkTag == 0) {
            return;
        }
        Bitmap bookmarkBitmap = CBitmapUtil.decodeBitmap(readerView.getContext(), bookmarkTag);
        if (bookmarkBitmap == null || bookmarkBitmap.isRecycled()) {
            return;
        }
        Rect bookmarkImageRect =
            new Rect(0, 0, bookmarkBitmap.getWidth(), bookmarkBitmap.getHeight());
        CPDFReaderAttribute readerAttribute = readerView.getReaderAttribute();
        readerAttribute.bookmarkImage = bookmarkBitmap;
        readerAttribute.bookmarkImageRect = bookmarkImageRect;
    }
}
