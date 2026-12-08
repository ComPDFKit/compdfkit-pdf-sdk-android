/**
 * Copyright © 2014-2026 PDF Technologies, Inc. All Rights Reserved.
 *
 * THIS SOURCE CODE AND ANY ACCOMPANYING DOCUMENTATION ARE PROTECTED BY INTERNATIONAL COPYRIGHT LAW
 * AND MAY NOT BE RESOLD OR REDISTRIBUTED. USAGE IS BOUND TO THE ComPDFKit LICENSE AGREEMENT.
 * UNAUTHORIZED REPRODUCTION OR DISTRIBUTION IS SUBJECT TO CIVIL AND CRIMINAL PENALTIES.
 * This notice may not be removed from this file.
 */

package com.compdfkit.samples.samples

import android.graphics.PointF
import android.graphics.RectF
import com.compdfkit.core.annotation.CPDFAnnotation
import com.compdfkit.core.annotation.CPDFLineAnnotation
import com.compdfkit.core.annotation.CPDFPolygonAnnotation
import com.compdfkit.core.annotation.CPDFPolylineAnnotation
import com.compdfkit.core.annotation.measure.CPDFArcMeasure
import com.compdfkit.core.annotation.measure.CPDFCountMeasure
import com.compdfkit.core.annotation.measure.CPDFMeasure
import com.compdfkit.core.annotation.measure.CPDFMeasureCaption
import com.compdfkit.core.annotation.measure.CPDFMeasureType
import com.compdfkit.core.annotation.measure.CPDFMeasureUnit
import com.compdfkit.core.document.CPDFDocument
import com.compdfkit.samples.PDFSamples
import com.compdfkit.samples.R
import com.compdfkit.samples.util.OutputListener
import java.io.File
import java.util.EnumSet
import java.util.Locale
import kotlin.math.abs

/**
 * Attaches measurements (distance, perimeter, area, angle, arc and count) to annotations with
 * known geometry, checks the results, changes the scale, then saves and reopens the document.
 *
 * All coordinates are PDF page coordinates in points (origin bottom-left, 1 pt = 1/72 inch).
 * The default measurement unit is centimetres with a scale of 1 cm = 1 cm.
 */
class MeasureTest : PDFSamples() {

    init {
        setTitle(R.string.measure_test_title)
        setDescription(R.string.measure_test_desc)
    }

    /**
     * One sample annotation, the measurement it carries and the expected main result.
     * [caption] is null for COUNT, which is read with getCount().
     */
    private class MeasureCase(
        val name: String,
        val type: CPDFMeasureType,
        val caption: CPDFMeasureCaption?,
        var expected: Double,
        var unit: String
    )

