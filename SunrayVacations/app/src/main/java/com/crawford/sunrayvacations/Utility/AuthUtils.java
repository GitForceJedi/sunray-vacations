package com.crawford.sunrayvacations.Utility;

public class AuthUtils {

    public static boolean isValidEmail(String email) {
        String emailRegex = "^[\\w-\\.+]+@([\\w-]+\\.)+[\\w-]{2,4}$";
        return email != null && email.matches(emailRegex);
    }

    public static boolean isValidPassword(String password) {
        String passwordRegex = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@#$%^&+=!]).{8,}$";
        return password != null && password.matches(passwordRegex);
    }

    public static boolean isValidUsername(String username) {
        return username != null && username.length() >= 4;
    }
}
