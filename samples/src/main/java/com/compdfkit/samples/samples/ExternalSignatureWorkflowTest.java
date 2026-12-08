/**
 * Copyright © 2014-2026 PDF Technologies, Inc. All Rights Reserved.
 * <p>
 * THIS SOURCE CODE AND ANY ACCOMPANYING DOCUMENTATION ARE PROTECTED BY INTERNATIONAL COPYRIGHT LAW
 * AND MAY NOT BE RESOLD OR REDISTRIBUTED. USAGE IS BOUND TO THE ComPDFKit LICENSE AGREEMENT.
 * UNAUTHORIZED REPRODUCTION OR DISTRIBUTION IS SUBJECT TO CIVIL AND CRIMINAL PENALTIES.
 * This notice may not be removed from this file.
 */

package com.compdfkit.samples.samples;

import android.graphics.RectF;

import com.compdfkit.core.annotation.CPDFAnnotation;
import com.compdfkit.core.annotation.form.CPDFSignatureWidget;
import com.compdfkit.core.annotation.form.CPDFWidget;
import com.compdfkit.core.document.CPDFDocument;
import com.compdfkit.core.page.CPDFPage;
import com.compdfkit.core.signature.CPDFExternalSignFillResult;
import com.compdfkit.core.signature.CPDFExternalSignPrepareOptions;
import com.compdfkit.core.signature.CPDFExternalSignPrepareResult;
import com.compdfkit.core.signature.CPDFExternalSignRequest;
import com.compdfkit.core.signature.CPDFExternalSignSession;
import com.compdfkit.core.signature.CPDFExternalSigner;
import com.compdfkit.core.signature.CPDFPreparedSignature;
import com.compdfkit.core.signature.CPDFSignatureAlgorithmPolicy;
import com.compdfkit.core.signature.CPDFSignatureValidationOptions;
import com.compdfkit.core.signature.CPDFSignatureValidationReport;
import com.compdfkit.core.signature.CPDFSignatureValidationResult;
import com.compdfkit.core.signature.CPDFSignatureValidator;
import com.compdfkit.core.signature.CPDFSignatureWorkflow;
import com.compdfkit.core.signature.CPDFSignatureWorkflowOptions;
import com.compdfkit.core.signature.CPDFSignatureWorkflowResult;
import com.compdfkit.core.signature.CPDFValidationReportItem;
import com.compdfkit.core.signature.CPDFValidationStatus;
import com.compdfkit.samples.PDFSamples;
import com.compdfkit.samples.R;
import com.compdfkit.samples.util.FileUtils;
import com.compdfkit.samples.util.OutputListener;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.security.KeyStore;
import java.security.PrivateKey;
import java.security.Signature;
import java.security.cert.Certificate;
import java.util.Enumeration;
import java.util.List;

/**
 * Signs a PDF with a key that the SDK never sees, as a remote signing service or HSM would.
 * The bundled Certificate.pfx stands in for that service. Three flows are shown:
 * one-step callback signing, two-step prepare/fill, and two-step signing into an existing field.
 */
public class ExternalSignatureWorkflowTest extends PDFSamples {

    private static final String CERTIFICATE_PASSWORD = "ComPDFKit";
    private static final String EXISTING_FIELD_NAME = "Signature1";

    private LocalSigningService signingService;

    public ExternalSignatureWorkflowTest() {
        setTitle(R.string.external_sign_workflow_test_title);
        setDescription(R.string.external_sign_workflow_test_desc);
    }

    @Override
    protected void run(OutputListener outputListener) {
        super.run(outputListener);
        printHead();
        try {
            signingService = LocalSigningService.load(
                    FileUtils.getAssetsTempFile(context, "Certificate.pfx"), CERTIFICATE_PASSWORD);
        } catch (Exception e) {
            outputListener.println("FAIL: cannot load the signing certificate: " + e.getMessage());
            printFooter();
            return;
        }
        printDividingLine();
        //Samples 1: One-step signing; the SDK calls the external signer back
        signWithCallback();
        printDividingLine();
        //Samples 2: Two-step signing; prepare, sign the digest elsewhere, then fill
        signInTwoSteps();
        printDividingLine();
        //Samples 3: Two-step signing into a signature field that already exists
        signExistingField();
        printFooter();
    }

