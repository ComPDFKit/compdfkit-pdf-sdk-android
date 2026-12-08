/**
 * Copyright © 2014-2026 PDF Technologies, Inc. All Rights Reserved.
 *
 *
 * THIS SOURCE CODE AND ANY ACCOMPANYING DOCUMENTATION ARE PROTECTED BY INTERNATIONAL COPYRIGHT LAW
 * AND MAY NOT BE RESOLD OR REDISTRIBUTED. USAGE IS BOUND TO THE ComPDFKit LICENSE AGREEMENT.
 * UNAUTHORIZED REPRODUCTION OR DISTRIBUTION IS SUBJECT TO CIVIL AND CRIMINAL PENALTIES.
 * This notice may not be removed from this file.
 */

package com.compdfkit.samples.samples

import android.graphics.Color
import android.graphics.RectF
import com.compdfkit.core.annotation.CPDFTextAlignment
import com.compdfkit.core.annotation.form.CPDFFormFormat
import com.compdfkit.core.annotation.form.CPDFFormValidationRange
import com.compdfkit.core.annotation.form.CPDFPushbuttonWidget
import com.compdfkit.core.annotation.form.CPDFQRCodeWidget
import com.compdfkit.core.annotation.form.CPDFTextWidget
import com.compdfkit.core.annotation.form.CPDFWidget
import com.compdfkit.core.annotation.form.CPDFWidget.ActionTrigger
import com.compdfkit.core.annotation.form.CPDFWidget.WidgetType
import com.compdfkit.core.document.CPDFDocument
import com.compdfkit.core.document.action.CPDFAction
import com.compdfkit.core.document.action.CPDFHideAction
import com.compdfkit.core.document.action.CPDFImportDataAction
import com.compdfkit.core.document.action.CPDFUriAction
import com.compdfkit.core.page.CPDFPage
import com.compdfkit.samples.PDFSamples
import com.compdfkit.samples.R
import com.compdfkit.samples.util.OutputListener
import java.io.File
import java.util.Locale
import kotlin.math.abs

/**
 * Shows the widget properties, format rules and trigger actions added in ComPDFKit 3.3.0.
 * Every value is written, saved, read back from the reopened file and printed as PASS / FAIL.
 */
class FormFieldsAdvancedTest : PDFSamples() {

    private var passCount = 0
    private var failCount = 0

    init {
        setTitle(R.string.form_fields_advanced_test_title)
        setDescription(R.string.form_fields_advanced_test_desc)
    }

    override fun run(outputListener: OutputListener?) {
        super.run(outputListener)
        passCount = 0
        failCount = 0
        printHead()

        val document = CPDFDocument.createDocument(context())
        document.insertBlankPage(0, 595F, 842F)
        val page = document.pageAtIndex(0)

        //---------------------------------
        // Samples 1 : Widget properties, number formats, validation range, date / QR code / image fields.
        createFormatFields(page)
        createSpecialFields(page)

        //---------------------------------
        // Samples 2 : Trigger actions and action chains.
        createActionButtons(page)

        val file = File(outputDir(), "FormFieldsAdvanced/FormFieldsAdvanced.pdf")
        saveSamplePDF(document, file, true)
        outputListener?.println("Saved: ${file.name}")

        //---------------------------------
        // Samples 3 : Reopen the file and read every value back.
        verifyFields(file)
        val removedFile = File(outputDir(), "FormFieldsAdvanced/FormFieldsAdvanced_ActionRemoved.pdf")
        verifyActionsAndRemove(file, removedFile)
        verifyActionRemoved(removedFile)

        outputListener?.println(String.format(Locale.US, "\nSummary: %d PASS, %d FAIL", passCount, failCount))
        printFooter()
    }

    private fun toPageRect(page: CPDFPage, left: Float, top: Float, right: Float, bottom: Float): RectF {
        val pageSize = page.size
        return page.convertRectToPage(false, pageSize.width(), pageSize.height(), RectF(left, top, right, bottom))
    }

