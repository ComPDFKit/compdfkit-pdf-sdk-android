/**
 * Copyright © 2014-2026 PDF Technologies, Inc. All Rights Reserved.
 *
 * THIS SOURCE CODE AND ANY ACCOMPANYING DOCUMENTATION ARE PROTECTED BY INTERNATIONAL COPYRIGHT LAW
 * AND MAY NOT BE RESOLD OR REDISTRIBUTED. USAGE IS BOUND TO THE ComPDFKit LICENSE AGREEMENT.
 * UNAUTHORIZED REPRODUCTION OR DISTRIBUTION IS SUBJECT TO CIVIL AND CRIMINAL PENALTIES.
 * This notice may not be removed from this file.
 */
package com.compdfkit.samples.samples

import android.graphics.RectF
import com.compdfkit.core.annotation.form.CPDFSignatureWidget
import com.compdfkit.core.annotation.form.CPDFWidget
import com.compdfkit.core.document.CPDFDocument
import com.compdfkit.core.signature.CPDFExternalSignPrepareOptions
import com.compdfkit.core.signature.CPDFExternalSignRequest
import com.compdfkit.core.signature.CPDFExternalSignSession
import com.compdfkit.core.signature.CPDFExternalSigner
import com.compdfkit.core.signature.CPDFSignatureAlgorithmPolicy
import com.compdfkit.core.signature.CPDFSignatureValidationOptions
import com.compdfkit.core.signature.CPDFSignatureValidator
import com.compdfkit.core.signature.CPDFSignatureWorkflow
import com.compdfkit.core.signature.CPDFSignatureWorkflowOptions
import com.compdfkit.core.signature.CPDFSignatureWorkflowResult
import com.compdfkit.core.signature.CPDFValidationStatus
import com.compdfkit.samples.PDFSamples
import com.compdfkit.samples.R
import com.compdfkit.samples.util.FileUtils.getAssetsTempFile
import com.compdfkit.samples.util.OutputListener
import java.io.File
import java.io.FileInputStream
import java.security.KeyStore
import java.security.PrivateKey
import java.security.Signature
import kotlin.math.abs

/**
 * Signs a PDF with a key that the SDK never sees, as a remote signing service or HSM would.
 * The bundled Certificate.pfx stands in for that service. Three flows are shown:
 * one-step callback signing, two-step prepare/fill, and two-step signing into an existing field.
 */
class ExternalSignatureWorkflowTest : PDFSamples() {

    private lateinit var signingService: LocalSigningService

    init {
        setTitle(R.string.external_sign_workflow_test_title)
        setDescription(R.string.external_sign_workflow_test_desc)
    }

    override fun run(outputListener: OutputListener?) {
        super.run(outputListener)
        printHead()
        try {
            signingService = LocalSigningService.load(
                getAssetsTempFile(context(), "Certificate.pfx")
                    ?: throw IllegalStateException("Certificate.pfx is missing from assets"),
                CERTIFICATE_PASSWORD
            )
        } catch (e: Exception) {
            outputListener?.println("FAIL: cannot load the signing certificate: ${e.message}")
            printFooter()
            return
        }
        printDividingLine()
        //Samples 1: One-step signing; the SDK calls the external signer back
        signWithCallback()
        printDividingLine()
        //Samples 2: Two-step signing; prepare, sign the digest elsewhere, then fill
        signInTwoSteps()
        printDividingLine()
        //Samples 3: Two-step signing into a signature field that already exists
        signExistingField()
        printFooter()
    }