    /**
     * <b>One-step signing with {@link CPDFExternalSigner}</b><br>
     * The SDK asks the signer for a raw signature and builds the detached PKCS#7 container itself.
     */
    private void signWithCallback() {
        outputListener.println("Samples 1: One-step external signing");
        File output = new File(outputDir(), "ExternalSignature/ExternalSign_OneStep.pdf");
        output.getParentFile().mkdirs();
        CPDFSignatureWorkflowOptions options = new CPDFSignatureWorkflowOptions()
                .setFieldName("ExternalSignature")
                .setSignerInfo("I approve this document.", "Singapore", "xxxx@example.com")
                .setAlgorithmPolicy(new CPDFSignatureAlgorithmPolicy()
                        .setDigestAlgorithm(CPDFSignatureAlgorithmPolicy.Digest.SHA256))
                .setVerifyAfterSign(true);
        CPDFSignatureWorkflowResult result = CPDFSignatureWorkflow.signExternalDetachedPKCS7(
                FileUtils.getAssetsTempFile(context, "CommonFivePage.pdf"), output.getAbsolutePath(),
                options, signingService);
        printWorkflowResult(result);
        if (result.isSuccess() && verifySignedFile(output, "ExternalSignature")) {
            addFileList(output.getAbsolutePath());
            outputListener.println("Done. Results saved in ExternalSign_OneStep.pdf");
        }
    }

    /**
     * <b>Two-step signing with prepare / fill</b><br>
     * Phase 1 reserves the signature space and returns the document digest. The metadata can be
     * stored and handed to another process; phase 2 writes the signature back.
     */
    private void signInTwoSteps() {
        outputListener.println("Samples 2: Two-step signing (prepare / fill)");
        File dir = new File(outputDir(), "ExternalSignature");
        dir.mkdirs();
        File prepared = new File(dir, "ExternalSign_Prepared.pdf");
        File output = new File(dir, "ExternalSign_TwoStep.pdf");

        // Phase 1: prepare
        CPDFSignatureWorkflowResult prepareResult = CPDFSignatureWorkflow.prepareSignature(
                FileUtils.getAssetsTempFile(context, "CommonFivePage.pdf"), prepared.getAbsolutePath(),
                new CPDFSignatureWorkflowOptions().setFieldName("TwoStepSignature"));
        CPDFPreparedSignature preparedSignature = prepareResult.getPreparedSignature();
        if (!prepareResult.isSuccess() || preparedSignature == null) {
            outputListener.println("FAIL: prepareSignature, error: " + prepareResult.getFirstErrorCode());
            return;
        }
        outputListener.println("Prepared field: " + preparedSignature.getFieldName()
                + ", digest: " + preparedSignature.getDigestAlgorithm()
                + ", contents size: " + preparedSignature.getContentsSize());

        // The metadata is plain text; store it until the signature comes back.
        String metadata = CPDFSignatureWorkflow.exportMetadata(preparedSignature);
        CPDFPreparedSignature restored = CPDFSignatureWorkflow.importMetadata(metadata);
        printResult("Metadata export / import", restored != null
                && preparedSignature.getFieldName().equals(restored.getFieldName()));
        if (restored == null) {
            return;
        }

        // Phase 2: the signing service signs the digest; the SDK wraps it into a container.
        try {
            CPDFSignatureAlgorithmPolicy.Digest digest = toDigest(restored.getDigestAlgorithm());
            byte[] signatureValue = signingService.signDigest(restored.getDocumentDigest(), digest);
            byte[] container = CPDFSignatureWorkflow.buildDetachedPKCS7Container(
                    signingService.getSignerCertificateDer(), signingService.getCertificateChainDer(),
                    signatureValue, signingService.getAlgorithm(), digest);
            if (container.length == 0) {
                outputListener.println("FAIL: buildDetachedPKCS7Container returned an empty container");
                return;
            }
            CPDFSignatureWorkflowResult fillResult = CPDFSignatureWorkflow.fillSignature(
                    output.getAbsolutePath(), restored, container, false, null);
            printWorkflowResult(fillResult);
            if (fillResult.isSuccess() && verifySignedFile(output, "TwoStepSignature")) {
                addFileList(output.getAbsolutePath());
                outputListener.println("Done. Results saved in ExternalSign_TwoStep.pdf");
            }
        } catch (Exception e) {
            outputListener.println("FAIL: two-step signing: " + e.getMessage());
        }
    }