    private fun createFormatFields(page: CPDFPage) {
        outputListener?.println("\n[Create] Text fields with number formats")
        // USD amount: CMYK colors, dashed border, right alignment, mapping name, tab order,
        // number format "$1,234.50" and validation range 0 to 1000.
        val usd = page.addFormWidget(WidgetType.Widget_TextField) as CPDFTextWidget
        usd.setRect(toPageRect(page, 40F, 40F, 280F, 80F))
        usd.setFieldName(FIELD_USD)
        usd.setText("1234.5")
        usd.setFontSize(14F)
        usd.setFontColor(Color.BLACK)
        usd.setMappingName(MAPPING_NAME)
        usd.setTextAlignment(CPDFTextAlignment.ALIGNMENT_RIGHT)
        usd.setFillCMYKColor(FILL_CMYK[0], FILL_CMYK[1], FILL_CMYK[2], FILL_CMYK[3])
        usd.setBorderCMYKColor(BORDER_CMYK[0], BORDER_CMYK[1], BORDER_CMYK[2], BORDER_CMYK[3])
        usd.setBorderWidth(1F)
        usd.setBorderStyles(CPDFWidget.BorderStyle.BS_Dashded)
        usd.setBorderDashPattern(DASH_PATTERN)
        usd.setNumberFormat(2, SEPARATOR_COMMA_DOT, NEGATIVE_PARENTHESES, "$", true)
        usd.setValidationRange(true, RANGE_MIN, true, RANGE_MAX)
        usd.updateAp()

        // EUR amount: DeviceGray colors and number format "1.234,50€".
        val eur = page.addFormWidget(WidgetType.Widget_TextField) as CPDFTextWidget
        eur.setRect(toPageRect(page, 300F, 40F, 555F, 80F))
        eur.setFieldName(FIELD_EUR)
        eur.setText("1234.5")
        eur.setFontSize(14F)
        eur.setFontColor(Color.BLACK)
        eur.setFillGrayColor(FILL_GRAY)
        eur.setBorderGrayColor(BORDER_GRAY)
        eur.setBorderWidth(1F)
        eur.setNumberFormat(2, SEPARATOR_DOT_COMMA, NEGATIVE_RED, EURO, false)
        eur.updateAp()

        // Account code: maximum length and comb layout (comb needs a maximum length).
        val code = page.addFormWidget(WidgetType.Widget_TextField) as CPDFTextWidget
        code.setRect(toPageRect(page, 40F, 100F, 280F, 140F))
        code.setFieldName(FIELD_CODE)
        code.setText("AB123456")
        code.setFontSize(14F)
        code.setFontColor(Color.BLACK)
        code.setBorderColor(Color.BLACK)
        code.setBorderWidth(1F)
        code.setMaxLength(MAX_LENGTH)
        code.setComb(true)
        code.updateAp()

        // Tab order is one-based within the page: put the EUR field first and the USD field second.
        eur.setTabIndex(1)
        usd.setTabIndex(2)
    }

    private fun createSpecialFields(page: CPDFPage) {
        outputListener?.println("[Create] Date, QR code and image fields")
        val date = page.addDateField(DATE_FORMAT)
        if (date != null) {
            date.setRect(toPageRect(page, 300F, 100F, 555F, 140F))
            date.setFieldName(FIELD_DATE)
            date.setFontSize(14F)
            date.setBorderColor(Color.BLACK)
            date.setBorderWidth(1F)
            date.updateAp()
        } else {
            outputListener?.println("addDateField returned null")
        }

        val qrCode = page.addQRCodeWidget()
        if (qrCode != null) {
            qrCode.setRect(toPageRect(page, 40F, 160F, 200F, 320F))
            qrCode.setFieldName(FIELD_QR)
            qrCode.setContent(QR_CONTENT)
            qrCode.setErrorCorrectionLevel(CPDFQRCodeWidget.ErrorCorrectionLevel.M)
            qrCode.setQuietZoneModules(CPDFQRCodeWidget.DEFAULT_QUIET_ZONE_MODULES)
            // The QR appearance is generated from the content; updateAp fails without content.
            qrCode.updateAp()
        } else {
            outputListener?.println("addQRCodeWidget returned null")
        }

        val image = page.addImageField()
        if (image != null) {
            image.setRect(toPageRect(page, 300F, 160F, 555F, 320F))
            image.setFieldName(FIELD_IMAGE)
            image.setBorderColor(Color.GRAY)
            image.setBorderWidth(1F)
            image.updateAp()
        } else {
            outputListener?.println("addImageField returned null")
        }
    }

