package com.pk.smartbooking;

import android.accessibilityservice.AccessibilityService;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import java.util.List;

public class AutoFillService extends AccessibilityService {

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event == null) return;

        if (event.getEventType() == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED ||
            event.getEventType() == AccessibilityEvent.TYPE_VIEW_FOCUSED) {

            AccessibilityNodeInfo root = getRootInActiveWindow();
            if (root == null) return;

            SharedPreferences prefs = getSharedPreferences("PKData", Context.MODE_PRIVATE);
            String userId = prefs.getString("userId", "");
            String password = prefs.getString("password", "");
            String from = prefs.getString("from", "");
            String to = prefs.getString("to", "");
            String trainNo = prefs.getString("trainNo", "");
            String name1 = prefs.getString("name1", "");
            String age1 = prefs.getString("age1", "");
            String gender1 = prefs.getString("gender1", "");
            String name2 = prefs.getString("name2", "");
            String age2 = prefs.getString("age2", "");
            String gender2 = prefs.getString("gender2", "");

            List<AccessibilityNodeInfo> editBoxes = root.findAccessibilityNodeInfosByViewId("android:id/edit");

            if (editBoxes != null && !editBoxes.isEmpty()) {
                for (AccessibilityNodeInfo box : editBoxes) {
                    CharSequence hint = box.getHintText();
                    if (hint == null) continue;
                    String h = hint.toString().toLowerCase();

                    // Login fields
                    if (h.contains("user") || h.contains("login")) {
                        fillField(box, userId);
                    } else if (h.contains("password")) {
                        fillField(box, password);
                    }
                    // Journey fields
                    else if (h.contains("from") || h.contains("source")) {
                        fillField(box, from);
                    } else if (h.contains("to") || h.contains("destination")) {
                        fillField(box, to);
                    } else if (h.contains("date")) {
                        fillField(box, prefs.getString("date", ""));
                    } else if (h.contains("train")) {
                        fillField(box, trainNo);
                    }
                    // Passenger fields
                    else if (h.contains("name")) {
                        fillField(box, name1); // Pehla naam
                    } else if (h.contains("age")) {
                        fillField(box, age1);
                    } else if (h.contains("gender")) {
                        fillField(box, gender1);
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