    /**
     * <b>Two-step signing into an existing signature field</b><br>
     * The field keeps its name, page and rectangle. Phase 2 must supply a complete CMS container.
     */
    private void signExistingField() {
        outputListener.println("Samples 3: Sign an existing signature field");
        File dir = new File(outputDir(), "ExternalSignature");
        dir.mkdirs();
        File source = new File(dir, "ExternalSign_EmptyField.pdf");
        File prepared = new File(dir, "ExternalSign_EmptyField_Prepared.pdf");
        File output = new File(dir, "ExternalSign_ExistingField.pdf");

        RectF fieldRect = createDocumentWithEmptyField(source);
        if (fieldRect == null) {
            outputListener.println("FAIL: cannot create the document with an empty signature field");
            return;
        }
        outputListener.println("Created empty field " + EXISTING_FIELD_NAME + " at " + fieldRect.toShortString());

        CPDFExternalSignPrepareResult prepareResult = CPDFExternalSignSession.prepare(
                source.getAbsolutePath(), prepared.getAbsolutePath(), null,
                new CPDFExternalSignPrepareOptions().setExistingFieldName(EXISTING_FIELD_NAME));
        if (!prepareResult.isSuccess()) {
            outputListener.println("FAIL: prepare, error: " + prepareResult.getErrorCode()
                    + " " + prepareResult.getErrorMessage());
            return;
        }
        outputListener.println("Prepared field: " + prepareResult.getFieldName()
                + ", digest: " + prepareResult.getDigestAlgorithm());

        // The session is plain text; it survives an app restart together with the prepared file.
        File sessionFile = new File(dir, "ExternalSign_Session.txt");
        CPDFExternalSignSession.saveSession(sessionFile.getAbsolutePath(), prepareResult.getSession());
        String session = CPDFExternalSignSession.loadSession(sessionFile.getAbsolutePath());
        printResult("Session save / load", prepareResult.getSession().equals(session));

        try {
            CPDFSignatureAlgorithmPolicy.Digest digest = toDigest(prepareResult.getDigestAlgorithm());
            byte[] signatureValue = signingService.signDigest(prepareResult.getHashToSign(), digest);
            // Existing fields only accept a complete CMS container in phase 2.
            byte[] container = CPDFSignatureWorkflow.buildDetachedPKCS7Container(
                    signingService.getSignerCertificateDer(), signingService.getCertificateChainDer(),
                    signatureValue, signingService.getAlgorithm(), digest);
            CPDFExternalSignFillResult fillResult = CPDFExternalSignSession.fillWithContainer(
                    session, prepared.getAbsolutePath(), output.getAbsolutePath(), container);
            if (!fillResult.isSuccess()) {
                outputListener.println("FAIL: fillWithContainer, error: " + fillResult.getErrorCode()
                        + " " + fillResult.getErrorMessage());
                return;
            }
            boolean valid = verifySignedFile(output, EXISTING_FIELD_NAME);
            boolean sameField = verifyFieldUnchanged(output, fieldRect);
            if (valid && sameField) {
                addFileList(output.getAbsolutePath());
                outputListener.println("Done. Results saved in ExternalSign_ExistingField.pdf");
            }
        } catch (Exception e) {
            outputListener.println("FAIL: existing field signing: " + e.getMessage());
        }
    }

    private RectF createDocumentWithEmptyField(File file) {
        CPDFDocument document = CPDFDocument.createDocument(context);
        try {
            CPDFPage page = document.insertBlankPage(0, 595, 842);
            CPDFWidget widget = page.addFormWidget(CPDFWidget.WidgetType.Widget_SignatureFields);
            widget.setFieldName(EXISTING_FIELD_NAME);
            // PDF page coordinates: top is the larger y value.
            widget.setRect(new RectF(72, 760, 272, 700));
            widget.updateAp();
            RectF rect = widget.getRect();
            return document.saveAs(file.getAbsolutePath(), false) ? rect : null;
        } catch (Exception e) {
            return null;
        } finally {
            document.close();
        }
    }

