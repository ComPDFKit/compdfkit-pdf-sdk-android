/**
 * Copyright © 2014-2026 PDF Technologies, Inc. All Rights Reserved.
 * <p>
 * THIS SOURCE CODE AND ANY ACCOMPANYING DOCUMENTATION ARE PROTECTED BY INTERNATIONAL COPYRIGHT LAW
 * AND MAY NOT BE RESOLD OR REDISTRIBUTED. USAGE IS BOUND TO THE ComPDFKit LICENSE AGREEMENT.
 * UNAUTHORIZED REPRODUCTION OR DISTRIBUTION IS SUBJECT TO CIVIL AND CRIMINAL PENALTIES.
 * This notice may not be removed from this file.
 */

package com.compdfkit.samples.samples;

import android.graphics.Color;
import android.graphics.RectF;

import com.compdfkit.core.annotation.CPDFAnnotation;
import com.compdfkit.core.annotation.CPDFTextAlignment;
import com.compdfkit.core.annotation.form.CPDFFormFormat;
import com.compdfkit.core.annotation.form.CPDFFormValidationRange;
import com.compdfkit.core.annotation.form.CPDFPushbuttonWidget;
import com.compdfkit.core.annotation.form.CPDFQRCodeWidget;
import com.compdfkit.core.annotation.form.CPDFTextWidget;
import com.compdfkit.core.annotation.form.CPDFWidget;
import com.compdfkit.core.document.CPDFDocument;
import com.compdfkit.core.document.action.CPDFAction;
import com.compdfkit.core.document.action.CPDFHideAction;
import com.compdfkit.core.document.action.CPDFImportDataAction;
import com.compdfkit.core.document.action.CPDFUriAction;
import com.compdfkit.core.page.CPDFPage;
import com.compdfkit.samples.PDFSamples;
import com.compdfkit.samples.R;
import com.compdfkit.samples.util.OutputListener;

import java.io.File;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Shows the widget properties, format rules and trigger actions added in ComPDFKit 3.3.0.
 * Every value is written, saved, read back from the reopened file and printed as PASS / FAIL.
 */
public class FormFieldsAdvancedTest extends PDFSamples {

    // setNumberFormat(decimal, separator, negativeStyle, currency, prefix):
    // separator follows the Acrobat AFNumber_Format sepStyle values (0 through 4).
    private static final int SEPARATOR_COMMA_DOT = 0;   // 1,234.56
    private static final int SEPARATOR_DOT_COMMA = 2;   // 1.234,56
    // negativeStyle: 0 normal, 1 red text, 2 parentheses.
    private static final int NEGATIVE_RED = 1;
    private static final int NEGATIVE_PARENTHESES = 2;

    private static final String FIELD_USD = "Amount_USD";
    private static final String FIELD_EUR = "Amount_EUR";
    private static final String FIELD_CODE = "AccountCode";
    private static final String FIELD_DATE = "BirthDate";
    private static final String FIELD_QR = "QRCode1";
    private static final String FIELD_IMAGE = "Photo1";
    private static final String FIELD_HIDE_BUTTON = "HideButton";
    private static final String FIELD_IMPORT_BUTTON = "ImportButton";

    private static final String MAPPING_NAME = "amount_usd_export";
    private static final float[] FILL_CMYK = {0.1F, 0F, 0F, 0F};
    private static final float[] BORDER_CMYK = {1F, 0.5F, 0F, 0F};
    private static final float FILL_GRAY = 0.9F;
    private static final float BORDER_GRAY = 0.2F;
    private static final float[] DASH_PATTERN = {3F, 2F};
    private static final float RANGE_MIN = 0F;
    private static final float RANGE_MAX = 1000F;
    private static final int MAX_LENGTH = 8;
    private static final String DATE_FORMAT = "yyyy-mm-dd";
    private static final String QR_CONTENT = "https://www.compdf.com";
    private static final String HIDE_NEXT_URI = "https://www.compdf.com/guides/pdf-sdk/android/overview";
    private static final String IMPORT_DATA_FILE = "data.fdf";

    private int passCount;
    private int failCount;

    public FormFieldsAdvancedTest() {
        setTitle(R.string.form_fields_advanced_test_title);
        setDescription(R.string.form_fields_advanced_test_desc);
    }

