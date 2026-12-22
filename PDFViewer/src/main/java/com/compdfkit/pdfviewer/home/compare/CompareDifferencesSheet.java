/**
 * Copyright © 2014-2026 PDF Technologies, Inc. All Rights Reserved.
 * <p>
 * THIS SOURCE CODE AND ANY ACCOMPANYING DOCUMENTATION ARE PROTECTED BY INTERNATIONAL COPYRIGHT LAW
 * AND MAY NOT BE RESOLD OR REDISTRIBUTED. USAGE IS BOUND TO THE ComPDFKit LICENSE AGREEMENT.
 * UNAUTHORIZED REPRODUCTION OR DISTRIBUTION IS SUBJECT TO CIVIL AND CRIMINAL PENALTIES.
 * This notice may not be removed from this file.
 */

package com.compdfkit.pdfviewer.home.compare;

import android.graphics.Typeface;
import android.os.Bundle;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.compdfkit.pdfviewer.R;
import com.compdfkit.tools.common.basic.fragment.CBasicBottomSheetDialogFragment;
import com.google.android.material.bottomsheet.BottomSheetBehavior;

/**
 * Bottom sheet that lists what the comparison reported.
 * <p>
 * The activity passes the text it already built, so the sheet does not depend on the result
 * document or on the comparison objects (which are released when the activity goes away).
 */
public class CompareDifferencesSheet extends CBasicBottomSheetDialogFragment {

    private static final String ARG_SUMMARY = "summary";

    private static final String ARG_DETAILS = "details";

    public static CompareDifferencesSheet newInstance(@NonNull String summary,
                                                      @Nullable String details) {
        CompareDifferencesSheet sheet = new CompareDifferencesSheet();
        Bundle args = new Bundle();
        args.putString(ARG_SUMMARY, summary);
        args.putString(ARG_DETAILS, details);
        sheet.setArguments(args);
        return sheet;
    }

    @Override
    public void onStart() {
        super.onStart();
        View parent = (View) getView().getParent();
        BottomSheetBehavior<View> behavior = BottomSheetBehavior.from(parent);
        behavior.setState(BottomSheetBehavior.STATE_EXPANDED);
        behavior.setSkipCollapsed(true);
    }

    @Override
    protected int layoutId() {
        return R.layout.fragment_compare_differences;
    }

    @Override
    protected void onCreateView(View rootView) {
        TextView summaryView = rootView.findViewById(R.id.tv_summary);
        TextView legendView = rootView.findViewById(R.id.tv_legend);
        TextView detailsView = rootView.findViewById(R.id.tv_details);
        Bundle args = getArguments();
        summaryView.setText(args != null ? args.getString(ARG_SUMMARY) : null);
        legendView.setText(buildColoredLegend(getString(R.string.compare_legend)));
        String details = args != null ? args.getString(ARG_DETAILS) : null;
        detailsView.setText(details);
        detailsView.setVisibility(TextUtils.isEmpty(details) ? View.GONE : View.VISIBLE);
    }

    private CharSequence buildColoredLegend(@NonNull String legend) {
        SpannableStringBuilder builder = new SpannableStringBuilder(legend);
        applyLegendColor(builder, legend, "green", CompareRunner.COLOR_INSERT);
        applyLegendColor(builder, legend, "red", CompareRunner.COLOR_DELETE);
        applyLegendColor(builder, legend, "blue", CompareRunner.COLOR_REPLACE);
        applyLegendColor(builder, legend, "yellow", CompareRunner.COLOR_CHANGE);
        return builder;
    }

    private static void applyLegendColor(@NonNull SpannableStringBuilder builder,
                                         @NonNull String source,
                                         @NonNull String token,
                                         int color) {
        int index = source.indexOf(token);
        if (index >= 0) {
            int end = index + token.length();
            builder.setSpan(new ForegroundColorSpan(color), index, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            builder.setSpan(new StyleSpan(Typeface.BOLD), index, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
    }

    @Override
    protected void onViewCreate() {
    }
}