    /**
     * One-step signing with [CPDFExternalSigner]. The SDK asks the signer for a raw
     * signature and builds the detached PKCS#7 container itself.
     */
    private fun signWithCallback() {
        outputListener?.println("Samples 1: One-step external signing")
        val output = File(outputDir(), "ExternalSignature/ExternalSign_OneStep.pdf")
        output.parentFile?.mkdirs()
        val options = CPDFSignatureWorkflowOptions()
            .setFieldName("ExternalSignature")
            .setSignerInfo("I approve this document.", "Singapore", "xxxx@example.com")
            .setAlgorithmPolicy(
                CPDFSignatureAlgorithmPolicy()
                    .setDigestAlgorithm(CPDFSignatureAlgorithmPolicy.Digest.SHA256)
            )
            .setVerifyAfterSign(true)
        val result = CPDFSignatureWorkflow.signExternalDetachedPKCS7(
            getAssetsTempFile(context(), "CommonFivePage.pdf"), output.absolutePath,
            options, signingService
        )
        printWorkflowResult(result)
        if (result.isSuccess && verifySignedFile(output, "ExternalSignature")) {
            addFileList(output.absolutePath)
            outputListener?.println("Done. Results saved in ExternalSign_OneStep.pdf")
        }
    }

    /**
     * Two-step signing with prepare / fill. Phase 1 reserves the signature space and returns
     * the document digest. The metadata can be stored and handed to another process; phase 2
     * writes the signature back.
     */
    private fun signInTwoSteps() {
        outputListener?.println("Samples 2: Two-step signing (prepare / fill)")
        val dir = File(outputDir(), "ExternalSignature").apply { mkdirs() }
        val prepared = File(dir, "ExternalSign_Prepared.pdf")
        val output = File(dir, "ExternalSign_TwoStep.pdf")

        // Phase 1: prepare
        val prepareResult = CPDFSignatureWorkflow.prepareSignature(
            getAssetsTempFile(context(), "CommonFivePage.pdf"), prepared.absolutePath,
            CPDFSignatureWorkflowOptions().setFieldName("TwoStepSignature")
        )
        val preparedSignature = prepareResult.preparedSignature
        if (!prepareResult.isSuccess || preparedSignature == null) {
            outputListener?.println("FAIL: prepareSignature, error: ${prepareResult.firstErrorCode}")
            return
        }
        outputListener?.println(
            "Prepared field: ${preparedSignature.fieldName}, digest: ${preparedSignature.digestAlgorithm}" +
                    ", contents size: ${preparedSignature.contentsSize}"
        )

        // The metadata is plain text; store it until the signature comes back.
        val metadata = CPDFSignatureWorkflow.exportMetadata(preparedSignature)
        val restored = CPDFSignatureWorkflow.importMetadata(metadata)
        printResult(
            "Metadata export / import",
            restored != null && preparedSignature.fieldName == restored.fieldName
        )
        if (restored == null) {
            return
        }

        // Phase 2: the signing service signs the digest; the SDK wraps it into a container.
        try {
            val digest = toDigest(restored.digestAlgorithm)
            val signatureValue = signingService.signDigest(restored.documentDigest, digest)
            val container = CPDFSignatureWorkflow.buildDetachedPKCS7Container(
                signingService.getSignerCertificateDer(), signingService.getCertificateChainDer(),
                signatureValue, signingService.getAlgorithm(), digest
            )
            if (container.isEmpty()) {
                outputListener?.println("FAIL: buildDetachedPKCS7Container returned an empty container")
                return
            }
            val fillResult = CPDFSignatureWorkflow.fillSignature(
                output.absolutePath, restored, container, false, null
            )
            printWorkflowResult(fillResult)
            if (fillResult.isSuccess && verifySignedFile(output, "TwoStepSignature")) {
                addFileList(output.absolutePath)
                outputListener?.println("Done. Results saved in ExternalSign_TwoStep.pdf")
            }
        } catch (e: Exception) {
            outputListener?.println("FAIL: two-step signing: ${e.message}")
        }
    }

