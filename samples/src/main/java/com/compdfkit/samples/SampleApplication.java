/**
 * Copyright © 2014-2026 PDF Technologies, Inc. All Rights Reserved.
 *
 * THIS SOURCE CODE AND ANY ACCOMPANYING DOCUMENTATION ARE PROTECTED BY INTERNATIONAL COPYRIGHT LAW
 * AND MAY NOT BE RESOLD OR REDISTRIBUTED. USAGE IS BOUND TO THE ComPDFKit LICENSE AGREEMENT.
 * UNAUTHORIZED REPRODUCTION OR DISTRIBUTION IS SUBJECT TO CIVIL AND CRIMINAL PENALTIES.
 * This notice may not be removed from this file.
 */

package com.compdfkit.samples;


import android.app.Application;
import android.util.Log;

import com.compdfkit.core.document.CPDFSdk;
import com.compdfkit.samples.samples.AnnotationImportExportTest;
import com.compdfkit.samples.samples.AnnotationReplyTest;
import com.compdfkit.samples.samples.AnnotationApiSample;
import com.compdfkit.samples.samples.AnnotationTest;
import com.compdfkit.samples.samples.AttachmentTest;
import com.compdfkit.samples.samples.BackgroundTest;
import com.compdfkit.samples.samples.BatesTest;
import com.compdfkit.samples.samples.BookmarkTest;
import com.compdfkit.samples.samples.CompareTest;
import com.compdfkit.samples.samples.CompressTest;
import com.compdfkit.samples.samples.ContentEditorTest;
import com.compdfkit.samples.samples.DigitalSignaturesTest;
import com.compdfkit.samples.samples.DocumentInfoTest;
import com.compdfkit.samples.samples.DocumentSaveExtraFontSubsetTest;
import com.compdfkit.samples.samples.EncryptTest;
import com.compdfkit.samples.samples.ExternalSignatureWorkflowTest;
import com.compdfkit.samples.samples.FlattenTest;
import com.compdfkit.samples.samples.FormFieldsAdvancedTest;
import com.compdfkit.samples.samples.HeaderFooterTest;
import com.compdfkit.samples.samples.ImageExtractTest;
import com.compdfkit.samples.samples.InteractiveFormsTest;
import com.compdfkit.samples.samples.MeasureTest;
import com.compdfkit.samples.samples.OutlineTest;
import com.compdfkit.samples.samples.PDFATest;
import com.compdfkit.samples.samples.PDFPageTest;
import com.compdfkit.samples.samples.PDFRedactTest;
import com.compdfkit.samples.samples.PDFToImageTest;
import com.compdfkit.samples.samples.TextExtractTest;
import com.compdfkit.samples.samples.TextSearchTest;
import com.compdfkit.samples.samples.WatermarkTest;

import java.util.ArrayList;
import java.util.List;

public class SampleApplication extends Application {

    private static SampleApplication application;

    public List<PDFSamples> samplesList = new ArrayList<>();


    public static SampleApplication getInstance(){
        return application;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        application = this;
        CPDFSdk.initWithPath(this, "assets://license_key_android.xml", (verifyCode, verifyMsg) -> {
            Log.e("ComPDFKit---", "verifyCode: " + verifyCode + ", verifyMsg: " + verifyMsg);
        });
        samplesList.clear();
        samplesList.add(new DocumentSaveExtraFontSubsetTest());
        samplesList.add(new DigitalSignaturesTest());
        samplesList.add(new ExternalSignatureWorkflowTest());
        samplesList.add(new BookmarkTest());
        samplesList.add(new OutlineTest());
        samplesList.add(new PDFToImageTest());
        samplesList.add(new TextSearchTest());
        samplesList.add(new AnnotationTest());
        samplesList.add(new AnnotationApiSample(AnnotationApiSample.Scenario.SHARING));
        samplesList.add(new AnnotationApiSample(AnnotationApiSample.Scenario.DATA_AND_FLAGS));
        samplesList.add(new AnnotationImportExportTest());
        samplesList.add(new AnnotationReplyTest());
        samplesList.add(new MeasureTest());
        samplesList.add(new InteractiveFormsTest());
        samplesList.add(new FormFieldsAdvancedTest());
        samplesList.add(new PDFPageTest());
        samplesList.add(new ImageExtractTest());
        samplesList.add(new TextExtractTest());
        samplesList.add(new DocumentInfoTest());
        samplesList.add(new WatermarkTest());
        samplesList.add(new BackgroundTest());
        samplesList.add(new HeaderFooterTest());
        samplesList.add(new BatesTest());
        samplesList.add(new PDFRedactTest());
        samplesList.add(new EncryptTest());
        samplesList.add(new PDFATest());
        samplesList.add(new FlattenTest());
        samplesList.add(new ContentEditorTest());
        samplesList.add(new CompareTest());
        samplesList.add(new AttachmentTest());
        samplesList.add(new CompressTest());
    }
}