    override fun run(outputListener: OutputListener?) {
        super.run(outputListener)
        printHead()
        val document = CPDFDocument.createDocument(context())
        val page = document.insertBlankPage(0, 595f, 842f)

        val cases = mutableListOf<MeasureCase>()
        val annotations = mutableListOf<CPDFAnnotation>()

        //------------------------------------------
        //Samples 1 : distance on a line, 72 pt = 1 inch = 2.54 cm
        val line = page.addAnnot(CPDFAnnotation.Type.LINE) as CPDFLineAnnotation
        line.setLinePoints(PointF(72f, 760f), PointF(144f, 760f))
        finishAnnotation(line, RectF(62f, 780f, 154f, 740f))
        annotations.add(line)
        cases.add(MeasureCase("Line distance", CPDFMeasureType.DISTANCE, CPDFMeasureCaption.LENGTH, 2.54, "cm"))

        //------------------------------------------
        //Samples 2 : perimeter on a polyline, two segments of 141.732 pt (5 cm) = 10 cm
        val perimeter = page.addAnnot(CPDFAnnotation.Type.POLYLINE) as CPDFPolylineAnnotation
        perimeter.setVertices(arrayOf(PointF(130f, 600f), PointF(271.732f, 600f), PointF(271.732f, 741.732f)))
        finishAnnotation(perimeter, RectF(120f, 752f, 282f, 590f))
        annotations.add(perimeter)
        cases.add(MeasureCase("Polyline perimeter", CPDFMeasureType.PERIMETER, CPDFMeasureCaption.LENGTH, 10.0, "cm"))

        //------------------------------------------
        //Samples 3 : area on a polygon, a 144 pt (5.08 cm) square = 25.8064 cm2
        val polygon = page.addAnnot(CPDFAnnotation.Type.POLYGON) as CPDFPolygonAnnotation
        polygon.setVertices(arrayOf(PointF(300f, 560f), PointF(444f, 560f), PointF(444f, 704f), PointF(300f, 704f)))
        finishAnnotation(polygon, RectF(290f, 714f, 454f, 550f))
        annotations.add(polygon)
        cases.add(MeasureCase("Polygon area", CPDFMeasureType.AREA, CPDFMeasureCaption.AREA, 25.8064, "cm2"))

        //------------------------------------------
        //Samples 4 : angle on a three-vertex polyline with a right angle at the middle vertex
        val angle = page.addAnnot(CPDFAnnotation.Type.POLYLINE) as CPDFPolylineAnnotation
        angle.setVertices(arrayOf(PointF(100f, 300f), PointF(200f, 300f), PointF(200f, 400f)))
        finishAnnotation(angle, RectF(90f, 410f, 210f, 290f))
        annotations.add(angle)
        cases.add(MeasureCase("Polyline angle", CPDFMeasureType.ANGLE, CPDFMeasureCaption.ANGLE, 90.0, "degree"))

        //------------------------------------------
        //Samples 5 : arc on an ink annotation, a semicircle with a radius of 72 pt = 2.54 cm
        val arc = page.addAnnot(CPDFAnnotation.Type.INK)
        finishAnnotation(arc, RectF(290f, 504f, 454f, 390f))
        annotations.add(arc)
        cases.add(MeasureCase("Ink arc radius", CPDFMeasureType.ARC, CPDFMeasureCaption.RADIUS, 2.54, "cm"))

        //------------------------------------------
        //Samples 6 : count on a note annotation
        val count = page.addAnnot(CPDFAnnotation.Type.TEXT)
        finishAnnotation(count, RectF(72f, 200f, 96f, 176f))
        annotations.add(count)
        cases.add(MeasureCase("Note count", CPDFMeasureType.COUNT, null, 1.0, ""))

        printDividingLine()
        val measures = cases.indices.map { loadAndCheck(annotations[it], cases[it]) }

        //------------------------------------------
        //Samples 7 : change the scale of the distance measurement to 1 cm = 2 m
        printDividingLine()
        measures[0]?.let { distance ->
            distance.setMeasureScale(1f, CPDFMeasureUnit.CM, 2f, CPDFMeasureUnit.M)
            distance.update()
            val distanceCase = cases[0]
            distanceCase.expected = 2.54 * 2
            distanceCase.unit = "m"
            outputListener?.println("Scale: ${distance.measureScaleText}")
            checkResult(distanceCase, distance)
        }

        val file = File(outputDir(), "MeasureTest/MeasureTest.pdf")
        saveSamplePDF(document, file, true)
        outputListener?.println("Done. Results saved in MeasureTest.pdf")

        //------------------------------------------
        //Samples 8 : reopen, read the stored measurements and release one measurement object
        printDividingLine()
        verifyReopened(file, cases)
        printFooter()
    }

    private fun finishAnnotation(annotation: CPDFAnnotation, rect: RectF) {
        annotation.rect = rect
        annotation.updateAp()
    }