    private fun createActionButtons(page: CPDFPage) {
        outputListener?.println("[Create] Buttons with trigger actions")
        val hideButton = page.addFormWidget(WidgetType.Widget_PushButton) as CPDFPushbuttonWidget
        hideButton.setRect(toPageRect(page, 40F, 340F, 280F, 380F))
        hideButton.setFieldName(FIELD_HIDE_BUTTON)
        hideButton.setButtonTitle("Hide EUR field")
        hideButton.setFillColor(Color.LTGRAY)

        // Mouse up: hide the EUR field, then open a URI (an action chain via /Next).
        val hideAction = CPDFHideAction()
        hideAction.setHideFormFields(listOf(FIELD_EUR), true)
        val nextUri = CPDFUriAction()
        nextUri.setUri(HIDE_NEXT_URI)
        hideAction.addNextAction(nextUri)
        hideButton.setAction(ActionTrigger.MOUSE_UP, hideAction)
        // setAction / addNextAction copy the actions into the document; release the local objects.
        nextUri.close()
        hideAction.close()
        hideButton.updateAp()

        val importButton = page.addFormWidget(WidgetType.Widget_PushButton) as CPDFPushbuttonWidget
        importButton.setRect(toPageRect(page, 300F, 340F, 555F, 380F))
        importButton.setFieldName(FIELD_IMPORT_BUTTON)
        importButton.setButtonTitle("Import form data")
        importButton.setFillColor(Color.LTGRAY)
        val importAction = CPDFImportDataAction()
        importAction.setImportData(IMPORT_DATA_FILE)
        importButton.setAction(ActionTrigger.MOUSE_UP, importAction)
        importAction.close()
        importButton.updateAp()
    }

