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

    private long lastRun = 0;

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event == null) return;

        if (event.getEventType() != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED &&
            event.getEventType() != AccessibilityEvent.TYPE_VIEW_FOCUSED) {
            return;
        }

        long now = System.currentTimeMillis();
        if (now - lastRun < 2000) return;
        lastRun = now;

        AccessibilityNodeInfo root = getRootInActiveWindow();
        if (root == null) return;

        CharSequence pkg = event.getPackageName();
        if (pkg == null) return;
        String packageName = pkg.toString();
        if (!packageName.contains("cris") &&
            !packageName.contains("irctc") &&
            !packageName.contains("chrome") &&
            !packageName.contains("microsoft") &&
            !packageName.contains("brave")) {
            return;
        }

        SharedPreferences prefs = getSharedPreferences("PKData", Context.MODE_PRIVATE);
        String userId = prefs.getString("userId", "");
        String password = prefs.getString("password", "");
        String mpin = prefs.getString("mpin", "");
        String from = prefs.getString("from", "");
        String to = prefs.getString("to", "");
        String name1 = prefs.getString("name1", "");
        String age1 = prefs.getString("age1", "");
        String gender1 = prefs.getString("gender1", "");

        List<AccessibilityNodeInfo> editBoxes = root.findAccessibilityNodeInfosByViewId("android:id/edit");

        if (editBoxes != null && !editBoxes.isEmpty()) {
            Toast.makeText(this, "EditBoxes mile: " + editBoxes.size(), Toast.LENGTH_SHORT).show();

            for (int i = 0; i < editBoxes.size(); i++) {
                AccessibilityNodeInfo box = editBoxes.get(i);
                CharSequence hint = box.getHintText();
                String h = hint != null ? hint.toString().toLowerCase() : "";
                String id = box.getViewIdResourceName() != null ? box.getViewIdResourceName().toLowerCase() : "";

                if (h.contains("user") || id.contains("user") || h.contains("login")) {
                    fillField(box, userId);
                } else if (h.contains("mpin") || h.contains("pin") || id.contains("mpin") || id.contains("pin")) {
                    fillField(box, mpin);
                } else if (h.contains("password") || id.contains("pass")) {
                    fillField(box, password);
                } else if (h.contains("from") || id.contains("from")) {
                    fillField(box, from);
                } else if (h.contains("to") || id.contains("to")) {
                    fillField(box, to);
                } else if (h.contains("name") || id.contains("name")) {
                    fillField(box, name1);
                } else if (h.contains("age") || id.contains("age")) {
                    fillField(box, age1);
                } else if (h.contains("gender") || id.contains("gender")) {
                    fillField(box, gender1);
                } else if (i == 0 && !userId.isEmpty()) {
                    fillField(box, userId);
                } else if (i == 1 && !mpin.isEmpty()) {
                    fillField(box, mpin);
                } else if (i == 1 && !password.isEmpty()) {
                    fillField(box, password);
                }
            }
        } else {
            Toast.makeText(this, "Koi edit box nahi mila", Toast.LENGTH_SHORT).show();
        }
    }

    private void fillField(AccessibilityNodeInfo node, String value) {
        if (node == null || value == null || value.isEmpty()) return;
        Bundle args = new Bundle();
        args.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, value);
        node.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, args);
    }

    @Override
    public void onInterrupt() {}
}
