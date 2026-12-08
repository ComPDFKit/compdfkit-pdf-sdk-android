/**
 * Copyright © 2014-2026 PDF Technologies, Inc. All Rights Reserved.
 * <p>
 * THIS SOURCE CODE AND ANY ACCOMPANYING DOCUMENTATION ARE PROTECTED BY INTERNATIONAL COPYRIGHT LAW
 * AND MAY NOT BE RESOLD OR REDISTRIBUTED. USAGE IS BOUND TO THE ComPDFKit LICENSE AGREEMENT.
 * UNAUTHORIZED REPRODUCTION OR DISTRIBUTION IS SUBJECT TO CIVIL AND CRIMINAL PENALTIES.
 * This notice may not be removed from this file.
 */

package com.compdfkit.samples.samples;

import android.graphics.PointF;
import android.graphics.RectF;

import com.compdfkit.core.annotation.CPDFAnnotation;
import com.compdfkit.core.annotation.CPDFLineAnnotation;
import com.compdfkit.core.annotation.CPDFPolygonAnnotation;
import com.compdfkit.core.annotation.CPDFPolylineAnnotation;
import com.compdfkit.core.annotation.measure.CPDFArcMeasure;
import com.compdfkit.core.annotation.measure.CPDFCountMeasure;
import com.compdfkit.core.annotation.measure.CPDFMeasure;
import com.compdfkit.core.annotation.measure.CPDFMeasureCaption;
import com.compdfkit.core.annotation.measure.CPDFMeasureInfo;
import com.compdfkit.core.annotation.measure.CPDFMeasureType;
import com.compdfkit.core.annotation.measure.CPDFMeasureUnit;
import com.compdfkit.core.document.CPDFDocument;
import com.compdfkit.core.page.CPDFPage;
import com.compdfkit.samples.PDFSamples;
import com.compdfkit.samples.R;
import com.compdfkit.samples.util.OutputListener;

import java.io.File;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;

/**
 * Attaches measurements (distance, perimeter, area, angle, arc and count) to annotations with
 * known geometry, checks the results, changes the scale, then saves and reopens the document.
 * <p>
 * All coordinates are PDF page coordinates in points (origin bottom-left, 1 pt = 1/72 inch).
 * The default measurement unit is centimetres with a scale of 1 cm = 1 cm.
 */
public class MeasureTest extends PDFSamples {

    private static final double TOLERANCE = 0.01;

    public MeasureTest() {
        setTitle(R.string.measure_test_title);
        setDescription(R.string.measure_test_desc);
    }

    /**
     * One sample annotation, the measurement it carries and the expected main result.
     */
    private static final class MeasureCase {
        final String name;
        final CPDFMeasureType type;
        // main result category; null for COUNT, which is read with getCount()
        final CPDFMeasureCaption caption;
        double expected;
        String unit;

        MeasureCase(String name, CPDFMeasureType type, CPDFMeasureCaption caption, double expected, String unit) {
            this.name = name;
            this.type = type;
            this.caption = caption;
            this.expected = expected;
            this.unit = unit;
        }
    }