    private fun verifyFields(file: File) {
        outputListener?.println("\n[Verify] Reopen and read widget properties")
        val document = CPDFDocument(context())
        document.open(file.absolutePath)
        val page = document.pageAtIndex(0)

        val usd = findWidget(page, FIELD_USD)
        if (usd is CPDFTextWidget) {
            check("USD mapping name", MAPPING_NAME, usd.mappingName)
            check("USD text alignment", CPDFTextAlignment.ALIGNMENT_RIGHT, usd.textAlignment)
            checkColor("USD fill CMYK", FILL_CMYK, usd.fillCMYKColor)
            checkColor("USD border CMYK", BORDER_CMYK, usd.borderCMYKColor)
            checkColor("USD dash pattern", DASH_PATTERN, usd.borderDashPattern)
            check("USD tab index", 2, usd.tabIndex)
            val format = usd.formFormat
            outputListener?.println("USD format: $format")
            if (format != null) {
                check("USD format type", CPDFFormFormat.FormatType.NUMBER, format.formatType)
                check("USD decimal", 2, format.decimal)
                check("USD separator", SEPARATOR_COMMA_DOT, format.separatorStyle)
                check("USD negative style", NEGATIVE_PARENTHESES, format.negativeStyle)
                check("USD currency", "$", format.currencySymbol)
                check("USD currency prefix", true, format.isSymbolPrefix)
            } else {
                fail("USD format", "null")
            }
            val range = usd.validationRange
            outputListener?.println("USD validation: $range")
            if (range != null) {
                check("USD validation status", CPDFFormValidationRange.STATUS_RANGE, range.status)
                checkFloat("USD validation min", RANGE_MIN, range.min)
                checkFloat("USD validation max", RANGE_MAX, range.max)
            } else {
                fail("USD validation", "null")
            }
        } else {
            fail(FIELD_USD, "not found")
        }

        val eur = findWidget(page, FIELD_EUR)
        if (eur is CPDFTextWidget) {
            checkColor("EUR fill gray", floatArrayOf(FILL_GRAY), eur.fillGrayColor)
            checkColor("EUR border gray", floatArrayOf(BORDER_GRAY), eur.borderGrayColor)
            check("EUR tab index", 1, eur.tabIndex)
            val format = eur.formFormat
            outputListener?.println("EUR format: $format")
            if (format != null) {
                check("EUR separator", SEPARATOR_DOT_COMMA, format.separatorStyle)
                check("EUR negative style", NEGATIVE_RED, format.negativeStyle)
                check("EUR currency", EURO, format.currencySymbol)
                check("EUR currency prefix", false, format.isSymbolPrefix)
            } else {
                fail("EUR format", "null")
            }
        } else {
            fail(FIELD_EUR, "not found")
        }

        val code = findWidget(page, FIELD_CODE)
        if (code is CPDFTextWidget) {
            check("Code max length", MAX_LENGTH, code.maxLength)
            check("Code comb", true, code.isComb)
        } else {
            fail(FIELD_CODE, "not found")
        }

        val date = findWidget(page, FIELD_DATE)
        if (date is CPDFTextWidget) {
            check("Date format", DATE_FORMAT, date.dateFormat)
        } else {
            fail(FIELD_DATE, "not found")
        }

        val qrCode = findWidget(page, FIELD_QR)
        if (qrCode is CPDFQRCodeWidget) {
            check("QR content", QR_CONTENT, qrCode.content)
            check("QR error correction", CPDFQRCodeWidget.ErrorCorrectionLevel.M, qrCode.errorCorrectionLevel)
            check("QR quiet zone", CPDFQRCodeWidget.DEFAULT_QUIET_ZONE_MODULES, qrCode.quietZoneModules)
            outputListener?.println("Scan the QR code in the output PDF; it should open $QR_CONTENT")
        } else {
            fail(FIELD_QR, if (qrCode == null) "not found" else "reopened as ${qrCode.widgetType}")
        }

        val image = findWidget(page, FIELD_IMAGE)
        if (image != null) {
            check("Image field type", WidgetType.Widget_PushButton, image.widgetType)
        } else {
            fail(FIELD_IMAGE, "not found")
        }
        document.close()
    }

    private fun verifyActionsAndRemove(file: File, removedFile: File) {
        outputListener?.println("\n[Verify] Reopen and read trigger actions")
        val document = CPDFDocument(context())
        document.open(file.absolutePath)
        val page = document.pageAtIndex(0)

        val hideButton = findWidget(page, FIELD_HIDE_BUTTON)
        if (hideButton != null) {
            val action = hideButton.getAction(ActionTrigger.MOUSE_UP)
            if (action is CPDFHideAction) {
                check("Hide action type", CPDFAction.ActionType.PDFActionType_Hide, action.actionType)
                check("Hide fields", listOf(FIELD_EUR), action.hideFields)
                check("Hide flag", true, action.isHide)
                check("Hide next action count", 1, action.nextActionCount)
                val next = action.getNextAction(0)
                if (next is CPDFUriAction) {
                    check("Next action URI", HIDE_NEXT_URI, next.uri)
                } else {
                    fail("Next action", next?.actionType?.toString() ?: "null")
                }
                next?.close()
                outputListener?.println(
                    "Known limitation: a Hide action only toggles the Hidden flag of the target fields; " +
                            "it does not run in Samples because nothing is tapped here."
                )
            } else {
                fail("Hide button MOUSE_UP action", action?.actionType?.toString() ?: "null")
            }
            action?.close()
            // Remove the action and save a second copy.
            check("removeAction(MOUSE_UP)", true, hideButton.removeAction(ActionTrigger.MOUSE_UP))
        } else {
            fail(FIELD_HIDE_BUTTON, "not found")
        }

        val importButton = findWidget(page, FIELD_IMPORT_BUTTON)
        if (importButton != null) {
            val action = importButton.getAction(ActionTrigger.MOUSE_UP)
            if (action is CPDFImportDataAction) {
                check("Import data file", IMPORT_DATA_FILE, action.filePath)
            } else {
                fail("Import button MOUSE_UP action", action?.actionType?.toString() ?: "null")
            }
            action?.close()
        } else {
            fail(FIELD_IMPORT_BUTTON, "not found")
        }
        saveSamplePDF(document, removedFile, true)
    }