    /**
     * Two-step signing into an existing signature field. The field keeps its name, page and
     * rectangle. Phase 2 must supply a complete CMS container.
     */
    private fun signExistingField() {
        outputListener?.println("Samples 3: Sign an existing signature field")
        val dir = File(outputDir(), "ExternalSignature").apply { mkdirs() }
        val source = File(dir, "ExternalSign_EmptyField.pdf")
        val prepared = File(dir, "ExternalSign_EmptyField_Prepared.pdf")
        val output = File(dir, "ExternalSign_ExistingField.pdf")

        val fieldRect = createDocumentWithEmptyField(source)
        if (fieldRect == null) {
            outputListener?.println("FAIL: cannot create the document with an empty signature field")
            return
        }
        outputListener?.println("Created empty field $EXISTING_FIELD_NAME at ${fieldRect.toShortString()}")

        val prepareResult = CPDFExternalSignSession.prepare(
            source.absolutePath, prepared.absolutePath, null,
            CPDFExternalSignPrepareOptions().setExistingFieldName(EXISTING_FIELD_NAME)
        )
        if (!prepareResult.isSuccess) {
            outputListener?.println(
                "FAIL: prepare, error: ${prepareResult.errorCode} ${prepareResult.errorMessage}"
            )
            return
        }
        outputListener?.println(
            "Prepared field: ${prepareResult.fieldName}, digest: ${prepareResult.digestAlgorithm}"
        )

        // The session is plain text; it survives an app restart together with the prepared file.
        val sessionFile = File(dir, "ExternalSign_Session.txt")
        CPDFExternalSignSession.saveSession(sessionFile.absolutePath, prepareResult.session)
        val session = CPDFExternalSignSession.loadSession(sessionFile.absolutePath)
        printResult("Session save / load", prepareResult.session == session)

        try {
            val digest = toDigest(prepareResult.digestAlgorithm)
            val signatureValue = signingService.signDigest(prepareResult.hashToSign, digest)
            // Existing fields only accept a complete CMS container in phase 2.
            val container = CPDFSignatureWorkflow.buildDetachedPKCS7Container(
                signingService.getSignerCertificateDer(), signingService.getCertificateChainDer(),
                signatureValue, signingService.getAlgorithm(), digest
            )
            val fillResult = CPDFExternalSignSession.fillWithContainer(
                session, prepared.absolutePath, output.absolutePath, container
            )
            if (!fillResult.isSuccess) {
                outputListener?.println(
                    "FAIL: fillWithContainer, error: ${fillResult.errorCode} ${fillResult.errorMessage}"
                )
                return
            }
            val valid = verifySignedFile(output, EXISTING_FIELD_NAME)
            val sameField = verifyFieldUnchanged(output, fieldRect)
            if (valid && sameField) {
                addFileList(output.absolutePath)
                outputListener?.println("Done. Results saved in ExternalSign_ExistingField.pdf")
            }
        } catch (e: Exception) {
            outputListener?.println("FAIL: existing field signing: ${e.message}")
        }
    }

    private fun createDocumentWithEmptyField(file: File): RectF? {
        val document = CPDFDocument.createDocument(context())
        return try {
            val page = document.insertBlankPage(0, 595f, 842f)
            val widget = page.addFormWidget(CPDFWidget.WidgetType.Widget_SignatureFields)
            widget.fieldName = EXISTING_FIELD_NAME
            // PDF page coordinates: top is the larger y value.
            widget.rect = RectF(72f, 760f, 272f, 700f)
            widget.updateAp()
            val rect = widget.rect
            if (document.saveAs(file.absolutePath, false)) rect else null
        } catch (e: Exception) {
            null
        } finally {
            document.close()
        }
    }