    @Override
    protected void run(OutputListener outputListener) {
        super.run(outputListener);
        printHead();
        CPDFDocument document = CPDFDocument.createDocument(context);
        CPDFPage page = document.insertBlankPage(0, 595, 842);

        List<MeasureCase> cases = new ArrayList<>();
        List<CPDFAnnotation> annotations = new ArrayList<>();

        //------------------------------------------
        //Samples 1 : distance on a line, 72 pt = 1 inch = 2.54 cm
        CPDFLineAnnotation line = (CPDFLineAnnotation) page.addAnnot(CPDFAnnotation.Type.LINE);
        line.setLinePoints(new PointF(72, 760), new PointF(144, 760));
        finishAnnotation(line, new RectF(62, 780, 154, 740));
        annotations.add(line);
        cases.add(new MeasureCase("Line distance", CPDFMeasureType.DISTANCE, CPDFMeasureCaption.LENGTH, 2.54, "cm"));

        //------------------------------------------
        //Samples 2 : perimeter on a polyline, two segments of 141.732 pt (5 cm) = 10 cm
        CPDFPolylineAnnotation perimeter = (CPDFPolylineAnnotation) page.addAnnot(CPDFAnnotation.Type.POLYLINE);
        perimeter.setVertices(new PointF[]{new PointF(130, 600), new PointF(271.732F, 600), new PointF(271.732F, 741.732F)});
        finishAnnotation(perimeter, new RectF(120, 752, 282, 590));
        annotations.add(perimeter);
        cases.add(new MeasureCase("Polyline perimeter", CPDFMeasureType.PERIMETER, CPDFMeasureCaption.LENGTH, 10.0, "cm"));

        //------------------------------------------
        //Samples 3 : area on a polygon, a 144 pt (5.08 cm) square = 25.8064 cm2
        CPDFPolygonAnnotation polygon = (CPDFPolygonAnnotation) page.addAnnot(CPDFAnnotation.Type.POLYGON);
        polygon.setVertices(new PointF[]{new PointF(300, 560), new PointF(444, 560), new PointF(444, 704), new PointF(300, 704)});
        finishAnnotation(polygon, new RectF(290, 714, 454, 550));
        annotations.add(polygon);
        cases.add(new MeasureCase("Polygon area", CPDFMeasureType.AREA, CPDFMeasureCaption.AREA, 25.8064, "cm2"));

        //------------------------------------------
        //Samples 4 : angle on a three-vertex polyline with a right angle at the middle vertex
        CPDFPolylineAnnotation angle = (CPDFPolylineAnnotation) page.addAnnot(CPDFAnnotation.Type.POLYLINE);
        angle.setVertices(new PointF[]{new PointF(100, 300), new PointF(200, 300), new PointF(200, 400)});
        finishAnnotation(angle, new RectF(90, 410, 210, 290));
        annotations.add(angle);
        cases.add(new MeasureCase("Polyline angle", CPDFMeasureType.ANGLE, CPDFMeasureCaption.ANGLE, 90.0, "degree"));

        //------------------------------------------
        //Samples 5 : arc on an ink annotation, a semicircle with a radius of 72 pt = 2.54 cm
        CPDFAnnotation arc = page.addAnnot(CPDFAnnotation.Type.INK);
        finishAnnotation(arc, new RectF(290, 504, 454, 390));
        annotations.add(arc);
        cases.add(new MeasureCase("Ink arc radius", CPDFMeasureType.ARC, CPDFMeasureCaption.RADIUS, 2.54, "cm"));

        //------------------------------------------
        //Samples 6 : count on a note annotation
        CPDFAnnotation count = page.addAnnot(CPDFAnnotation.Type.TEXT);
        finishAnnotation(count, new RectF(72, 200, 96, 176));
        annotations.add(count);
        cases.add(new MeasureCase("Note count", CPDFMeasureType.COUNT, null, 1, ""));

        printDividingLine();
        List<CPDFMeasure> measures = new ArrayList<>();
        for (int i = 0; i < cases.size(); i++) {
            measures.add(loadAndCheck(annotations.get(i), cases.get(i)));
        }

        //------------------------------------------
        //Samples 7 : change the scale of the distance measurement to 1 cm = 2 m
        printDividingLine();
        CPDFMeasure distance = measures.get(0);
        if (distance != null) {
            distance.setMeasureScale(1F, CPDFMeasureUnit.CM, 2F, CPDFMeasureUnit.M);
            distance.update();
            MeasureCase distanceCase = cases.get(0);
            distanceCase.expected = 2.54 * 2;
            distanceCase.unit = "m";
            outputListener.println("Scale: " + distance.getMeasureScaleText());
            checkResult(distanceCase, distance);
        }

        File file = new File(outputDir(), "MeasureTest/MeasureTest.pdf");
        saveSamplePDF(document, file, true);
        outputListener.println("Done. Results saved in MeasureTest.pdf");

        //------------------------------------------
        //Samples 8 : reopen, read the stored measurements and release one measurement object
        printDividingLine();
        verifyReopened(file, cases);
        printFooter();
    }

    private void finishAnnotation(CPDFAnnotation annotation, RectF rect) {
        annotation.setRect(rect);
        annotation.updateAp();
    }