    @Override
    protected void run(OutputListener outputListener) {
        super.run(outputListener);
        passCount = 0;
        failCount = 0;
        printHead();

        CPDFDocument document = CPDFDocument.createDocument(context);
        document.insertBlankPage(0, 595, 842);
        CPDFPage page = document.pageAtIndex(0);

        //---------------------------------
        // Samples 1 : Widget properties, number formats, validation range, date / QR code / image fields.
        createFormatFields(page);
        createSpecialFields(page);

        //---------------------------------
        // Samples 2 : Trigger actions and action chains.
        createActionButtons(page);

        File file = new File(outputDir(), "FormFieldsAdvanced/FormFieldsAdvanced.pdf");
        saveSamplePDF(document, file, true);
        outputListener.println("Saved: " + file.getName());

        //---------------------------------
        // Samples 3 : Reopen the file and read every value back.
        verifyFields(file);
        File removedFile = new File(outputDir(), "FormFieldsAdvanced/FormFieldsAdvanced_ActionRemoved.pdf");
        verifyActionsAndRemove(file, removedFile);
        verifyActionRemoved(removedFile);

        outputListener.println(String.format(Locale.US, "\nSummary: %d PASS, %d FAIL", passCount, failCount));
        printFooter();
    }

    private RectF toPageRect(CPDFPage page, float left, float top, float right, float bottom) {
        RectF pageSize = page.getSize();
        return page.convertRectToPage(false, pageSize.width(), pageSize.height(), new RectF(left, top, right, bottom));
    }

    private void createFormatFields(CPDFPage page) {
        outputListener.println("\n[Create] Text fields with number formats");
        // USD amount: CMYK colors, dashed border, right alignment, mapping name, tab order,
        // number format "$1,234.50" and validation range 0 to 1000.
        CPDFTextWidget usd = (CPDFTextWidget) page.addFormWidget(CPDFWidget.WidgetType.Widget_TextField);
        usd.setRect(toPageRect(page, 40F, 40F, 280F, 80F));
        usd.setFieldName(FIELD_USD);
        usd.setText("1234.5");
        usd.setFontSize(14);
        usd.setFontColor(Color.BLACK);
        usd.setMappingName(MAPPING_NAME);
        usd.setTextAlignment(CPDFTextAlignment.ALIGNMENT_RIGHT);
        usd.setFillCMYKColor(FILL_CMYK[0], FILL_CMYK[1], FILL_CMYK[2], FILL_CMYK[3]);
        usd.setBorderCMYKColor(BORDER_CMYK[0], BORDER_CMYK[1], BORDER_CMYK[2], BORDER_CMYK[3]);
        usd.setBorderWidth(1F);
        usd.setBorderStyles(CPDFWidget.BorderStyle.BS_Dashded);
        usd.setBorderDashPattern(DASH_PATTERN);
        usd.setNumberFormat(2, SEPARATOR_COMMA_DOT, NEGATIVE_PARENTHESES, "$", true);
        usd.setValidationRange(true, RANGE_MIN, true, RANGE_MAX);
        usd.updateAp();

        // EUR amount: DeviceGray colors and number format "1.234,50€".
        CPDFTextWidget eur = (CPDFTextWidget) page.addFormWidget(CPDFWidget.WidgetType.Widget_TextField);
        eur.setRect(toPageRect(page, 300F, 40F, 555F, 80F));
        eur.setFieldName(FIELD_EUR);
        eur.setText("1234.5");
        eur.setFontSize(14);
        eur.setFontColor(Color.BLACK);
        eur.setFillGrayColor(FILL_GRAY);
        eur.setBorderGrayColor(BORDER_GRAY);
        eur.setBorderWidth(1F);
        eur.setNumberFormat(2, SEPARATOR_DOT_COMMA, NEGATIVE_RED, "€", false);
        eur.updateAp();

        // Account code: maximum length and comb layout (comb needs a maximum length).
        CPDFTextWidget code = (CPDFTextWidget) page.addFormWidget(CPDFWidget.WidgetType.Widget_TextField);
        code.setRect(toPageRect(page, 40F, 100F, 280F, 140F));
        code.setFieldName(FIELD_CODE);
        code.setText("AB123456");
        code.setFontSize(14);
        code.setFontColor(Color.BLACK);
        code.setBorderColor(Color.BLACK);
        code.setBorderWidth(1F);
        code.setMaxLength(MAX_LENGTH);
        code.setComb(true);
        code.updateAp();

        // Tab order is one-based within the page: put the EUR field first and the USD field second.
        eur.setTabIndex(1);
        usd.setTabIndex(2);
    }