    /** Reopens the file, checks there is one signature and that its integrity is valid. */
    private fun verifySignedFile(file: File, expectedFieldName: String): Boolean {
        // A local self-signed certificate is not trusted, so only integrity and coverage are checked.
        val result = CPDFSignatureValidator.validate(
            file.absolutePath,
            CPDFSignatureValidationOptions()
                .setCheckCertificateChain(false)
                .setCheckTimestamp(false)
                .setCheckRevocation(false)
        )
        if (result == null) {
            printResult("Reopen and validate", false)
            return false
        }
        val reports = result.reports
        val oneSignature = reports.size == 1
        printResult("Signature count = 1 (actual ${reports.size})", oneSignature)
        if (!oneSignature) {
            return false
        }
        val report = reports[0]
        val integrity = report.getItem("integrity.valid")
        val intact = integrity != null && integrity.status == CPDFValidationStatus.VALID
        outputListener?.println(
            "Field: ${report.fieldName}, subFilter: ${report.subFilter}" +
                    ", digest: ${report.digestAlgorithm}, overall: ${report.overallStatus}"
        )
        printResult("Signature integrity is valid", intact)
        val nameMatches = expectedFieldName == report.fieldName
        printResult("Signed field is $expectedFieldName", nameMatches)
        return intact && nameMatches
    }

    /** Checks the existing field kept its name and rectangle and is now signed. */
    private fun verifyFieldUnchanged(file: File, expectedRect: RectF): Boolean {
        val document = CPDFDocument(context())
        document.open(file.absolutePath)
        try {
            var widgetCount = 0
            var signed: CPDFSignatureWidget? = null
            for (annotation in document.pageAtIndex(0).annotations) {
                if (annotation is CPDFWidget) {
                    widgetCount++
                }
                if (annotation is CPDFSignatureWidget && EXISTING_FIELD_NAME == annotation.fieldName) {
                    signed = annotation
                }
            }
            printResult("Form field count unchanged (actual $widgetCount)", widgetCount == 1)
            if (signed == null) {
                printResult("Field $EXISTING_FIELD_NAME still exists", false)
                return false
            }
            val rect = signed.rect
            val sameRect = abs(rect.left - expectedRect.left) < 0.5f &&
                    abs(rect.top - expectedRect.top) < 0.5f &&
                    abs(rect.right - expectedRect.right) < 0.5f &&
                    abs(rect.bottom - expectedRect.bottom) < 0.5f
            printResult("Field rect unchanged ${rect.toShortString()}", sameRect)
            printResult("Field is signed", signed.isSigned)
            return widgetCount == 1 && sameRect && signed.isSigned
        } finally {
            document.close()
        }
    }

    private fun printWorkflowResult(result: CPDFSignatureWorkflowResult) {
        outputListener?.println("isSuccess: ${result.isSuccess}")
        outputListener?.println("subFilter: ${result.subFilter}")
        outputListener?.println("digestAlgorithm: ${result.digestAlgorithm}")
        // NOT_CHECKED when verify-after-sign is off. With full checks a self-signed
        // certificate is usually INDETERMINATE (untrusted) even though the signature is intact.
        outputListener?.println("postSignStatus: ${result.postSignStatus}")
        if (!result.isSuccess) {
            outputListener?.println("firstErrorCode: ${result.firstErrorCode}")
        }
    }

    private fun printResult(name: String, passed: Boolean) {
        outputListener?.println((if (passed) "PASS: " else "FAIL: ") + name)
    }

