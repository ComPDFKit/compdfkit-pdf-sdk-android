/**
 * Copyright © 2014-2026 PDF Technologies, Inc. All Rights Reserved.
 * <p>
 * THIS SOURCE CODE AND ANY ACCOMPANYING DOCUMENTATION ARE PROTECTED BY INTERNATIONAL COPYRIGHT LAW
 * AND MAY NOT BE RESOLD OR REDISTRIBUTED. USAGE IS BOUND TO THE ComPDFKit LICENSE AGREEMENT.
 * UNAUTHORIZED REPRODUCTION OR DISTRIBUTION IS SUBJECT TO CIVIL AND CRIMINAL PENALTIES.
 * This notice may not be removed from this file.
 */

package com.compdfkit.tools.common.pdf.config.json;

import com.compdfkit.core.annotation.CPDFTextAttribute;

/**
 * Defaults shared by several sections of the JSON configuration.
 *
 * <p>Only values that are repeated in more than one parser live here; a default that belongs to
 * a single field stays next to the field it fills, where it is easier to read. The values are
 * exactly the ones the parsers used before the refactor and must not change: the committed
 * snapshots in {@code src/test/resources/config-snapshots} compare against them.</p>
 */
final class ConfigDefaults {

    /** Default colour of annotation and content editor strokes. */
    static final String COLOR_BLACK = "#000000";

    /** Default colour of form field borders. */
    static final String COLOR_WHITE = "#FFFFFF";

    /** Fully opaque alpha, used for colours that have no separate alpha field. */
    static final int ALPHA_OPAQUE = 255;

    /** Default border width of annotations and of ink strokes. */
    static final float ANNOTATION_BORDER_WIDTH = 10f;

    /** Default border width of form fields. */
    static final float FORM_BORDER_WIDTH = 5f;

    /** Default font size of annotations, content editor text and form fields. */
    static final int FONT_SIZE = 20;

    /** Default font family: the font the SDK always has. */
    static final String FONT_FAMILY = CPDFTextAttribute.FontNameHelper.Font_Default_Type;

    /** Default font style. */
    static final String FONT_STYLE = "Regular";

    private ConfigDefaults() {
    }
}