    /** Reopens the file, checks there is one signature and that its integrity is valid. */
    private boolean verifySignedFile(File file, String expectedFieldName) {
        // A local self-signed certificate is not trusted, so only integrity and coverage are checked.
        CPDFSignatureValidationResult result = CPDFSignatureValidator.validate(file.getAbsolutePath(),
                new CPDFSignatureValidationOptions()
                        .setCheckCertificateChain(false)
                        .setCheckTimestamp(false)
                        .setCheckRevocation(false));
        if (result == null) {
            printResult("Reopen and validate", false);
            return false;
        }
        CPDFSignatureValidationReport[] reports = result.getReports();
        boolean oneSignature = reports.length == 1;
        printResult("Signature count = 1 (actual " + reports.length + ")", oneSignature);
        if (!oneSignature) {
            return false;
        }
        CPDFSignatureValidationReport report = reports[0];
        CPDFValidationReportItem integrity = report.getItem("integrity.valid");
        boolean intact = integrity != null && integrity.getStatus() == CPDFValidationStatus.VALID;
        outputListener.println("Field: " + report.getFieldName() + ", subFilter: " + report.getSubFilter()
                + ", digest: " + report.getDigestAlgorithm() + ", overall: " + report.getOverallStatus());
        printResult("Signature integrity is valid", intact);
        boolean nameMatches = expectedFieldName.equals(report.getFieldName());
        printResult("Signed field is " + expectedFieldName, nameMatches);
        return intact && nameMatches;
    }

    /** Checks the existing field kept its name and rectangle and is now signed. */
    private boolean verifyFieldUnchanged(File file, RectF expectedRect) {
        CPDFDocument document = new CPDFDocument(context);
        document.open(file.getAbsolutePath());
        try {
            int widgetCount = 0;
            CPDFSignatureWidget signed = null;
            List<CPDFAnnotation> annotations = document.pageAtIndex(0).getAnnotations();
            for (CPDFAnnotation annotation : annotations) {
                if (annotation instanceof CPDFWidget) {
                    widgetCount++;
                }
                if (annotation instanceof CPDFSignatureWidget
                        && EXISTING_FIELD_NAME.equals(((CPDFSignatureWidget) annotation).getFieldName())) {
                    signed = (CPDFSignatureWidget) annotation;
                }
            }
            printResult("Form field count unchanged (actual " + widgetCount + ")", widgetCount == 1);
            if (signed == null) {
                printResult("Field " + EXISTING_FIELD_NAME + " still exists", false);
                return false;
            }
            RectF rect = signed.getRect();
            boolean sameRect = Math.abs(rect.left - expectedRect.left) < 0.5f
                    && Math.abs(rect.top - expectedRect.top) < 0.5f
                    && Math.abs(rect.right - expectedRect.right) < 0.5f
                    && Math.abs(rect.bottom - expectedRect.bottom) < 0.5f;
            printResult("Field rect unchanged " + rect.toShortString(), sameRect);
            printResult("Field is signed", signed.isSigned());
            return widgetCount == 1 && sameRect && signed.isSigned();
        } finally {
            document.close();
        }
    }

    private void printWorkflowResult(CPDFSignatureWorkflowResult result) {
        outputListener.println("isSuccess: " + result.isSuccess());
        outputListener.println("subFilter: " + result.getSubFilter());
        outputListener.println("digestAlgorithm: " + result.getDigestAlgorithm());
        // NOT_CHECKED when verify-after-sign is off. With full checks a self-signed
        // certificate is usually INDETERMINATE (untrusted) even though the signature is intact.
        outputListener.println("postSignStatus: " + result.getPostSignStatus());
        if (!result.isSuccess()) {
            outputListener.println("firstErrorCode: " + result.getFirstErrorCode());
        }
    }

    private void printResult(String name, boolean passed) {
        outputListener.println((passed ? "PASS: " : "FAIL: ") + name);
    }

    private static CPDFSignatureAlgorithmPolicy.Digest toDigest(String name) {
        String normalized = name == null ? "" : name.replace("-", "").toUpperCase();
        for (CPDFSignatureAlgorithmPolicy.Digest digest : CPDFSignatureAlgorithmPolicy.Digest.values()) {
            if (digest.name().equals(normalized)) {
                return digest;
            }
        }
        return CPDFSignatureAlgorithmPolicy.Digest.SHA256;
    }

    /**
     * Stands in for a remote signing service: holds the private key and returns raw RSA
     * PKCS#1 v1.5 signatures. In production this would be an HTTP call or an HSM.
     */
    private static final class LocalSigningService implements CPDFExternalSigner {

