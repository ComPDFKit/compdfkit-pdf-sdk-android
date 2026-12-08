/**
 * Copyright © 2014-2026 PDF Technologies, Inc. All Rights Reserved.
 * <p>
 * THIS SOURCE CODE AND ANY ACCOMPANYING DOCUMENTATION ARE PROTECTED BY INTERNATIONAL COPYRIGHT LAW
 * AND MAY NOT BE RESOLD OR REDISTRIBUTED. USAGE IS BOUND TO THE ComPDFKit LICENSE AGREEMENT.
 * UNAUTHORIZED REPRODUCTION OR DISTRIBUTION IS SUBJECT TO CIVIL AND CRIMINAL PENALTIES.
 * This notice may not be removed from this file.
 */

package com.compdfkit.tools.common.contextmenu.impl;


import android.view.View;

import com.compdfkit.tools.R;
import com.compdfkit.tools.common.contextmenu.CPDFContextMenuHelper;
import com.compdfkit.tools.common.contextmenu.interfaces.ContextMenuFreeTextProvider;
import com.compdfkit.tools.common.contextmenu.provider.ContextMenuView;
import com.compdfkit.tools.common.pdf.CPDFApplyConfigUtil;
import com.compdfkit.tools.common.pdf.config.ContextMenuConfig;
import com.compdfkit.tools.common.utils.customevent.CPDFCustomEventCallbackHelper;
import com.compdfkit.tools.common.utils.annotation.CPDFAnnotationManager;
import com.compdfkit.tools.common.utils.customevent.CPDFCustomEventField;
import com.compdfkit.tools.common.utils.customevent.CPDFCustomEventType;
import com.compdfkit.tools.common.utils.viewutils.CViewUtils;
import com.compdfkit.tools.common.views.pdfproperties.pdfstyle.CAnnotStyle;
import com.compdfkit.tools.common.views.pdfproperties.pdfstyle.CStyleDialogFragment;
import com.compdfkit.tools.common.views.pdfproperties.pdfstyle.CStyleType;
import com.compdfkit.tools.common.views.pdfproperties.pdfstyle.manager.CStyleManager;
import com.compdfkit.ui.contextmenu.IContextMenuShowListener;
import com.compdfkit.ui.proxy.CPDFFreetextAnnotImpl;
import com.compdfkit.ui.reader.CPDFPageView;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CFreeTextContextMenuView implements ContextMenuFreeTextProvider {

    @Override
    public View createFreeTextContentView(CPDFContextMenuHelper helper, CPDFPageView pageView, CPDFFreetextAnnotImpl freetextAnnotImpl, IContextMenuShowListener.ContextMenuType contextMenuType) {
        if (contextMenuType == IContextMenuShowListener.ContextMenuType.Edit) {

            ContextMenuView menuView = new ContextMenuView(pageView);

            Map<String, List<ContextMenuConfig.ContextMenuActionItem>> annotationModeConfig = CPDFApplyConfigUtil.getInstance().getAnnotationModeContextMenuConfig(helper.getReaderView());
            List<ContextMenuConfig.ContextMenuActionItem> freeTextContent = annotationModeConfig.get("freeTextContent");

            if (freeTextContent == null) {
                return menuView;
            }

            for (ContextMenuConfig.ContextMenuActionItem contextMenuActionItem : freeTextContent) {
                switch (contextMenuActionItem.key) {
                    case "properties":
                        menuView.addItem(contextMenuActionItem, R.string.tools_context_menu_properties, v -> {
                            CStyleManager styleManager = new CStyleManager(freetextAnnotImpl, pageView);
                            CAnnotStyle annotStyle = styleManager.getStyle(CStyleType.ANNOT_FREETEXT);
                            CStyleDialogFragment styleDialogFragment = CStyleDialogFragment.newInstance(annotStyle);
                            styleManager.setAnnotStyleFragmentListener(styleDialogFragment);
                            styleManager.setDialogHeightCallback(styleDialogFragment, helper.getReaderView());
                            if (helper.getFragmentManager() != null) {
                                CViewUtils.bindToolsTheme(styleDialogFragment, helper.getReaderView());
                                styleDialogFragment.show(helper.getFragmentManager(), "styleEditDialog");
                            }
                            helper.dismissContextMenu();
                        });
                        break;
                    case "edit":
                        menuView.addItem(contextMenuActionItem, R.string.tools_edit, v -> {
                            pageView.createInputBox(freetextAnnotImpl, IContextMenuShowListener.ContextMenuType.FreeTextEdit);
                            helper.dismissContextMenu();
                        });
                        break;
                    case "reply":
                        menuView.addItem(contextMenuActionItem, R.string.tools_reply, v -> {
                            new CPDFAnnotationManager().showAddReplyDialog(pageView, freetextAnnotImpl, helper, true);
                            helper.dismissContextMenu();
                        });
                        break;
                    case "viewReply":
                        menuView.addItem(contextMenuActionItem, R.string.tools_view_reply, v -> {
                            new CPDFAnnotationManager().showReplyDetailsDialog(pageView, freetextAnnotImpl, helper);
                            helper.dismissContextMenu();
                        });
                        break;
                    case "delete":
                        menuView.addItem(contextMenuActionItem, R.string.tools_delete, v -> {
                            pageView.deleteAnnotation(freetextAnnotImpl);
                            helper.dismissContextMenu();
                        });
                        break;
                    case "custom":
                        menuView.addItem(contextMenuActionItem, v -> {
                            Map<String, Object> extraMap = new HashMap<>();
                            extraMap.put(CPDFCustomEventField.CUSTOM_EVENT_TYPE,
                                CPDFCustomEventType.CONTEXT_MENU_ITEM_TAPPED);
                            extraMap.put(CPDFCustomEventField.ANNOTATION, freetextAnnotImpl.onGetAnnotation());
                            CPDFCustomEventCallbackHelper.getInstance().notifyClick(helper.getReaderView(), contextMenuActionItem.identifier, extraMap);
                            helper.dismissContextMenu();
                        });
                        break;
                }
            }
            return menuView;
        } else {
            return null;
        }
    }
}