    /**
     * Loads the measurement on the annotation, writes it with update() and checks the result.
     */
    private CPDFMeasure loadAndCheck(CPDFAnnotation annotation, MeasureCase measureCase) {
        List<CPDFMeasureType> supported = annotation.getSupportedMeasureTypes();
        outputListener.println(measureCase.name + ": " + annotation.getType() + " supports " + supported);
        if (!supported.contains(measureCase.type)) {
            outputListener.println("Known limitation: " + annotation.getType() + " does not support " + measureCase.type);
            return null;
        }
        CPDFMeasure measure = annotation.loadMeasure(measureCase.type);
        if (measure == null) {
            outputListener.println("FAIL: loadMeasure(" + measureCase.type + ") returned null");
            return null;
        }
        if (measure instanceof CPDFArcMeasure) {
            // clockwise points: start, a point on the arc, end. Centre (372, 400), radius 72 pt.
            ((CPDFArcMeasure) measure).setArcPoints(new PointF(300, 400), new PointF(372, 472), new PointF(444, 400));
        }
        // choose which results the caption shows
        CPDFMeasureInfo info = measure.getMeasureInfo();
        if (info != null) {
            info.setCaptions(captionsFor(measureCase.type));
            measure.setMeasureInfo(info);
        }
        measure.update();
        checkResult(measureCase, measure);
        return measure;
    }

    private void checkResult(MeasureCase measureCase, CPDFMeasure measure) {
        outputListener.println("  Formatted value: " + measure.getFormattedValue());
        if (measure instanceof CPDFCountMeasure) {
            int value = ((CPDFCountMeasure) measure).getCount();
            printCheck(measureCase.name + " = " + value + ", expected >= 1", value >= 1);
            return;
        }
        double value = measure.getResult(measureCase.caption);
        boolean passed = Math.abs(value - measureCase.expected) <= Math.abs(measureCase.expected) * TOLERANCE;
        printCheck(String.format(Locale.US, "%s = %.4f %s, expected %.4f", measureCase.name, value,
                measureCase.unit, measureCase.expected), passed);
    }

    private void verifyReopened(File file, List<MeasureCase> cases) {
        CPDFDocument document = new CPDFDocument(context);
        document.open(file.getAbsolutePath());
        List<CPDFAnnotation> annotations = document.pageAtIndex(0).getAnnotations();
        if (annotations == null || annotations.size() != cases.size()) {
            printCheck("reopened page lists " + cases.size() + " annotations", false);
            document.close();
            return;
        }
        outputListener.println("Reopened " + file.getName());
        for (int i = 0; i < cases.size(); i++) {
            CPDFAnnotation annotation = annotations.get(i);
            MeasureCase measureCase = cases.get(i);
            printCheck(measureCase.name + " isMeasured() after reopen", annotation.isMeasured());
            CPDFMeasure measure = annotation.loadMeasure(measureCase.type);
            if (measure == null) {
                printCheck(measureCase.name + " loadMeasure after reopen", false);
                continue;
            }
            checkResult(measureCase, measure);
        }

        // removeMeasure() releases the loaded measurement object only; the data stored in the PDF is kept.
        CPDFAnnotation line = annotations.get(0);
        CPDFMeasure loaded = line.getMeasure();
        boolean removed = line.removeMeasure();
        printCheck("removeMeasure() released the measurement object",
                removed && loaded != null && !loaded.isValid() && line.getMeasure() == null);
        printCheck("measurement data is still stored in the PDF (isMeasured)", line.isMeasured());
        document.close();
    }

    private static EnumSet<CPDFMeasureCaption> captionsFor(CPDFMeasureType type) {
        switch (type) {
            case AREA:
                return EnumSet.of(CPDFMeasureCaption.AREA);
            case ANGLE:
                return EnumSet.of(CPDFMeasureCaption.ANGLE);
            case COUNT:
                return EnumSet.of(CPDFMeasureCaption.COUNT);
            case ARC:
                return EnumSet.of(CPDFMeasureCaption.ARC_LENGTH, CPDFMeasureCaption.RADIUS, CPDFMeasureCaption.ANGLE);
            default:
                return EnumSet.of(CPDFMeasureCaption.LENGTH);
        }
    }

    private void printCheck(String name, boolean passed) {
        outputListener.println((passed ? "PASS: " : "FAIL: ") + name);
    }
}