    /**
     * Loads the measurement on the annotation, writes it with update() and checks the result.
     */
    private fun loadAndCheck(annotation: CPDFAnnotation, measureCase: MeasureCase): CPDFMeasure? {
        val supported = annotation.supportedMeasureTypes
        outputListener?.println("${measureCase.name}: ${annotation.type} supports $supported")
        if (!supported.contains(measureCase.type)) {
            outputListener?.println("Known limitation: ${annotation.type} does not support ${measureCase.type}")
            return null
        }
        val measure = annotation.loadMeasure(measureCase.type)
        if (measure == null) {
            outputListener?.println("FAIL: loadMeasure(${measureCase.type}) returned null")
            return null
        }
        if (measure is CPDFArcMeasure) {
            // clockwise points: start, a point on the arc, end. Centre (372, 400), radius 72 pt.
            measure.setArcPoints(PointF(300f, 400f), PointF(372f, 472f), PointF(444f, 400f))
        }
        // choose which results the caption shows
        measure.measureInfo?.let { info ->
            info.setCaptions(captionsFor(measureCase.type))
            measure.measureInfo = info
        }
        measure.update()
        checkResult(measureCase, measure)
        return measure
    }

    private fun checkResult(measureCase: MeasureCase, measure: CPDFMeasure) {
        outputListener?.println("  Formatted value: ${measure.formattedValue}")
        if (measure is CPDFCountMeasure) {
            val value = measure.count
            printCheck("${measureCase.name} = $value, expected >= 1", value >= 1)
            return
        }
        val value = measure.getResult(measureCase.caption)
        val passed = abs(value - measureCase.expected) <= abs(measureCase.expected) * TOLERANCE
        printCheck(
            String.format(
                Locale.US, "%s = %.4f %s, expected %.4f",
                measureCase.name, value, measureCase.unit, measureCase.expected
            ), passed
        )
    }

    private fun verifyReopened(file: File, cases: List<MeasureCase>) {
        val document = CPDFDocument(context())
        document.open(file.absolutePath)
        val annotations = document.pageAtIndex(0).annotations
        if (annotations == null || annotations.size != cases.size) {
            printCheck("reopened page lists ${cases.size} annotations", false)
            document.close()
            return
        }
        outputListener?.println("Reopened ${file.name}")
        for (i in cases.indices) {
            val annotation = annotations[i]
            val measureCase = cases[i]
            printCheck("${measureCase.name} isMeasured() after reopen", annotation.isMeasured)
            val measure = annotation.loadMeasure(measureCase.type)
            if (measure == null) {
                printCheck("${measureCase.name} loadMeasure after reopen", false)
                continue
            }
            checkResult(measureCase, measure)
        }

        // removeMeasure() releases the loaded measurement object only; the data stored in the PDF is kept.
        val line = annotations[0]
        val loaded = line.measure
        val removed = line.removeMeasure()
        printCheck(
            "removeMeasure() released the measurement object",
            removed && loaded != null && !loaded.isValid && line.measure == null
        )
        printCheck("measurement data is still stored in the PDF (isMeasured)", line.isMeasured)
        document.close()
    }

    private fun printCheck(name: String, passed: Boolean) {
        outputListener?.println((if (passed) "PASS: " else "FAIL: ") + name)
    }

    companion object {
        private const val TOLERANCE = 0.01

        private fun captionsFor(type: CPDFMeasureType): EnumSet<CPDFMeasureCaption> = when (type) {
            CPDFMeasureType.AREA -> EnumSet.of(CPDFMeasureCaption.AREA)
            CPDFMeasureType.ANGLE -> EnumSet.of(CPDFMeasureCaption.ANGLE)
            CPDFMeasureType.COUNT -> EnumSet.of(CPDFMeasureCaption.COUNT)
            CPDFMeasureType.ARC -> EnumSet.of(
                CPDFMeasureCaption.ARC_LENGTH, CPDFMeasureCaption.RADIUS, CPDFMeasureCaption.ANGLE
            )
            else -> EnumSet.of(CPDFMeasureCaption.LENGTH)
        }
    }
}
