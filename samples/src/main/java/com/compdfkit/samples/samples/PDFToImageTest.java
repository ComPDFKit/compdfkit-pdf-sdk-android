/**
 * Copyright © 2014-2026 PDF Technologies, Inc. All Rights Reserved.
 * <p>
 * THIS SOURCE CODE AND ANY ACCOMPANYING DOCUMENTATION ARE PROTECTED BY INTERNATIONAL COPYRIGHT LAW
 * AND MAY NOT BE RESOLD OR REDISTRIBUTED. USAGE IS BOUND TO THE ComPDFKit LICENSE AGREEMENT.
 * UNAUTHORIZED REPRODUCTION OR DISTRIBUTION IS SUBJECT TO CIVIL AND CRIMINAL PENALTIES.
 * This notice may not be removed from this file.
 */

package com.compdfkit.samples.samples;


import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.RectF;

import com.compdfkit.core.document.CPDFDocument;
import com.compdfkit.core.page.CPDFPage;
import com.compdfkit.core.page.CPDFProgressiveRenderOptions;
import com.compdfkit.core.page.CPDFProgressiveRenderSession;
import com.compdfkit.core.page.CPDFProgressiveRenderStatus;
import com.compdfkit.samples.PDFSamples;
import com.compdfkit.samples.R;
import com.compdfkit.samples.util.FileUtils;
import com.compdfkit.samples.util.OutputListener;
import com.compdfkit.ui.utils.CPDFBitmapUtils;

import java.io.File;

public class PDFToImageTest extends PDFSamples {

    public PDFToImageTest() {
        setTitle(R.string.pdf_to_image_test_title);
        setDescription(R.string.pdf_to_image_test_desc);
    }

    @Override
    protected void run(OutputListener outputListener) {
        super.run(outputListener);
        printHead();
        outputListener.println();
        CPDFDocument document = new CPDFDocument(context);
        String assetsName = "CommonFivePage.pdf";
        document.open(FileUtils.getAssetsTempFile(context, assetsName));
        // Render each page of the document as an image
        for (int i = 0; i < document.getPageCount(); i++) {
            // page size
            RectF size = document.getPageSize(i);
            Bitmap bitmap = Bitmap.createBitmap((int) size.width(), (int) size.height(), Bitmap.Config.ARGB_8888);
            boolean success = document.renderPageAtIndex(
                    bitmap,
                    i,
                    (int) size.width(),
                    (int) size.height(),
                    0,
                    0,
                    (int) size.width(),
                    (int) size.height(),
                    Color.WHITE,
                    255,
                    0,
                    true,
                    true
            );
            if (success) {
                File file = new File(outputDir(), "PDFToImageTest/" + FileUtils.getNameWithoutExtension(assetsName) + "/PDFToImageTest" + i + ".png");
                file.getParentFile().mkdirs();
                // save bitmap
                CPDFBitmapUtils.saveBitmap(bitmap, file.getAbsolutePath());
                outputListener.println("Done.");
                if (file.exists()) {
                    outputListener.println("Done. Results saved in " + file.getName());
                    addFileList(file.getAbsolutePath());
                }
            }
        }
        printDividingLine();
        progressiveRenderSample(document, FileUtils.getNameWithoutExtension(assetsName));
        document.close();
        printFooter();
    }

    /**
     * Renders the first page in time-sliced steps with a progressive render session.
     * Each step renders for about one time slice and returns TO_BE_CONTINUED until the page is
     * complete. Do not modify the page while the session is open: page content changes close it.
     */
    private void progressiveRenderSample(CPDFDocument document, String outputName) {
        outputListener.println("Progressive render: page 1");
        CPDFPage page = document.pageAtIndex(0);
        RectF size = page.getSize();
        CPDFProgressiveRenderOptions options = new CPDFProgressiveRenderOptions.Builder(
                (int) size.width(), (int) size.height())
                .setBackgroundColor(Color.WHITE)
                .setRenderAnnotations(true)
                .setRenderForms(true)
                // render about 4 ms per step
                .setTimeSliceMs(4)
                .build();
        CPDFProgressiveRenderSession session = page.startProgressiveRender(options);
        if (session == null) {
            outputListener.println("FAIL: startProgressiveRender returned null");
            return;
        }
        try {
            CPDFProgressiveRenderStatus status = session.start();
            int steps = 1;
            while (status == CPDFProgressiveRenderStatus.TO_BE_CONTINUED) {
                // A viewer could show the partial result here with session.copyTo(previewBitmap).
                status = session.continueRender();
                steps++;
            }
            outputListener.println("Render steps: " + steps + ", final status: " + status);
            outputListener.println((status == CPDFProgressiveRenderStatus.DONE ? "PASS: " : "FAIL: ")
                    + "progressive render finished with DONE");
            if (status == CPDFProgressiveRenderStatus.DONE) {
                Bitmap bitmap = session.getBitmap();
                File file = new File(outputDir(), "PDFToImageTest/" + outputName + "/ProgressiveRender0.png");
                file.getParentFile().mkdirs();
                CPDFBitmapUtils.saveBitmap(bitmap, file.getAbsolutePath());
                bitmap.recycle();
                if (file.exists()) {
                    outputListener.println("Done. Results saved in " + file.getName());
                    addFileList(file.getAbsolutePath());
                }
            }
        } finally {
            // Always close the session; it keeps the page and the document reachable until closed.
            session.close();
        }
    }
}
