package com.pk.smartbooking;

import android.accessibilityservice.AccessibilityService;
import android.view.accessibility.AccessibilityEvent;

public class AutoFillService extends AccessibilityService {
    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        // Auto-fill logic baad mein jodenge
    }

    @Override
    public void onInterrupt() {
    }
}
