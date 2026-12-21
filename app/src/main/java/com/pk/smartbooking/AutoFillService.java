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

        // Sirf window change ya focus par chalayein
        if (event.getEventType() != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED &&
            event.getEventType() != AccessibilityEvent.TYPE_VIEW_FOCUSED) {
            return;
        }

        long now = System.currentTimeMillis();
        if (now - lastRun < 1500) return; // 1.5 sec gap taaki baar-baar na chale
        lastRun = now;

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

        // Saare EditText boxes dhoondhein (ID chahe kuch bhi ho)
        List<AccessibilityNodeInfo> editBoxes = root.findAccessibilityNodeInfosByViewId("android:id/edit");

        if (editBoxes != null && !editBoxes.isEmpty()) {
            int boxIndex = 0;
            for (AccessibilityNodeInfo box : editBoxes) {
                CharSequence hint = box.getHintText();
                String hintStr = hint != null ? hint.toString().toLowerCase() : "";
                String idStr = box.getViewIdResourceName() != null ? box.getViewIdResourceName().toLowerCase() : "";

                // Debug toast (sirf pehli baar)
                if (boxIndex == 0) {
                    Toast.makeText(this, "Box mila: Hint=" + hintStr + " ID=" + idStr, Toast.LENGTH_SHORT).show();
                }

                // Login fields
                if (hintStr.contains("user") || idStr.contains("user") || hintStr.contains("login")) {
                    fillField(box, userId);
                } else if (hintStr.contains("password") || idStr.contains("pass")) {
                    fillField(box, password);
                }
                // Station fields
                else if (hintStr.contains("from") || idStr.contains("from")) {
                    fillField(box, from);
                } else if (hintStr.contains("to") || idStr.contains("to")) {
                    fillField(box, to);
                }
                // Passenger fields
                else if (hintStr.contains("name") || idStr.contains("name")) {
                    fillField(box, name1);
                } else if (hintStr.contains("age") || idStr.contains("age")) {
                    fillField(box, age1);
                } else if (hintStr.contains("gender") || idStr.contains("gender")) {
                    fillField(box, gender1);
                }
                // Fallback: Agar pehla box hai aur login page lag raha hai
                else if (boxIndex == 0 && !userId.isEmpty()) {
                    fillField(box, userId);
                } else if (boxIndex == 1 && !password.isEmpty()) {
                    fillField(box, password);
                }

                boxIndex++;
            }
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