    private void createSpecialFields(CPDFPage page) {
        outputListener.println("[Create] Date, QR code and image fields");
        CPDFTextWidget date = page.addDateField(DATE_FORMAT);
        if (date != null) {
            date.setRect(toPageRect(page, 300F, 100F, 555F, 140F));
            date.setFieldName(FIELD_DATE);
            date.setFontSize(14);
            date.setBorderColor(Color.BLACK);
            date.setBorderWidth(1F);
            date.updateAp();
        } else {
            outputListener.println("addDateField returned null");
        }

        CPDFQRCodeWidget qrCode = page.addQRCodeWidget();
        if (qrCode != null) {
            qrCode.setRect(toPageRect(page, 40F, 160F, 200F, 320F));
            qrCode.setFieldName(FIELD_QR);
            qrCode.setContent(QR_CONTENT);
            qrCode.setErrorCorrectionLevel(CPDFQRCodeWidget.ErrorCorrectionLevel.M);
            qrCode.setQuietZoneModules(CPDFQRCodeWidget.DEFAULT_QUIET_ZONE_MODULES);
            // The QR appearance is generated from the content; updateAp fails without content.
            qrCode.updateAp();
        } else {
            outputListener.println("addQRCodeWidget returned null");
        }

        CPDFPushbuttonWidget image = page.addImageField();
        if (image != null) {
            image.setRect(toPageRect(page, 300F, 160F, 555F, 320F));
            image.setFieldName(FIELD_IMAGE);
            image.setBorderColor(Color.GRAY);
            image.setBorderWidth(1F);
            image.updateAp();
        } else {
            outputListener.println("addImageField returned null");
        }
    }

    private void createActionButtons(CPDFPage page) {
        outputListener.println("[Create] Buttons with trigger actions");
        CPDFPushbuttonWidget hideButton = (CPDFPushbuttonWidget) page.addFormWidget(CPDFWidget.WidgetType.Widget_PushButton);
        hideButton.setRect(toPageRect(page, 40F, 340F, 280F, 380F));
        hideButton.setFieldName(FIELD_HIDE_BUTTON);
        hideButton.setButtonTitle("Hide EUR field");
        hideButton.setFillColor(Color.LTGRAY);

        // Mouse up: hide the EUR field, then open a URI (an action chain via /Next).
        CPDFHideAction hideAction = new CPDFHideAction();
        hideAction.setHideFormFields(Collections.singletonList(FIELD_EUR), true);
        CPDFUriAction nextUri = new CPDFUriAction();
        nextUri.setUri(HIDE_NEXT_URI);
        hideAction.addNextAction(nextUri);
        hideButton.setAction(CPDFWidget.ActionTrigger.MOUSE_UP, hideAction);
        // setAction / addNextAction copy the actions into the document; release the local objects.
        nextUri.close();
        hideAction.close();
        hideButton.updateAp();

        CPDFPushbuttonWidget importButton = (CPDFPushbuttonWidget) page.addFormWidget(CPDFWidget.WidgetType.Widget_PushButton);
        importButton.setRect(toPageRect(page, 300F, 340F, 555F, 380F));
        importButton.setFieldName(FIELD_IMPORT_BUTTON);
        importButton.setButtonTitle("Import form data");
        importButton.setFillColor(Color.LTGRAY);
        CPDFImportDataAction importAction = new CPDFImportDataAction();
        importAction.setImportData(IMPORT_DATA_FILE);
        importButton.setAction(CPDFWidget.ActionTrigger.MOUSE_UP, importAction);
        importAction.close();
        importButton.updateAp();
    }

