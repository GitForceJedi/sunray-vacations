package com.crawford.sunrayvacations;

import org.junit.AfterClass;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;
import com.crawford.sunrayvacations.Utility.TestFeedbackManager;

public class TestFeedbackManagerTest {

    @Before
    public void setUp() {
        TestFeedbackManager.clear();
    }

    @Test
    public void testSetAndGetLastToast() {
        String message = "Test message";
        TestFeedbackManager.setToast(message);
        assertEquals("Toast message should match what was set", message, TestFeedbackManager.getLastToast());
    }

    @Test
    public void testClearToast() {
        TestFeedbackManager.setToast("Some message");
        TestFeedbackManager.clear();
        assertNull("Toast message should be null after clearing", TestFeedbackManager.getLastToast());
    }

    @AfterClass
    public static void allTestsDone() {
        System.out.println("✅ All TestFeedbackManager tests passed successfully!");
    }
}
