/**
 * Copyright © 2014-2026 PDF Technologies, Inc. All Rights Reserved.
 * <p>
 * THIS SOURCE CODE AND ANY ACCOMPANYING DOCUMENTATION ARE PROTECTED BY INTERNATIONAL COPYRIGHT LAW
 * AND MAY NOT BE RESOLD OR REDISTRIBUTED. USAGE IS BOUND TO THE ComPDFKit LICENSE AGREEMENT.
 * UNAUTHORIZED REPRODUCTION OR DISTRIBUTION IS SUBJECT TO CIVIL AND CRIMINAL PENALTIES.
 * This notice may not be removed from this file.
 */

package com.compdfkit.tools.common.pdf.config.apply;

import com.compdfkit.core.annotation.CPDFBorderStyle;
import com.compdfkit.core.annotation.CPDFLineAnnotation;
import com.compdfkit.tools.annotation.pdfannotationbar.CAnnotationToolbar;
import com.compdfkit.tools.common.pdf.config.AnnotationsConfig;
import com.compdfkit.tools.common.pdf.config.annot.AnnotFreetextAttr;
import com.compdfkit.tools.common.pdf.config.annot.AnnotShapeAttr;
import com.compdfkit.tools.common.pdf.config.annot.AnnotationsAttributes;
import com.compdfkit.tools.common.views.pdfproperties.CAnnotationType;
import com.compdfkit.tools.common.views.pdfproperties.pdfstyle.CAnnotStyle;
import com.compdfkit.tools.common.views.pdfproperties.pdfstyle.CStyleType;
import com.compdfkit.tools.common.views.pdfproperties.pdfstyle.manager.CStyleManager;
import com.compdfkit.tools.common.views.pdfview.CPDFViewCtrl;

/**
 * Installs the annotation defaults of a configuration: the style of each annotation type, the
 * available annotation tools and the tool list of the annotation toolbar.
 *
 * <p>The styles are registered with {@link CStyleManager}, which the SDK consults whenever an
 * annotation is created, so this has to run after the document was opened.</p>
 */
public final class AnnotationStyleApplier {

    private AnnotationStyleApplier() {
    }

    /**
     * Applies {@code annotationsConfig} to the document and its annotation toolbar.
     *
     * @param pdfView          target document view, never {@code null}.
     * @param annotationToolbar toolbar showing the available annotation tools, never
     *                          {@code null}.
     * @param annotationsConfig annotation section of the configuration, never {@code null}.
     */
    public static void apply(CPDFViewCtrl pdfView, CAnnotationToolbar annotationToolbar,
        AnnotationsConfig annotationsConfig) {
        AnnotationsAttributes attributes = annotationsConfig.initAttribute;
        CStyleManager.Builder builder = new CStyleManager.Builder()
            .setNote(attributes.note.getColor(), attributes.note.getAlpha())
            .setMarkup(CStyleType.ANNOT_HIGHLIGHT, attributes.highlight.getColor(),
                attributes.highlight.getAlpha())
            .setMarkup(CStyleType.ANNOT_UNDERLINE, attributes.underline.getColor(),
                attributes.underline.getAlpha())
            .setMarkup(CStyleType.ANNOT_SQUIGGLY, attributes.squiggly.getColor(),
                attributes.squiggly.getAlpha())
            .setMarkup(CStyleType.ANNOT_STRIKEOUT, attributes.strikeout.getColor(),
                attributes.strikeout.getAlpha())
            .setInkAttribute(attributes.ink.getColor(), attributes.ink.getAlpha(),
                (int) attributes.ink.getBorderWidth(), (int) attributes.ink.getEraserWidth());
        applyShapeAttrs(builder, attributes);
        applyFreeTextAttr(builder, attributes.freeText);
        builder.init(pdfView, true);
        annotationToolbar.setAnnotationList(
            annotationsConfig.availableTypes.toArray(new CAnnotationType[0]));
        annotationToolbar.setTools(annotationsConfig.availableTools);
    }

