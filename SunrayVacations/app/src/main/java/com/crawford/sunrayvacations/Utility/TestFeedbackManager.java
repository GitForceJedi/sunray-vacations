package com.crawford.sunrayvacations.Utility;

public class TestFeedbackManager {
    private static String lastToast;

    public static void setToast(String message) {
        lastToast = message;
    }

    public static String getLastToast() {
        return lastToast;
    }

    public static void clear() {
        lastToast = null;
    }
}