        private static final byte[] SHA256_PREFIX = {0x30, 0x31, 0x30, 0x0d, 0x06, 0x09, 0x60, (byte) 0x86,
                0x48, 0x01, 0x65, 0x03, 0x04, 0x02, 0x01, 0x05, 0x00, 0x04, 0x20};
        private static final byte[] SHA384_PREFIX = {0x30, 0x41, 0x30, 0x0d, 0x06, 0x09, 0x60, (byte) 0x86,
                0x48, 0x01, 0x65, 0x03, 0x04, 0x02, 0x02, 0x05, 0x00, 0x04, 0x30};
        private static final byte[] SHA512_PREFIX = {0x30, 0x51, 0x30, 0x0d, 0x06, 0x09, 0x60, (byte) 0x86,
                0x48, 0x01, 0x65, 0x03, 0x04, 0x02, 0x03, 0x05, 0x00, 0x04, 0x40};

        private final PrivateKey privateKey;
        private final byte[] certificateDer;

        private LocalSigningService(PrivateKey privateKey, byte[] certificateDer) {
            this.privateKey = privateKey;
            this.certificateDer = certificateDer;
        }

        static LocalSigningService load(String pkcs12Path, String password) throws Exception {
            KeyStore keyStore = KeyStore.getInstance("PKCS12");
            try (InputStream input = new FileInputStream(pkcs12Path)) {
                keyStore.load(input, password.toCharArray());
            }
            Enumeration<String> aliases = keyStore.aliases();
            while (aliases.hasMoreElements()) {
                String alias = aliases.nextElement();
                if (keyStore.isKeyEntry(alias)) {
                    PrivateKey key = (PrivateKey) keyStore.getKey(alias, password.toCharArray());
                    Certificate certificate = keyStore.getCertificate(alias);
                    return new LocalSigningService(key, certificate.getEncoded());
                }
            }
            throw new IllegalStateException("No private key in the certificate file");
        }

        @Override
        public byte[] sign(CPDFExternalSignRequest request) throws Exception {
            if (request.getDataKind() == CPDFExternalSignRequest.DataKind.SIGNED_ATTRIBUTES) {
                // DER signedAttrs: hash and sign in one step.
                Signature signature = Signature.getInstance(hashThenSignName(request.getDigestAlgorithm()));
                signature.initSign(privateKey);
                signature.update(request.getData());
                return signature.sign();
            }
            // DIGEST / RAW_BYTE_RANGE_DIGEST: the data is already a digest.
            return signDigest(request.getData(), request.getDigestAlgorithm());
        }

        /** RSASSA-PKCS1-v1_5 over a DigestInfo built from a precomputed digest. */
        byte[] signDigest(byte[] digest, CPDFSignatureAlgorithmPolicy.Digest algorithm) throws Exception {
            ByteArrayOutputStream digestInfo = new ByteArrayOutputStream();
            digestInfo.write(digestInfoPrefix(algorithm));
            digestInfo.write(digest);
            Signature signature = Signature.getInstance("NONEwithRSA");
            signature.initSign(privateKey);
            signature.update(digestInfo.toByteArray());
            return signature.sign();
        }

        @Override
        public Algorithm getAlgorithm() {
            return Algorithm.RSA_PKCS1_V1_5;
        }

        @Override
        public byte[] getSignerCertificateDer() {
            return certificateDer.clone();
        }

        @Override
        public byte[][] getCertificateChainDer() {
            // The sample certificate is self-signed, so there are no intermediates.
            return new byte[0][];
        }

        private static String hashThenSignName(CPDFSignatureAlgorithmPolicy.Digest digest) {
            switch (digest) {
                case SHA384:
                    return "SHA384withRSA";
                case SHA512:
                    return "SHA512withRSA";
                case SHA256:
                    return "SHA256withRSA";
                default:
                    throw new IllegalArgumentException("Unsupported digest for an RSA key: " + digest);
            }
        }

        private static byte[] digestInfoPrefix(CPDFSignatureAlgorithmPolicy.Digest digest) {
            switch (digest) {
                case SHA384:
                    return SHA384_PREFIX;
                case SHA512:
                    return SHA512_PREFIX;
                case SHA256:
                    return SHA256_PREFIX;
                default:
                    throw new IllegalArgumentException("Unsupported digest for an RSA key: " + digest);
            }
        }
    }
}
