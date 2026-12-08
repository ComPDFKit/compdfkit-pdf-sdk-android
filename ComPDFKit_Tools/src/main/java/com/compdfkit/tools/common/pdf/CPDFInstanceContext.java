/**
 * Copyright © 2014-2026 PDF Technologies, Inc. All Rights Reserved.
 * <p>
 * THIS SOURCE CODE AND ANY ACCOMPANYING DOCUMENTATION ARE PROTECTED BY INTERNATIONAL COPYRIGHT LAW
 * AND MAY NOT BE RESOLD OR REDISTRIBUTED. USAGE IS BOUND TO THE ComPDFKit LICENSE AGREEMENT.
 * UNAUTHORIZED REPRODUCTION OR DISTRIBUTION IS SUBJECT TO CIVIL AND CRIMINAL PENALTIES.
 * This notice may not be removed from this file.
 */

package com.compdfkit.tools.common.pdf;

import android.view.View;
import android.view.ViewParent;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StyleRes;

import com.compdfkit.tools.R;
import com.compdfkit.tools.common.interfaces.CPDFCustomEventCallback;
import com.compdfkit.tools.common.pdf.config.CPDFConfiguration;

import java.lang.ref.WeakReference;

/**
 * State owned by one {@code CPDFViewCtrl} (and the {@link CPDFDocumentFragment} hosting it), so
 * several document views in one Activity do not share configuration, theme or event receivers.
 * <p>
 * The context is stored as a view tag on the view controller, its reader view and the fragment
 * root. Components inside those hierarchies find it with {@link #get(View)}; components outside
 * them (dialogs, popups, activities) must be handed the values explicitly.
 */
public final class CPDFInstanceContext {

    @Nullable
    private CPDFConfiguration configuration;

    @StyleRes
    private int themeId;

    @Nullable
    private CPDFCustomEventCallback eventCallback;

    private boolean scopedEventCallback;

    @Nullable
    private WeakReference<CPDFDocumentFragment> owner;

    @NonNull
    private String searchReplaceText = "";

    /**
     * Finds the context attached to {@code view} or its nearest ancestor.
     */
    @Nullable
    public static CPDFInstanceContext get(@Nullable View view) {
        View current = view;
        while (current != null) {
            Object tag = current.getTag(R.id.tools_instance_context);
            if (tag instanceof CPDFInstanceContext) {
                return (CPDFInstanceContext) tag;
            }
            ViewParent parent = current.getParent();
            current = parent instanceof View ? (View) parent : null;
        }
        return null;
    }

    /**
     * Configuration of the instance owning {@code view}; falls back to the legacy global
     * configuration when the view belongs to no instance or the instance has none yet.
     */
    @Nullable
    @SuppressWarnings("deprecation")
    public static CPDFConfiguration configOf(@Nullable View view) {
        CPDFInstanceContext context = get(view);
        if (context != null && context.configuration != null) {
            return context.configuration;
        }
        return CPDFApplyConfigUtil.getInstance().getConfiguration();
    }

    /**
     * Theme of the instance owning {@code view}; falls back to the legacy global theme.
     */
    @StyleRes
    @SuppressWarnings("deprecation")
    public static int themeIdOf(@Nullable View view) {
        CPDFInstanceContext context = get(view);
        if (context != null && context.themeId != 0) {
            return context.themeId;
        }
        return CPDFApplyConfigUtil.getInstance().getGlobalThemeId();
    }

    /**
     * Owning fragment of {@code view}, or null when the view is not hosted by a
     * {@link CPDFDocumentFragment}.
     */
    @Nullable
    public static CPDFDocumentFragment fragmentOf(@Nullable View view) {
        CPDFInstanceContext context = get(view);
        return context != null ? context.getOwner() : null;
    }

    /** Stores {@code context} on {@code view} so that the view and its descendants can find it. */
    public static void attach(@Nullable View view, @Nullable CPDFInstanceContext context) {
        if (view != null) {
            view.setTag(R.id.tools_instance_context, context);
        }
    }

    /** @return the configuration of this document view, or null before one is set. */
    @Nullable
    public CPDFConfiguration getConfiguration() {
        return configuration;
    }

    /** Sets the configuration read by the components of this document view. */
    public void setConfiguration(@Nullable CPDFConfiguration configuration) {
        this.configuration = configuration;
    }

    /** @return the ComPDFKit theme of this document view, or 0 when not resolved yet. */
    @StyleRes
    public int getThemeId() {
        return themeId;
    }

    /** Sets the ComPDFKit theme used by dialogs and popups of this document view. */
    public void setThemeId(@StyleRes int themeId) {
        this.themeId = themeId;
    }

    /** @return the receiver of this document view's custom events, or null. */
    @Nullable
    public CPDFCustomEventCallback getEventCallback() {
        return eventCallback;
    }

    /** @return true once a receiver (possibly null) was set, so events skip the global helper. */
    public boolean hasScopedEventCallback() {
        return scopedEventCallback;
    }

    /** Setting null explicitly scopes events to this instance without a receiver. */
    public void setEventCallback(@Nullable CPDFCustomEventCallback callback) {
        this.scopedEventCallback = true;
        this.eventCallback = callback;
    }

    /** @return the fragment hosting this document view, or null when hosted elsewhere. */
    @Nullable
    public CPDFDocumentFragment getOwner() {
        return owner != null ? owner.get() : null;
    }

    /** Sets the hosting fragment; it is held weakly. */
    public void setOwner(@Nullable CPDFDocumentFragment fragment) {
        this.owner = fragment != null ? new WeakReference<>(fragment) : null;
    }

    /** @return the text typed into the replace field of this document view's search bar. */
    @NonNull
    public String getSearchReplaceText() {
        return searchReplaceText;
    }

    /** Sets the replace text; null is stored as an empty string. */
    public void setSearchReplaceText(@Nullable String text) {
        this.searchReplaceText = text != null ? text : "";
    }

    /** Drops the event receiver and the fragment reference when the document view closes. */
    public void release() {
        eventCallback = null;
        owner = null;
    }
}
