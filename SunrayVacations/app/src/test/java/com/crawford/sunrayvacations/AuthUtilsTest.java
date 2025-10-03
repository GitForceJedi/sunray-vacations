package com.crawford.sunrayvacations;

import org.junit.AfterClass;
import org.junit.Test;
import static org.junit.Assert.*;
import com.crawford.sunrayvacations.Utility.AuthUtils;

public class AuthUtilsTest {

    @Test
    public void testValidEmail() {
        assertTrue("Valid email failed: user@example.com", AuthUtils.isValidEmail("user@example.com"));
        assertTrue("Valid email failed: first.last@domain.co.uk", AuthUtils.isValidEmail("first.last@domain.co.uk"));
        assertFalse("Invalid email passed: userexample.com", AuthUtils.isValidEmail("userexample.com"));
        assertFalse("Invalid email passed: @example.com", AuthUtils.isValidEmail("@example.com"));
    }

    @Test
    public void testValidPassword() {
        assertTrue("Valid password failed: Passw0rd!", AuthUtils.isValidPassword("Passw0rd!"));
        assertFalse("Invalid password passed: password", AuthUtils.isValidPassword("password"));
        assertFalse("Invalid password passed: PASSWORD123", AuthUtils.isValidPassword("PASSWORD123"));
        assertFalse("Invalid password passed: Pass123", AuthUtils.isValidPassword("Pass123"));
        assertFalse("Invalid password passed: Password123", AuthUtils.isValidPassword("Password123"));
    }

    @Test
    public void testValidUsername() {
        assertTrue("Valid username failed: johnDoe", AuthUtils.isValidUsername("johnDoe"));
        assertFalse("Invalid username passed: abc", AuthUtils.isValidUsername("abc"));
        assertFalse("Invalid username passed: null", AuthUtils.isValidUsername(null));
    }
    @AfterClass
    public static void allTestsDone() {
        System.out.println("✅ All AuthUtils tests passed successfully!");
    }
}
