package com.pk.smartbooking;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.AccessibilityServiceInfo;
import android.content.Context;
import android.content.SharedPreferences;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import java.util.List;

public class AutoFillService extends AccessibilityService {

    @Override
    public void onServiceConnected() {
        super.onServiceConnected();
        // Service connect hone par notification/status set karein
        AccessibilityServiceInfo info = getServiceInfo();
        if (info != null) {
            info.eventTypes = AccessibilityEvent.TYPES_ALL_MASK;
            info.feedbackType = AccessibilityServiceInfo.FEEDBACK_GENERIC;
            info.flags |= AccessibilityServiceInfo.FLAG_REPORT_VIEW_IDS;
            setServiceInfo(info);
        }
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event == null) return;

        // Jab screen par koi text box focus ho ya window change ho
        if (event.getEventType() == AccessibilityEvent.TYPE_VIEW_FOCUSED ||
            event.getEventType() == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {

            AccessibilityNodeInfo root = getRootInActiveWindow();
            if (root == null) return;

            // Saved data nikalein
            SharedPreferences prefs = getSharedPreferences("PKData", Context.MODE_PRIVATE);
            String savedName = prefs.getString("name", "");
            String savedAge = prefs.getString("age", "");

            // Agar data khali hai toh kuch na karein
            if (savedName.isEmpty()) return;

            // Input fields dhoondhein aur fill karein
            autoFillFields(root, savedName, savedAge);
        }
    }

    private void autoFillFields(AccessibilityNodeInfo root, String name, String age) {
        List<AccessibilityNodeInfo> editTexts = root.findAccessibilityNodeInfosByViewId("android:id/edit");
        
        if (editTexts != null && !editTexts.isEmpty()) {
            // Pehla box Name, doosra Age (aapke app ka logic)
            if (editTexts.size() >= 1) {
                fillField(editTexts.get(0), name);
            }
            if (editTexts.size() >= 2) {
                fillField(editTexts.get(1), age);
            }
        }
    }

    private void fillField(AccessibilityNodeInfo node, String value) {
        if (node == null || value.isEmpty()) return;
        
        // Text daalne ke liye ACTION_SET_TEXT action use karein
        android.os.Bundle arguments = new android.os.Bundle();
        arguments.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, value);
        node.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, arguments);
    }

    @Override
    public void onInterrupt() {
        // Kuch nahi
    }
}
