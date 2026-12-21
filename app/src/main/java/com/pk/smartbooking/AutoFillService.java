package com.pk.smartbooking;

import android.accessibilityservice.AccessibilityService;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.Toast;
import java.util.List;

public class AutoFillService extends AccessibilityService {

    private long lastToastTime = 0;

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event == null) return;

        if (event.getEventType() == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED ||
            event.getEventType() == AccessibilityEvent.TYPE_VIEW_FOCUSED) {

            AccessibilityNodeInfo root = getRootInActiveWindow();
            if (root == null) return;

            // Sirf IRCTC app ya browser ke liye check karein
            CharSequence pkg = event.getPackageName();
            if (pkg == null) return;
            String packageName = pkg.toString();

            if (!packageName.contains("cris") && 
                !packageName.contains("irctc") && 
                !packageName.contains("chrome") && 
                !packageName.contains("microsoft")) {
                return;
            }

            SharedPreferences prefs = getSharedPreferences("PKData", Context.MODE_PRIVATE);
            String userId = prefs.getString("userId", "");
            String password = prefs.getString("password", "");
            String name1 = prefs.getString("name1", "");
            String age1 = prefs.getString("age1", "");

            // Saare edit boxes dhoondhein
            List<AccessibilityNodeInfo> editBoxes = root.findAccessibilityNodeInfosByViewId("android:id/edit");

            if (editBoxes != null && !editBoxes.isEmpty()) {
                for (AccessibilityNodeInfo box : editBoxes) {
                    CharSequence hint = box.getHintText();
                    String id = box.getViewIdResourceName();

                    // Debug: Screen par dikhayein ki kaunsa box mila (5 second mein ek baar)
                    long now = System.currentTimeMillis();
                    if (now - lastToastTime > 5000) {
                        String debugMsg = "Box mila! Hint: " + hint + " | ID: " + id;
                        Toast.makeText(this, debugMsg, Toast.LENGTH_LONG).show();
                        lastToastTime = now;
                    }

                    if (hint == null) continue;
                    String h = hint.toString().toLowerCase();

                    if (h.contains("user") || h.contains("login")) {
                        fillField(box, userId);
                    } else if (h.contains("password")) {
                        fillField(box, password);
                    } else if (h.contains("name")) {
                        fillField(box, name1);
                    } else if (h.contains("age")) {
                        fillField(box, age1);
                    }
                }
            }
        }
    }

    private void fillField(AccessibilityNodeInfo node, String value) {
        if (node == null || value.isEmpty()) return;
        Bundle args = new Bundle();
        args.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, value);
        node.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, args);
    }

    @Override
    public void onInterrupt() {}
}