    private void verifyFields(File file) {
        outputListener.println("\n[Verify] Reopen and read widget properties");
        CPDFDocument document = new CPDFDocument(context);
        document.open(file.getAbsolutePath());
        CPDFPage page = document.pageAtIndex(0);

        CPDFWidget usd = findWidget(page, FIELD_USD);
        CPDFWidget eur = findWidget(page, FIELD_EUR);
        if (usd instanceof CPDFTextWidget) {
            check("USD mapping name", MAPPING_NAME, usd.getMappingName());
            check("USD text alignment", CPDFTextAlignment.ALIGNMENT_RIGHT, usd.getTextAlignment());
            checkColor("USD fill CMYK", FILL_CMYK, usd.getFillCMYKColor());
            checkColor("USD border CMYK", BORDER_CMYK, usd.getBorderCMYKColor());
            checkColor("USD dash pattern", DASH_PATTERN, usd.getBorderDashPattern());
            check("USD tab index", 2, usd.getTabIndex());
            CPDFFormFormat format = usd.getFormFormat();
            outputListener.println("USD format: " + format);
            if (format != null) {
                check("USD format type", CPDFFormFormat.FormatType.NUMBER, format.getFormatType());
                check("USD decimal", 2, format.getDecimal());
                check("USD separator", SEPARATOR_COMMA_DOT, format.getSeparatorStyle());
                check("USD negative style", NEGATIVE_PARENTHESES, format.getNegativeStyle());
                check("USD currency", "$", format.getCurrencySymbol());
                check("USD currency prefix", true, format.isSymbolPrefix());
            } else {
                fail("USD format", "null");
            }
            CPDFFormValidationRange range = usd.getValidationRange();
            outputListener.println("USD validation: " + range);
            if (range != null) {
                check("USD validation status", CPDFFormValidationRange.STATUS_RANGE, range.getStatus());
                checkFloat("USD validation min", RANGE_MIN, range.getMin());
                checkFloat("USD validation max", RANGE_MAX, range.getMax());
            } else {
                fail("USD validation", "null");
            }
        } else {
            fail(FIELD_USD, "not found");
        }

        if (eur instanceof CPDFTextWidget) {
            checkColor("EUR fill gray", new float[]{FILL_GRAY}, eur.getFillGrayColor());
            checkColor("EUR border gray", new float[]{BORDER_GRAY}, eur.getBorderGrayColor());
            check("EUR tab index", 1, eur.getTabIndex());
            CPDFFormFormat format = eur.getFormFormat();
            outputListener.println("EUR format: " + format);
            if (format != null) {
                check("EUR separator", SEPARATOR_DOT_COMMA, format.getSeparatorStyle());
                check("EUR negative style", NEGATIVE_RED, format.getNegativeStyle());
                check("EUR currency", "€", format.getCurrencySymbol());
                check("EUR currency prefix", false, format.isSymbolPrefix());
            } else {
                fail("EUR format", "null");
            }
        } else {
            fail(FIELD_EUR, "not found");
        }

        CPDFWidget code = findWidget(page, FIELD_CODE);
        if (code instanceof CPDFTextWidget) {
            check("Code max length", MAX_LENGTH, ((CPDFTextWidget) code).getMaxLength());
            check("Code comb", true, ((CPDFTextWidget) code).isComb());
        } else {
            fail(FIELD_CODE, "not found");
        }

        CPDFWidget date = findWidget(page, FIELD_DATE);
        if (date instanceof CPDFTextWidget) {
            check("Date format", DATE_FORMAT, ((CPDFTextWidget) date).getDateFormat());
        } else {
            fail(FIELD_DATE, "not found");
        }

        CPDFWidget qrCode = findWidget(page, FIELD_QR);
        if (qrCode instanceof CPDFQRCodeWidget) {
            CPDFQRCodeWidget qr = (CPDFQRCodeWidget) qrCode;
            check("QR content", QR_CONTENT, qr.getContent());
            check("QR error correction", CPDFQRCodeWidget.ErrorCorrectionLevel.M, qr.getErrorCorrectionLevel());
            check("QR quiet zone", CPDFQRCodeWidget.DEFAULT_QUIET_ZONE_MODULES, qr.getQuietZoneModules());
            outputListener.println("Scan the QR code in the output PDF; it should open " + QR_CONTENT);
        } else {
            fail(FIELD_QR, qrCode == null ? "not found" : "reopened as " + qrCode.getWidgetType());
        }

        CPDFWidget image = findWidget(page, FIELD_IMAGE);
        if (image != null) {
            check("Image field type", CPDFWidget.WidgetType.Widget_PushButton, image.getWidgetType());
        } else {
            fail(FIELD_IMAGE, "not found");
        }
        document.close();
    }

