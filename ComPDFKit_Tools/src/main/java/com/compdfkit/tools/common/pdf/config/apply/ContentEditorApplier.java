/**
 * Copyright © 2014-2026 PDF Technologies, Inc. All Rights Reserved.
 * <p>
 * THIS SOURCE CODE AND ANY ACCOMPANYING DOCUMENTATION ARE PROTECTED BY INTERNATIONAL COPYRIGHT LAW
 * AND MAY NOT BE RESOLD OR REDISTRIBUTED. USAGE IS BOUND TO THE ComPDFKit LICENSE AGREEMENT.
 * UNAUTHORIZED REPRODUCTION OR DISTRIBUTION IS SUBJECT TO CIVIL AND CRIMINAL PENALTIES.
 * This notice may not be removed from this file.
 */

package com.compdfkit.tools.common.pdf.config.apply;

import com.compdfkit.core.annotation.CPDFTextAttribute;
import com.compdfkit.tools.common.pdf.config.ContentEditorConfig;
import com.compdfkit.tools.common.views.pdfview.CPDFViewCtrl;
import com.compdfkit.tools.contenteditor.CEditToolbar;
import com.compdfkit.ui.attribute.CPDFAnnotAttribute;
import com.compdfkit.ui.attribute.CPDFEditorTextAttr;

/**
 * Installs the content editor defaults of a configuration: the available editor tools and types,
 * plus the text style used when new text is added to the page.
 */
public final class ContentEditorApplier {

    private ContentEditorApplier() {
    }

    /**
     * Applies {@code editorConfig} to the document and its content editor toolbar.
     *
     * @param pdfView      target document view, never {@code null}.
     * @param editToolbar  content editor toolbar, never {@code null}.
     * @param editorConfig content editor section of the configuration, never {@code null}.
     */
    public static void apply(CPDFViewCtrl pdfView, CEditToolbar editToolbar,
        ContentEditorConfig editorConfig) {
        editToolbar.setTools(editorConfig.availableTools);
        editToolbar.setEditType(
            editorConfig.availableTypes.toArray(new ContentEditorConfig.ContentEditorType[0]));
        ContentEditorConfig.TextAttr textAttr = editorConfig.initAttribute.text;
        CPDFAnnotAttribute annotAttribute =
            pdfView.getCPdfReaderView().getReaderAttribute().getAnnotAttribute();
        CPDFEditorTextAttr editorTextAttr = annotAttribute.getEditorTextAttr();
        editorTextAttr.setAlpha(textAttr.getFontColorAlpha());
        editorTextAttr.setAlignment(textAttr.getAlignment());
        editorTextAttr.setTextAttribute(new CPDFTextAttribute(
            FontNames.resolve(textAttr.getFontConfig()), textAttr.getFontSize(),
            textAttr.getFontColor()));
        editorTextAttr.onstore();
    }
}