    /**
     * Stands in for a remote signing service: holds the private key and returns raw RSA
     * PKCS#1 v1.5 signatures. In production this would be an HTTP call or an HSM.
     */
    private class LocalSigningService private constructor(
        private val privateKey: PrivateKey,
        private val certificateDer: ByteArray
    ) : CPDFExternalSigner {

        override fun sign(request: CPDFExternalSignRequest): ByteArray {
            if (request.dataKind == CPDFExternalSignRequest.DataKind.SIGNED_ATTRIBUTES) {
                // DER signedAttrs: hash and sign in one step.
                val signature = Signature.getInstance(hashThenSignName(request.digestAlgorithm))
                signature.initSign(privateKey)
                signature.update(request.data)
                return signature.sign()
            }
            // DIGEST / RAW_BYTE_RANGE_DIGEST: the data is already a digest.
            return signDigest(request.data, request.digestAlgorithm)
        }

        /** RSASSA-PKCS1-v1_5 over a DigestInfo built from a precomputed digest. */
        fun signDigest(digest: ByteArray, algorithm: CPDFSignatureAlgorithmPolicy.Digest): ByteArray {
            val signature = Signature.getInstance("NONEwithRSA")
            signature.initSign(privateKey)
            signature.update(digestInfoPrefix(algorithm) + digest)
            return signature.sign()
        }

        override fun getAlgorithm(): CPDFExternalSigner.Algorithm =
            CPDFExternalSigner.Algorithm.RSA_PKCS1_V1_5

        override fun getSignerCertificateDer(): ByteArray = certificateDer.clone()

        // The sample certificate is self-signed, so there are no intermediates.
        override fun getCertificateChainDer(): Array<ByteArray> = emptyArray()

        companion object {
            private val SHA256_PREFIX = bytes(
                0x30, 0x31, 0x30, 0x0d, 0x06, 0x09, 0x60, 0x86, 0x48, 0x01,
                0x65, 0x03, 0x04, 0x02, 0x01, 0x05, 0x00, 0x04, 0x20
            )
            private val SHA384_PREFIX = bytes(
                0x30, 0x41, 0x30, 0x0d, 0x06, 0x09, 0x60, 0x86, 0x48, 0x01,
                0x65, 0x03, 0x04, 0x02, 0x02, 0x05, 0x00, 0x04, 0x30
            )
            private val SHA512_PREFIX = bytes(
                0x30, 0x51, 0x30, 0x0d, 0x06, 0x09, 0x60, 0x86, 0x48, 0x01,
                0x65, 0x03, 0x04, 0x02, 0x03, 0x05, 0x00, 0x04, 0x40
            )

            private fun bytes(vararg values: Int) = ByteArray(values.size) { values[it].toByte() }

            fun load(pkcs12Path: String, password: String): LocalSigningService {
                val keyStore = KeyStore.getInstance("PKCS12")
                FileInputStream(pkcs12Path).use { keyStore.load(it, password.toCharArray()) }
                for (alias in keyStore.aliases()) {
                    if (keyStore.isKeyEntry(alias)) {
                        val key = keyStore.getKey(alias, password.toCharArray()) as PrivateKey
                        return LocalSigningService(key, keyStore.getCertificate(alias).encoded)
                    }
                }
                throw IllegalStateException("No private key in the certificate file")
            }

            private fun hashThenSignName(digest: CPDFSignatureAlgorithmPolicy.Digest) = when (digest) {
                CPDFSignatureAlgorithmPolicy.Digest.SHA256 -> "SHA256withRSA"
                CPDFSignatureAlgorithmPolicy.Digest.SHA384 -> "SHA384withRSA"
                CPDFSignatureAlgorithmPolicy.Digest.SHA512 -> "SHA512withRSA"
                else -> throw IllegalArgumentException("Unsupported digest for an RSA key: $digest")
            }

            private fun digestInfoPrefix(digest: CPDFSignatureAlgorithmPolicy.Digest) = when (digest) {
                CPDFSignatureAlgorithmPolicy.Digest.SHA256 -> SHA256_PREFIX
                CPDFSignatureAlgorithmPolicy.Digest.SHA384 -> SHA384_PREFIX
                CPDFSignatureAlgorithmPolicy.Digest.SHA512 -> SHA512_PREFIX
                else -> throw IllegalArgumentException("Unsupported digest for an RSA key: $digest")
            }
        }
    }

    companion object {
        private const val CERTIFICATE_PASSWORD = "ComPDFKit"
        private const val EXISTING_FIELD_NAME = "Signature1"

        private fun toDigest(name: String?): CPDFSignatureAlgorithmPolicy.Digest {
            val normalized = name?.replace("-", "")?.uppercase() ?: ""
            return CPDFSignatureAlgorithmPolicy.Digest.values().firstOrNull { it.name == normalized }
                ?: CPDFSignatureAlgorithmPolicy.Digest.SHA256
        }
    }
}