    private void verifyActionsAndRemove(File file, File removedFile) {
        outputListener.println("\n[Verify] Reopen and read trigger actions");
        CPDFDocument document = new CPDFDocument(context);
        document.open(file.getAbsolutePath());
        CPDFPage page = document.pageAtIndex(0);

        CPDFWidget hideButton = findWidget(page, FIELD_HIDE_BUTTON);
        if (hideButton != null) {
            CPDFAction action = hideButton.getAction(CPDFWidget.ActionTrigger.MOUSE_UP);
            if (action instanceof CPDFHideAction) {
                CPDFHideAction hide = (CPDFHideAction) action;
                check("Hide action type", CPDFAction.ActionType.PDFActionType_Hide, hide.getActionType());
                check("Hide fields", Collections.singletonList(FIELD_EUR), hide.getHideFields());
                check("Hide flag", true, hide.isHide());
                check("Hide next action count", 1, hide.getNextActionCount());
                CPDFAction next = hide.getNextAction(0);
                if (next instanceof CPDFUriAction) {
                    check("Next action URI", HIDE_NEXT_URI, ((CPDFUriAction) next).getUri());
                } else {
                    fail("Next action", next == null ? "null" : String.valueOf(next.getActionType()));
                }
                if (next != null) {
                    next.close();
                }
                outputListener.println("Known limitation: a Hide action only toggles the Hidden flag of the target fields; "
                        + "it does not run in Samples because nothing is tapped here.");
            } else {
                fail("Hide button MOUSE_UP action", action == null ? "null" : String.valueOf(action.getActionType()));
            }
            if (action != null) {
                action.close();
            }
            // Remove the action and save a second copy.
            check("removeAction(MOUSE_UP)", true, hideButton.removeAction(CPDFWidget.ActionTrigger.MOUSE_UP));
        } else {
            fail(FIELD_HIDE_BUTTON, "not found");
        }

        CPDFWidget importButton = findWidget(page, FIELD_IMPORT_BUTTON);
        if (importButton != null) {
            CPDFAction action = importButton.getAction(CPDFWidget.ActionTrigger.MOUSE_UP);
            if (action instanceof CPDFImportDataAction) {
                check("Import data file", IMPORT_DATA_FILE, ((CPDFImportDataAction) action).getFilePath());
            } else {
                fail("Import button MOUSE_UP action", action == null ? "null" : String.valueOf(action.getActionType()));
            }
            if (action != null) {
                action.close();
            }
        } else {
            fail(FIELD_IMPORT_BUTTON, "not found");
        }
        saveSamplePDF(document, removedFile, true);
    }

    private void verifyActionRemoved(File removedFile) {
        outputListener.println("\n[Verify] Reopen after removeAction");
        CPDFDocument document = new CPDFDocument(context);
        document.open(removedFile.getAbsolutePath());
        CPDFWidget hideButton = findWidget(document.pageAtIndex(0), FIELD_HIDE_BUTTON);
        if (hideButton != null) {
            CPDFAction action = hideButton.getAction(CPDFWidget.ActionTrigger.MOUSE_UP);
            check("Hide button action after removal", "null", action == null ? "null" : String.valueOf(action.getActionType()));
            if (action != null) {
                action.close();
            }
        } else {
            fail(FIELD_HIDE_BUTTON, "not found");
        }
        document.close();
    }

    private CPDFWidget findWidget(CPDFPage page, String fieldName) {
        List<CPDFAnnotation> annotations = page.getAnnotations();
        if (annotations == null) {
            return null;
        }
        for (CPDFAnnotation annotation : annotations) {
            if (annotation instanceof CPDFWidget && fieldName.equals(((CPDFWidget) annotation).getFieldName())) {
                return (CPDFWidget) annotation;
            }
        }
        return null;
    }

    private void check(String name, Object expected, Object actual) {
        boolean pass = expected == null ? actual == null : expected.equals(actual);
        print(name, String.valueOf(expected), String.valueOf(actual), pass);
    }

    private void checkFloat(String name, float expected, float actual) {
        print(name, String.valueOf(expected), String.valueOf(actual), Math.abs(expected - actual) < 0.01F);
    }

    private void checkColor(String name, float[] expected, float[] actual) {
        boolean pass = actual != null && actual.length == expected.length;
        if (pass) {
            for (int i = 0; i < expected.length; i++) {
                if (Math.abs(expected[i] - actual[i]) >= 0.01F) {
                    pass = false;
                    break;
                }
            }
        }
        print(name, Arrays.toString(expected), Arrays.toString(actual), pass);
    }

    private void fail(String name, String actual) {
        print(name, "present", actual, false);
    }

    private void print(String name, String expected, String actual, boolean pass) {
        if (pass) {
            passCount++;
        } else {
            failCount++;
        }
        outputListener.println(String.format(Locale.US, "%s: set %s / read %s %s", name, expected, actual, pass ? "PASS" : "FAIL"));
    }
}
