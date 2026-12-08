/**
 * Copyright © 2014-2026 PDF Technologies, Inc. All Rights Reserved.
 * <p>
 * THIS SOURCE CODE AND ANY ACCOMPANYING DOCUMENTATION ARE PROTECTED BY INTERNATIONAL COPYRIGHT LAW
 * AND MAY NOT BE RESOLD OR REDISTRIBUTED. USAGE IS BOUND TO THE ComPDFKit LICENSE AGREEMENT.
 * UNAUTHORIZED REPRODUCTION OR DISTRIBUTION IS SUBJECT TO CIVIL AND CRIMINAL PENALTIES.
 * This notice may not be removed from this file.
 */

package com.compdfkit.tools.common.pdf.config.apply;

import com.compdfkit.core.annotation.form.CPDFWidget;
import com.compdfkit.tools.common.pdf.config.FormsConfig;
import com.compdfkit.tools.common.pdf.config.forms.FormsAttr;
import com.compdfkit.tools.common.pdf.config.forms.FormsAttributes;
import com.compdfkit.tools.common.pdf.config.forms.FormsCheckBoxAttr;
import com.compdfkit.tools.common.pdf.config.forms.FormsComboBoxAttr;
import com.compdfkit.tools.common.pdf.config.forms.FormsListBoxAttr;
import com.compdfkit.tools.common.pdf.config.forms.FormsPushButtonAttr;
import com.compdfkit.tools.common.pdf.config.forms.FormsRadioButtonAttr;
import com.compdfkit.tools.common.pdf.config.forms.FormsTextFieldAttr;
import com.compdfkit.tools.common.views.pdfproperties.pdfstyle.CAnnotStyle;
import com.compdfkit.tools.common.views.pdfproperties.pdfstyle.CStyleType;
import com.compdfkit.tools.common.views.pdfproperties.pdfstyle.manager.CStyleManager;
import com.compdfkit.tools.common.views.pdfview.CPDFViewCtrl;
import com.compdfkit.tools.forms.pdfformbar.CFormToolbar;

/**
 * Installs the form field defaults of a configuration: the style of every widget type and the
 * available form tools.
 */
public final class FormStyleApplier {

    private FormStyleApplier() {
    }

    /**
     * Applies {@code formsConfig} to the document and its form toolbar.
     *
     * @param pdfView     target document view, never {@code null}.
     * @param formToolbar form toolbar, never {@code null}.
     * @param formsConfig form section of the configuration, never {@code null}.
     */
    public static void apply(CPDFViewCtrl pdfView, CFormToolbar formToolbar,
        FormsConfig formsConfig) {
        formToolbar.setFormList(formsConfig.availableTypes.toArray(new CPDFWidget.WidgetType[0]));
        formToolbar.setTools(formsConfig.availableTools);
        FormsAttributes attributes = formsConfig.initAttribute;
        CStyleManager.Builder builder = new CStyleManager.Builder();
        applyTextFieldStyle(builder, attributes.textField);
        FormsCheckBoxAttr checkBox = attributes.checkBox;
        FormsRadioButtonAttr radioButton = attributes.radioButton;
        builder.setCheckBox(checkBox.getBorderColor(), checkBox.getFillColor(),
                checkBox.getCheckedColor(), (int) checkBox.getBorderWidth(),
                checkBox.checkedStyle, checkBox.isChecked)
            .setRadioButton(radioButton.getBorderColor(), radioButton.getFillColor(),
                radioButton.getCheckedColor(), (int) radioButton.getBorderWidth(),
                radioButton.checkedStyle, radioButton.isChecked);
        applyListBoxStyle(builder, attributes.listBox);
        applyComboBoxStyle(builder, attributes.comboBox);
        applyPushButtonStyle(builder, attributes.pushButton);
        applySignatureFieldsStyle(builder, attributes.signatureFields);
        builder.init(pdfView, true);
    }

    /**
     * Registers the text field default.
     */
    private static void applyTextFieldStyle(CStyleManager.Builder builder,
        FormsTextFieldAttr textField) {
        CAnnotStyle style = new CAnnotStyle(CStyleType.FORM_TEXT_FIELD);
        style.setFillColor(textField.getFillColor());
        style.setBorderColor(textField.getBorderColor());
        style.setBorderWidth(textField.getBorderWidth());
        style.setFontColor(textField.getFontColor());
        style.setFontSize((int) textField.getFontSize());
        style.setAlignment(textField.getAnnotStyleAlignment());
        style.setFormMultiLine(textField.isMultiline());
        style.setExternFontName(
            FontNames.resolve(textField.getPsName(), textField.getFontConfig()));
        builder.setAnnotStyle(style);
    }

    /**
     * Registers the list box default.
     */
    private static void applyListBoxStyle(CStyleManager.Builder builder,
        FormsListBoxAttr listBox) {
        CAnnotStyle style = new CAnnotStyle(CStyleType.FORM_LIST_BOX);
        style.setBorderColor(listBox.getBorderColor());
        style.setFillColor(listBox.getFillColor());
        style.setFontColor(listBox.getFontColor());
        style.setFontSize((int) listBox.getFontSize());
        style.setBorderWidth(listBox.getBorderWidth());
        style.setExternFontName(FontNames.resolve(listBox.getPsName(), listBox.getFontConfig()));
        builder.setAnnotStyle(style);
    }

    /**
     * Registers the combo box default.
     */
    private static void applyComboBoxStyle(CStyleManager.Builder builder,
        FormsComboBoxAttr comboBox) {
        CAnnotStyle style = new CAnnotStyle(CStyleType.FORM_COMBO_BOX);
        style.setBorderColor(comboBox.getBorderColor());
        style.setFillColor(comboBox.getFillColor());
        style.setFontColor(comboBox.getFontColor());
        style.setFontSize((int) comboBox.getFontSize());
        style.setBorderWidth(comboBox.getBorderWidth());
        style.setExternFontName(FontNames.resolve(comboBox.getPsName(), comboBox.getFontConfig()));
        builder.setAnnotStyle(style);
    }

    /**
     * Registers the push button default.
     */
    private static void applyPushButtonStyle(CStyleManager.Builder builder,
        FormsPushButtonAttr pushButton) {
        CAnnotStyle style = new CAnnotStyle(CStyleType.FORM_PUSH_BUTTON);
        style.setFontColor(pushButton.getFontColor());
        style.setFontSize((int) pushButton.getFontSize());
        style.setFillColor(pushButton.getFillColor());
        style.setBorderColor(pushButton.getBorderColor());
        style.setBorderWidth(pushButton.getBorderWidth());
        style.setFormDefaultValue(pushButton.getTitle());
        style.setExternFontName(
            FontNames.resolve(pushButton.getPsName(), pushButton.getFontConfig()));
        builder.setAnnotStyle(style);
    }

    /**
     * Registers the signature field default.
     */
    private static void applySignatureFieldsStyle(CStyleManager.Builder builder,
        FormsAttr signatureFields) {
        CAnnotStyle style = new CAnnotStyle(CStyleType.FORM_SIGNATURE_FIELDS);
        style.setFillColor(signatureFields.getFillColor());
        style.setBorderColor(signatureFields.getBorderColor());
        style.setBorderWidth(signatureFields.getBorderWidth());
        style.setSignFieldsBorderStyle(CPDFWidget.BorderStyle.BS_Solid);
        builder.setAnnotStyle(style);
    }
}
