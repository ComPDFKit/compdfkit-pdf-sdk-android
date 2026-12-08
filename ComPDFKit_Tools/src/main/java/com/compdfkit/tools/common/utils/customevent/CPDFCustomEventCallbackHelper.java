/**
 * Copyright © 2014-2026 PDF Technologies, Inc. All Rights Reserved.
 * <p>
 * THIS SOURCE CODE AND ANY ACCOMPANYING DOCUMENTATION ARE PROTECTED BY INTERNATIONAL COPYRIGHT LAW
 * AND MAY NOT BE RESOLD OR REDISTRIBUTED. USAGE IS BOUND TO THE ComPDFKit LICENSE AGREEMENT.
 * UNAUTHORIZED REPRODUCTION OR DISTRIBUTION IS SUBJECT TO CIVIL AND CRIMINAL PENALTIES.
 * This notice may not be removed from this file.
 */
package com.compdfkit.tools.common.utils.customevent;

import android.view.View;

import androidx.annotation.Nullable;

import com.compdfkit.tools.common.interfaces.CPDFCustomEventCallback;
import com.compdfkit.tools.common.pdf.CPDFInstanceContext;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class CPDFCustomEventCallbackHelper {

    private static CPDFCustomEventCallbackHelper instance;

    private final List<CPDFCustomEventCallback> callbacks = new ArrayList<>();

    private CPDFCustomEventCallbackHelper() {}

    public static synchronized CPDFCustomEventCallbackHelper getInstance() {
        if (instance == null) {
            instance = new CPDFCustomEventCallbackHelper();
        }
        return instance;
    }

    public void notifyClick(String identifier) {
        notifyClick(identifier, new HashMap<>());
    }

    public void notifyClick(String identifier, java.util.Map<String, Object> extraMap) {
        // Defensive copy to avoid NPE / UnsupportedOperationException on null or immutable maps without mutating caller input.
        java.util.Map<String, Object> payload = extraMap == null ? new HashMap<>() : new HashMap<>(extraMap);
        payload.put(CPDFCustomEventField.IDENTIFIER, identifier);
        for (CPDFCustomEventCallback callback : new ArrayList<>(callbacks)) {
            callback.click(payload);
        }
    }

    public void notifyClick(String identifier, String key, Object value) {
        java.util.Map<String, Object> extraMap = new java.util.HashMap<>();
        extraMap.put(CPDFCustomEventField.IDENTIFIER, identifier);
        extraMap.put(key, value);
        for (CPDFCustomEventCallback callback : new ArrayList<>(callbacks)) {
            callback.click(extraMap);
        }
    }

    /**
     * Notifies the receiver of the document view that owns {@code source}: its own callback when
     * one was set with {@code CPDFViewCtrl#setCustomEventCallback}, otherwise the global callbacks.
     */
    public void notifyClick(@Nullable View source, String identifier, java.util.Map<String, Object> extraMap) {
        CPDFInstanceContext context = CPDFInstanceContext.get(source);
        if (context != null && context.hasScopedEventCallback()) {
            CPDFCustomEventCallback callback = context.getEventCallback();
            if (callback != null) {
                java.util.Map<String, Object> payload = extraMap == null ? new HashMap<>() : new HashMap<>(extraMap);
                payload.put(CPDFCustomEventField.IDENTIFIER, identifier);
                callback.click(payload);
            }
            return;
        }
        notifyClick(identifier, extraMap);
    }

    public void addCustomEventCallback(CPDFCustomEventCallback callback) {
        if (callback != null && !callbacks.contains(callback)) {
            callbacks.add(callback);
        }
    }

    public void removeCustomEventCallback(CPDFCustomEventCallback callback) {
        callbacks.remove(callback);
    }

    public void clear() {
        callbacks.clear();
    }
}
