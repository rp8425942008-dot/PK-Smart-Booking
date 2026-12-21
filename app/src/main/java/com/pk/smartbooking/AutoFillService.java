package com.pk.smartbooking;

import android.accessibilityservice.AccessibilityService;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.List;

public class AutoFillService extends AccessibilityService {

    private long lastRun = 0;

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event == null) return;

        if (event.getEventType() != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED &&
            event.getEventType() != AccessibilityEvent.TYPE_VIEW_FOCUSED &&
            event.getEventType() != AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED) {
            return;
        }

        long now = System.currentTimeMillis();
        if (now - lastRun < 2000) return;
        lastRun = now;

        AccessibilityNodeInfo root = getRootInActiveWindow();
        if (root == null) return;

        CharSequence pkg = event.getPackageName();
        if (pkg == null) return;
        String packageName = pkg.toString().toLowerCase();

        // Sirf browser apps ke liye
        if (!packageName.contains("chrome") &&
            !packageName.contains("microsoft") &&
            !packageName.contains("brave") &&
            !packageName.contains("browser")) {
            return;
        }

        SharedPreferences prefs = getSharedPreferences("PKData", Context.MODE_PRIVATE);
        String userId = prefs.getString("userId", "");
        String password = prefs.getString("password", "");
        String mpin = prefs.getString("mpin", "");
        String name1 = prefs.getString("name1", "");
        String age1 = prefs.getString("age1", "");
        String gender1 = prefs.getString("gender1", "");

        // Browser mein saare editable boxes dhoondhein
        List<AccessibilityNodeInfo> editBoxes = findAllEditTexts(root);
        if (editBoxes != null && !editBoxes.isEmpty()) {
            Toast.makeText(this, "Browser mein boxes mile: " + editBoxes.size(), Toast.LENGTH_SHORT).show();

            for (int i = 0; i < editBoxes.size(); i++) {
                AccessibilityNodeInfo box = editBoxes.get(i);
                CharSequence hint = box.getHintText();
                CharSequence text = box.getText();
                String h = hint != null ? hint.toString().toLowerCase() : "";
                String t = text != null ? text.toString().toLowerCase() : "";
                String id = box.getViewIdResourceName() != null ? box.getViewIdResourceName().toLowerCase() : "";

                // User ID / Username
                if (h.contains("user") || h.contains("login") || id.contains("user") || t.contains("user name")) {
                    fillField(box, userId);
                }
                // MPIN / Password
                else if (h.contains("mpin") || h.contains("pin") || h.contains("pass") || id.contains("pass") || t.contains("password")) {
                    if (!mpin.isEmpty() && mpin.length() == 4) {
                        fillField(box, mpin);
                    } else if (!password.isEmpty()) {
                        fillField(box, password);
                    }
                }
                // Naam
                else if (h.contains("name") || id.contains("name")) {
                    fillField(box, name1);
                }
                // Umar
                else if (h.contains("age") || id.contains("age")) {
                    fillField(box, age1);
                }
                // Gender
                else if (h.contains("gender") || id.contains("gender") || h.contains("male") || h.contains("female")) {
                    fillField(box, gender1);
                }
            }
        }
    }

    // Recursive function jo saare EditText boxes dhoondhta hai
    private List<AccessibilityNodeInfo> findAllEditTexts(AccessibilityNodeInfo root) {
        List<AccessibilityNodeInfo> result = new ArrayList<>();
        if (root == null) return result;

        CharSequence className = root.getClassName();
        if (className != null) {
            String cls = className.toString().toLowerCase();
            if (cls.contains("edittext") || cls.contains("textinput")) {
                if (root.isEditable()) {
                    result.add(root);
                }
            }
        }

        int childCount = root.getChildCount();
        for (int i = 0; i < childCount; i++) {
            AccessibilityNodeInfo child = root.getChild(i);
            if (child != null) {
                result.addAll(findAllEditTexts(child));
            }
        }
        return result;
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
