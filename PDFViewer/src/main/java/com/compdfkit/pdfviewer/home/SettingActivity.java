/**
 * Copyright © 2014-2026 PDF Technologies, Inc. All Rights Reserved.
 * <p>
 * THIS SOURCE CODE AND ANY ACCOMPANYING DOCUMENTATION ARE PROTECTED BY INTERNATIONAL COPYRIGHT LAW
 * AND MAY NOT BE RESOLD OR REDISTRIBUTED. USAGE IS BOUND TO THE ComPDFKit LICENSE AGREEMENT.
 * UNAUTHORIZED REPRODUCTION OR DISTRIBUTION IS SUBJECT TO CIVIL AND CRIMINAL PENALTIES.
 * This notice may not be removed from this file.
 */

package com.compdfkit.pdfviewer.home;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.compdfkit.core.document.CPDFSdk;
import com.compdfkit.pdfviewer.R;
import com.compdfkit.pdfviewer.databinding.ActivitySettingBinding;
import com.compdfkit.pdfviewer.home.datas.SettingDatas;
import com.compdfkit.tools.common.utils.CUriUtil;
import com.compdfkit.ui.utils.CPDFCommomUtils;



public class SettingActivity extends AppCompatActivity implements View.OnClickListener {

    private static final long AUTHOR_SAVE_DEBOUNCE_MS = 300L;

    private ActivitySettingBinding binding;
    private final Handler debounceHandler = new Handler(Looper.getMainLooper());
    private Runnable pendingAnnotationAuthorSave;
    private Runnable pendingDocumentAuthorSave;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySettingBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.tvVersionValue.setText("V" + CPDFSdk.getSDKVersion());
        binding.clVersion.setOnClickListener(this);
        binding.tvCompdfWebsite.setOnClickListener(this);
        binding.tvAboutUs.setOnClickListener(this);
        binding.tvTechnicalSupport.setOnClickListener(this);
        binding.tvContactSales.setOnClickListener(this);
        binding.tvSupportEmail.setOnClickListener(this);
        binding.tvPrivacyPolicy.setOnClickListener(this);
        binding.tvTermsOfService.setOnClickListener(this);
        binding.toolBar.setBackBtnClickListener(this);

        binding.swHighlightLink.setChecked(SettingDatas.isHighlightLink(this));
        binding.swHighlightForm.setChecked(SettingDatas.isHighlightForm(this));
        binding.swFileSaveExtraSubset.setChecked(SettingDatas.isExtraFontSet(this));
        binding.etDocumentAuthor.setText(SettingDatas.getDocumentAuthor(this));
        binding.etAnnotationAuthor.setText(SettingDatas.getAnnotationAuthor(this));

        binding.swHighlightForm.setListener((buttonView, isChecked) -> {
            SettingDatas.setHighlightForm(this, isChecked);
        });
        binding.swHighlightLink.setListener((buttonView, isChecked) -> {
            SettingDatas.setHighlightLink(this, isChecked);
        });
        binding.swFileSaveExtraSubset.setListener((buttonView, isChecked) -> {
            SettingDatas.setFileSaveExtraFontSet(this, isChecked);
        });

        binding.etAnnotationAuthor.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (pendingAnnotationAuthorSave != null) {
                    debounceHandler.removeCallbacks(pendingAnnotationAuthorSave);
                }
                final String value = s != null ? s.toString().trim() : "";
                pendingAnnotationAuthorSave = () -> SettingDatas.setAnnotationAuthor(getApplicationContext(), value);
                debounceHandler.postDelayed(pendingAnnotationAuthorSave, AUTHOR_SAVE_DEBOUNCE_MS);
            }
        });
        binding.etDocumentAuthor.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (pendingDocumentAuthorSave != null) {
                    debounceHandler.removeCallbacks(pendingDocumentAuthorSave);
                }
                final String value = s != null ? s.toString().trim() : "";
                pendingDocumentAuthorSave = () -> SettingDatas.setDocumentAuthor(getApplicationContext(), value);
                debounceHandler.postDelayed(pendingDocumentAuthorSave, AUTHOR_SAVE_DEBOUNCE_MS);
            }
        });
    }

    @Override
    protected void onDestroy() {
        if (pendingAnnotationAuthorSave != null) {
            debounceHandler.removeCallbacks(pendingAnnotationAuthorSave);
            pendingAnnotationAuthorSave.run();
            pendingAnnotationAuthorSave = null;
        }
        if (pendingDocumentAuthorSave != null) {
            debounceHandler.removeCallbacks(pendingDocumentAuthorSave);
            pendingDocumentAuthorSave.run();
            pendingDocumentAuthorSave = null;
        }
        super.onDestroy();
    }

    @Override
    public void onClick(View v) {
        if (v.getId() == R.id.cl_version) {
            ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (clipboard != null) {
                clipboard.setPrimaryClip(ClipData.newPlainText("SDK Version", binding.tvVersionValue.getText()));
                v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                Toast.makeText(this, R.string.viewer_version_copied, Toast.LENGTH_SHORT).show();
            }
        } else if (v.getId() == R.id.tv_compdf_website) {
            CPDFCommomUtils.gotoWebsite(this, getString(R.string.tools_compdf_website), null);
        } else if (v.getId() == R.id.tv_about_us) {
            CPDFCommomUtils.gotoWebsite(this, getString(R.string.tools_about_compdfkit_url), null);
        } else if (v.getId() == R.id.tv_technical_support) {
            CPDFCommomUtils.gotoWebsite(this, getString(R.string.tools_technical_support_url), null);
        } else if (v.getId() == R.id.tv_contact_sales) {
            CPDFCommomUtils.gotoWebsite(this, getString(R.string.tools_contact_sales_url), null);
        } else if (v.getId() == R.id.tv_support_email) {
            CUriUtil.sendEmail(this, getString(R.string.tools_compdf_email), getString(R.string.tools_email_technical_support_title));
        } else if (v.getId() == R.id.tv_privacy_policy) {
            CPDFCommomUtils.gotoWebsite(this, getString(R.string.tools_privacy_policy_url), null);
        } else if (v.getId() == R.id.tv_terms_of_service) {
            CPDFCommomUtils.gotoWebsite(this, getString(R.string.tools_terms_of_service_url), null);
       } else if (v.getId() == binding.toolBar.getIvToolBarBackBtn().getId()) {
            getOnBackPressedDispatcher().onBackPressed();
       }
    }
}