    private fun verifyActionRemoved(removedFile: File) {
        outputListener?.println("\n[Verify] Reopen after removeAction")
        val document = CPDFDocument(context())
        document.open(removedFile.absolutePath)
        val hideButton = findWidget(document.pageAtIndex(0), FIELD_HIDE_BUTTON)
        if (hideButton != null) {
            val action = hideButton.getAction(ActionTrigger.MOUSE_UP)
            check("Hide button action after removal", "null", action?.actionType?.toString() ?: "null")
            action?.close()
        } else {
            fail(FIELD_HIDE_BUTTON, "not found")
        }
        document.close()
    }

    private fun findWidget(page: CPDFPage, fieldName: String): CPDFWidget? {
        return page.annotations?.firstOrNull { it is CPDFWidget && fieldName == it.fieldName } as CPDFWidget?
    }

    private fun check(name: String, expected: Any?, actual: Any?) {
        print(name, expected.toString(), actual.toString(), expected == actual)
    }

    private fun checkFloat(name: String, expected: Float, actual: Float) {
        print(name, expected.toString(), actual.toString(), abs(expected - actual) < 0.01F)
    }

    private fun checkColor(name: String, expected: FloatArray, actual: FloatArray?) {
        val pass = actual != null && actual.size == expected.size &&
                expected.indices.all { abs(expected[it] - actual[it]) < 0.01F }
        print(name, expected.contentToString(), actual?.contentToString() ?: "null", pass)
    }

    private fun fail(name: String, actual: String) {
        print(name, "present", actual, false)
    }

    private fun print(name: String, expected: String, actual: String, pass: Boolean) {
        if (pass) passCount++ else failCount++
        outputListener?.println(
            String.format(Locale.US, "%s: set %s / read %s %s", name, expected, actual, if (pass) "PASS" else "FAIL")
        )
    }

    companion object {
        // setNumberFormat(decimal, separator, negativeStyle, currency, prefix):
        // separator follows the Acrobat AFNumber_Format sepStyle values (0 through 4).
        private const val SEPARATOR_COMMA_DOT = 0   // 1,234.56
        private const val SEPARATOR_DOT_COMMA = 2   // 1.234,56
        // negativeStyle: 0 normal, 1 red text, 2 parentheses.
        private const val NEGATIVE_RED = 1
        private const val NEGATIVE_PARENTHESES = 2

        private const val FIELD_USD = "Amount_USD"
        private const val FIELD_EUR = "Amount_EUR"
        private const val FIELD_CODE = "AccountCode"
        private const val FIELD_DATE = "BirthDate"
        private const val FIELD_QR = "QRCode1"
        private const val FIELD_IMAGE = "Photo1"
        private const val FIELD_HIDE_BUTTON = "HideButton"
        private const val FIELD_IMPORT_BUTTON = "ImportButton"

        private const val MAPPING_NAME = "amount_usd_export"
        private val FILL_CMYK = floatArrayOf(0.1F, 0F, 0F, 0F)
        private val BORDER_CMYK = floatArrayOf(1F, 0.5F, 0F, 0F)
        private const val FILL_GRAY = 0.9F
        private const val BORDER_GRAY = 0.2F
        private val DASH_PATTERN = floatArrayOf(3F, 2F)
        private const val RANGE_MIN = 0F
        private const val RANGE_MAX = 1000F
        private const val MAX_LENGTH = 8
        private const val EURO = "€"
        private const val DATE_FORMAT = "yyyy-mm-dd"
        private const val QR_CONTENT = "https://www.compdf.com"
        private const val HIDE_NEXT_URI = "https://www.compdf.com/guides/pdf-sdk/android/overview"
        private const val IMPORT_DATA_FILE = "data.fdf"
    }
}