    /**
     * Registers the square, circle, line and arrow defaults.
     */
    private static void applyShapeAttrs(CStyleManager.Builder builder,
        AnnotationsAttributes attributes) {
        applyShapeAttr(CStyleType.ANNOT_SQUARE, attributes.square, builder);
        applyShapeAttr(CStyleType.ANNOT_CIRCLE, attributes.circle, builder);
        applyShapeAttr(CStyleType.ANNOT_LINE, attributes.line, builder);
        applyShapeAttr(CStyleType.ANNOT_ARROW, attributes.arrow, builder);
    }

    /**
     * Registers one shape default; arrows and lines additionally carry their line end types.
     */
    private static void applyShapeAttr(CStyleType styleType, AnnotShapeAttr shapeAttr,
        CStyleManager.Builder builder) {
        AnnotShapeAttr.ShapeBorderStyle shapeBorderStyle = shapeAttr.getBorderStyle();
        if (styleType == CStyleType.ANNOT_ARROW) {
            builder.setShapeArrow(
                shapeAttr.getBorderColor(),
                shapeAttr.getBorderAlpha(),
                shapeAttr.getFillColor(),
                shapeAttr.getBorderAlpha(),
                shapeAttr.getBorderWidth(),
                CPDFLineAnnotation.LineType.valueOf(shapeAttr.getStartLineType().id),
                CPDFLineAnnotation.LineType.valueOf(shapeAttr.getTailLineType().id),
                new CPDFBorderStyle(CPDFBorderStyle.Style.valueOf(shapeBorderStyle.borderStyle.id),
                    shapeAttr.getBorderWidth(),
                    new float[]{
                        shapeBorderStyle.dashWidth,
                        shapeBorderStyle.dashGap,
                    }
                ));
        } else if (styleType == CStyleType.ANNOT_LINE) {
            builder.setShape(styleType,
                shapeAttr.getBorderColor(),
                shapeAttr.getBorderAlpha(),
                shapeAttr.getFillColor(),
                shapeAttr.getBorderAlpha(),
                shapeAttr.getBorderWidth(),
                new CPDFBorderStyle(CPDFBorderStyle.Style.valueOf(shapeBorderStyle.borderStyle.id),
                    shapeAttr.getBorderWidth(),
                    new float[]{
                        shapeBorderStyle.dashWidth,
                        shapeBorderStyle.dashGap,
                    })
            );
        } else {
            CAnnotStyle shapeAnnotStyle = new CAnnotStyle(styleType);
            shapeAnnotStyle.setBorderColor(shapeAttr.getBorderColor());
            shapeAnnotStyle.setLineColorOpacity(shapeAttr.getColorAlpha());
            shapeAnnotStyle.setFillColor(shapeAttr.getFillColor());
            shapeAnnotStyle.setFillColorOpacity(shapeAttr.getColorAlpha());
            shapeAnnotStyle.setBorderWidth(shapeAttr.getBorderWidth());
            shapeAnnotStyle.setBorderStyle(new CPDFBorderStyle(
                CPDFBorderStyle.Style.valueOf(shapeBorderStyle.borderStyle.id),
                shapeAttr.getBorderWidth(),
                new float[]{
                    shapeBorderStyle.dashWidth,
                    shapeBorderStyle.dashGap,
                }));
            shapeAnnotStyle.setBordEffectType(shapeAttr.getBorderEffectType());
            builder.setAnnotStyle(shapeAnnotStyle);
        }
    }

    /**
     * Registers the free text default.
     */
    private static void applyFreeTextAttr(CStyleManager.Builder builder,
        AnnotFreetextAttr freetextAttr) {
        CAnnotStyle style = new CAnnotStyle(CStyleType.ANNOT_FREETEXT);
        style.setFontColor(freetextAttr.getFontColor());
        style.setTextColorOpacity(freetextAttr.getFontColorAlpha());
        style.setFontSize(freetextAttr.getFontSize());
        style.setExternFontName(
            FontNames.resolve(freetextAttr.getPsName(), freetextAttr.getFontConfig()));
        style.setAlignment(freetextAttr.getAnnotStyleAlignment());
        builder.setAnnotStyle(style);
    }
}
