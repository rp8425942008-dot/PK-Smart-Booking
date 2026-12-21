package com.pk.smartbooking;

import android.accessibilityservice.AccessibilityService;
import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import java.util.List;

public class AutoFillService extends AccessibilityService {

    private static final String TAG = "PKSmartBooking";

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event == null) return;

        if (event.getEventType() == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED ||
            event.getEventType() == AccessibilityEvent.TYPE_VIEW_FOCUSED) {

            AccessibilityNodeInfo root = getRootInActiveWindow();
            if (root == null) return;

            // Har EditText ki jankari log karein
            List<AccessibilityNodeInfo> nodes = root.findAccessibilityNodeInfosByViewId("android:id/edit");
            if (nodes != null && !nodes.isEmpty()) {
                for (int i = 0; i < nodes.size(); i++) {
                    AccessibilityNodeInfo node = nodes.get(i);
                    Log.d(TAG, "Box " + i + " | Hint: " + node.getHintText() +
                            " | Text: " + node.getText() +
                            " | ID: " + node.getViewIdResourceName());
                }

                // Saved data
                SharedPreferences prefs = getSharedPreferences("PKData", Context.MODE_PRIVATE);
                String name = prefs.getString("name", "");
                String age = prefs.getString("age", "");

                if (!name.isEmpty() && nodes.size() >= 1) {
                    fillField(nodes.get(0), name);
                }
                if (!age.isEmpty() && nodes.size() >= 2) {
                    fillField(nodes.get(1), age);
                }
            }
        }
    }

    private void fillField(AccessibilityNodeInfo node, String value) {
        if (node == null || value.isEmpty()) return;
        android.os.Bundle args = new android.os.Bundle();
        args.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, value);
        node.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, args);
    }

    @Override
    public void onInterrupt() {}
}
