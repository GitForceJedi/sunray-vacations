package com.crawford.sunrayvacations;

import android.content.Context;
import android.content.Intent;
import android.widget.DatePicker;

import androidx.appcompat.widget.SearchView;
import androidx.test.core.app.ActivityScenario;
import androidx.test.espresso.Espresso;
import androidx.test.espresso.contrib.PickerActions;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import android.os.IBinder;
import android.view.WindowManager;

import androidx.test.espresso.Root;

import org.hamcrest.Description;
import org.hamcrest.Matcher;
import org.hamcrest.TypeSafeMatcher;
import com.crawford.sunrayvacations.Activities.LoginDetails;
import com.crawford.sunrayvacations.Activities.MainActivity;
import com.crawford.sunrayvacations.Activities.VacationList;
import androidx.test.uiautomator.UiDevice;
import androidx.test.uiautomator.UiSelector;
import androidx.test.uiautomator.UiObject;

import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;
import android.os.Environment;
import java.io.File;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.Espresso.openActionBarOverflowOrOptionsMenu;
import static androidx.test.espresso.action.ViewActions.*;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.intent.Intents.*;
import static androidx.test.espresso.intent.matcher.IntentMatchers.hasAction;
import static androidx.test.espresso.matcher.ViewMatchers.*;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.allOf;
import static androidx.test.espresso.intent.matcher.IntentMatchers.hasExtra;
import static androidx.test.platform.app.InstrumentationRegistry.getInstrumentation;

import static com.crawford.sunrayvacations.Utility.TestFeedbackManager.getLastToast;

import androidx.test.platform.app.InstrumentationRegistry;


@RunWith(AndroidJUnit4.class)
public class FullAppLifecycleTest {
    @BeforeClass
    public static void grantNotificationPermission() {
        Context context = getInstrumentation().getTargetContext();
        String command = "pm grant " + context.getPackageName() + " android.permission.POST_NOTIFICATIONS";
        try {
            Runtime.getRuntime().exec(new String[]{"sh", "-c", command});
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Note: If there are problems with Main Activity & Permissions, launch directly into Login screen
    // Comment out from --- Launch to Main Activity --- to "Comment to here"
    // Un-comment the single line below --- Launch to Login Activity ---
    @Test
    public void fullLifecycleTest() throws Exception {
        // --- Launch to Main Activity ---
        // Comment from here, to disable launching Main Activity (you must enable launch dirctly into login screen, see below)
        ActivityScenario.launch(MainActivity.class);
        UiDevice device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation());

        UiObject allowButton = device.findObject(new UiSelector().text("Allow"));

        try {
            if (allowButton.exists() && allowButton.isEnabled()) {
                allowButton.click();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        onView(withId(R.id.button))
                .check(matches(isDisplayed()))
                .perform(click());
        // Comment to here

        // --- Launch to Login Activity ---

        // ActivityScenario.launch(LoginDetails.class);
        // Uncomment the above line to launch directly into login screen, If problems with Main Activity/Permissions, .

        Thread.sleep(3000);  // 1000 ms = 1 second (adjust if needed)

        onView(withId(R.id.userNameInput))
                .check(matches(isDisplayed()))
                .perform(typeText("Ken"), closeSoftKeyboard());
        onView(withId(R.id.passwordInput))
                .check(matches(isDisplayed()))
                .perform(typeText("WrongPass1!"), closeSoftKeyboard());
        onView(withId(R.id.loginButton))
                .check(matches(isDisplayed()))
                .perform(click());
        assertEquals("Username must be at least 4 characters long", getLastToast());

        Thread.sleep(2000);

        onView(withId(R.id.userNameInput))
                .check(matches(isDisplayed()))
                .perform(clearText(), closeSoftKeyboard());
        onView(withId(R.id.passwordInput))
                .check(matches(isDisplayed()))
                .perform(clearText(), closeSoftKeyboard());
        onView(withId(R.id.loginButton))
                .check(matches(isDisplayed()))
                .perform(click());
        assertEquals("Please fill in all fields", getLastToast());

        Thread.sleep(2000);

        // --- Attempt Login with Invalid Credentials, no Users established ---
        onView(withId(R.id.userNameInput))
                .check(matches(isDisplayed()))
                .perform(clearText(), closeSoftKeyboard())
                .perform(typeText("fail@example.com"), closeSoftKeyboard());
        onView(withId(R.id.passwordInput))
                .check(matches(isDisplayed()))
                .perform(clearText(), closeSoftKeyboard())
                .perform(typeText("WrongPass1!"), closeSoftKeyboard());
        onView(withId(R.id.loginButton))
                .check(matches(isDisplayed()))
                .perform(click());
        assertEquals("User not found", getLastToast());

        Thread.sleep(2000);

        // --- Go to Registration ---
        onView(withId(R.id.registerButton))
                .check(matches(isDisplayed()))
                .perform(click());

        Thread.sleep(2000);

        // --- Empty Registration ---
        onView(withId(R.id.registrationButton))
                .check(matches(isDisplayed()))
                .perform(click());
        assertEquals("Please fill in all fields", getLastToast());
        Thread.sleep(2000);

        // --- Registration with Invalid Email address ---
        onView(withId(R.id.registrationEmailInput))
                .check(matches(isDisplayed()))
                .perform(typeText("userexample.com"), closeSoftKeyboard());
        onView(withId(R.id.registrationUserInput))
                .check(matches(isDisplayed()))
                .perform(typeText("TestUser"), closeSoftKeyboard());
        onView(withId(R.id.registrationPasswordInput))
                .check(matches(isDisplayed()))
                .perform(typeText("Passw0rd!"), closeSoftKeyboard());
        onView(withId(R.id.registrationRetypeInput))
                .check(matches(isDisplayed()))
                .perform(typeText("Passw0rd!"), closeSoftKeyboard());
        onView(withId(R.id.registrationButton))
                .check(matches(isDisplayed()))
                .perform(click());
        assertEquals("Invalid email format", getLastToast());

        Thread.sleep(2000);
        // --- Registration with Too Short of Username ---
        onView(withId(R.id.registrationEmailInput))
                .check(matches(isDisplayed()))
                .perform(clearText(), closeSoftKeyboard())
                .perform(typeText("user@example.com"), closeSoftKeyboard());
        onView(withId(R.id.registrationUserInput))
                .check(matches(isDisplayed()))
                .perform(clearText(), closeSoftKeyboard())
                .perform(typeText("Tes"), closeSoftKeyboard());
        onView(withId(R.id.registrationPasswordInput))
                .check(matches(isDisplayed()))
                .perform(clearText(), closeSoftKeyboard())
                .perform(typeText("Passw0rd!"), closeSoftKeyboard());
        onView(withId(R.id.registrationRetypeInput))
                .check(matches(isDisplayed()))
                .perform(clearText(), closeSoftKeyboard())
                .perform(typeText("Passw0rd!"), closeSoftKeyboard());
        onView(withId(R.id.registrationButton))
                .check(matches(isDisplayed()))
                .perform(click());
        assertEquals("Username must be at least 4 characters long", getLastToast());
        Thread.sleep(2000);

        // --- Registration with Too Short of Password ---
        onView(withId(R.id.registrationEmailInput))
                .check(matches(isDisplayed()))
                .perform(clearText(), closeSoftKeyboard())
                .perform(typeText("user@example.com"), closeSoftKeyboard());
        onView(withId(R.id.registrationUserInput))
                .check(matches(isDisplayed()))
                .perform(clearText(), closeSoftKeyboard())
                .perform(typeText("TestUser"), closeSoftKeyboard());
        onView(withId(R.id.registrationPasswordInput))
                .check(matches(isDisplayed()))
                .perform(clearText(), closeSoftKeyboard())
                .perform(typeText("Pass"), closeSoftKeyboard());
        onView(withId(R.id.registrationRetypeInput))
                .check(matches(isDisplayed()))
                .perform(clearText(), closeSoftKeyboard())
                .perform(typeText("Pass"), closeSoftKeyboard());
        onView(withId(R.id.registrationButton))
                .check(matches(isDisplayed()))
                .perform(click());
        assertEquals("Password must be 8 characters long, contain upper/lowcase, numbers, and a special character", getLastToast());

        // --- Registration with Password mismatch ---
        onView(withId(R.id.registrationEmailInput))
                .check(matches(isDisplayed()))
                .perform(clearText(), closeSoftKeyboard())
                .perform(typeText("user@example.com"), closeSoftKeyboard());
        onView(withId(R.id.registrationUserInput))
                .check(matches(isDisplayed()))
                .perform(clearText(), closeSoftKeyboard())
                .perform(typeText("TestUser"), closeSoftKeyboard());
        onView(withId(R.id.registrationPasswordInput))
                .check(matches(isDisplayed()))
                .perform(clearText(), closeSoftKeyboard())
                .perform(typeText("Passw0rd!"), closeSoftKeyboard());
        onView(withId(R.id.registrationRetypeInput))
                .check(matches(isDisplayed()))
                .perform(clearText(), closeSoftKeyboard())
                .perform(typeText("Passw0rd#"), closeSoftKeyboard());
        onView(withId(R.id.registrationButton))
                .check(matches(isDisplayed()))
                .perform(click());
        assertEquals("Entered passwords do not match", getLastToast());

        Thread.sleep(2000);

        // --- Successful Registration ---
        onView(withId(R.id.registrationEmailInput))
                .check(matches(isDisplayed()))
                .perform(clearText(), closeSoftKeyboard())
                .perform(typeText("user@example.com"), closeSoftKeyboard());
        onView(withId(R.id.registrationUserInput))
                .check(matches(isDisplayed()))
                .perform(clearText(), closeSoftKeyboard())
                .perform(typeText("TestUser"), closeSoftKeyboard());
        onView(withId(R.id.registrationPasswordInput))
                .check(matches(isDisplayed()))
                .perform(clearText(), closeSoftKeyboard())
                .perform(typeText("Passw0rd!"), closeSoftKeyboard());
        onView(withId(R.id.registrationRetypeInput))
                .check(matches(isDisplayed()))
                .perform(clearText(), closeSoftKeyboard())
                .perform(typeText("Passw0rd!"), closeSoftKeyboard());
        onView(withId(R.id.registrationButton))
                .check(matches(isDisplayed()))
                .perform(click());
        assertEquals("User registered successfully", getLastToast());

        Thread.sleep(2000);

        // --- Login with Too Short of Password ---
        onView(withId(R.id.userNameInput))
                .check(matches(isDisplayed()))
                .perform(clearText(), closeSoftKeyboard())
                .perform(typeText("TestUser"), closeSoftKeyboard());
        onView(withId(R.id.passwordInput))
                .check(matches(isDisplayed()))
                .perform(clearText(), closeSoftKeyboard())
                .perform(typeText("WrongPas"), closeSoftKeyboard());
        onView(withId(R.id.loginButton))
                .check(matches(isDisplayed()))
                .perform(click());
        assertEquals("Password must be 8 characters long, contain upper/lowcase, numbers, and a special character", getLastToast());

        Thread.sleep(2000);

        // --- Login with Incorret Password ---
        onView(withId(R.id.userNameInput))
                .check(matches(isDisplayed()))
                .perform(clearText(), closeSoftKeyboard())
                .perform(typeText("TestUser"), closeSoftKeyboard());
        onView(withId(R.id.passwordInput))
                .check(matches(isDisplayed()))
                .perform(clearText(), closeSoftKeyboard())
                .perform(typeText("Passw0rd#"), closeSoftKeyboard());
        onView(withId(R.id.loginButton))
                .check(matches(isDisplayed()))
                .perform(click());
        assertEquals("Incorrect password", getLastToast());

        Thread.sleep(2000);

        // --- Login with Valid Credentials ---
        onView(withId(R.id.userNameInput))
                .check(matches(isDisplayed()))
                .perform(clearText(), closeSoftKeyboard());
        onView(withId(R.id.passwordInput))
                .check(matches(isDisplayed()))
                .perform(clearText(), closeSoftKeyboard());
        onView(withId(R.id.userNameInput))
                .check(matches(isDisplayed()))
                .perform(typeText("TestUser"), closeSoftKeyboard());
        onView(withId(R.id.passwordInput))
                .check(matches(isDisplayed()))
                .perform(typeText("Passw0rd!"), closeSoftKeyboard());
        onView(withId(R.id.loginButton))
                .check(matches(isDisplayed()))
                .perform(click());
        assertEquals("Login successful", getLastToast());

        Thread.sleep(2000);

        // --- ADD INCOMPLETE VACATION ---
        onView(withId(R.id.addVacationFab))
                .check(matches(isDisplayed()))
                .perform(click());
        onView(withId(R.id.vacationTitleInput))
                .check(matches(isDisplayed()))
                .perform(typeText(""), closeSoftKeyboard());
        onView(withId(R.id.vacationHotelInput))
                .check(matches(isDisplayed()))
                .perform(typeText("Maui Resort"), closeSoftKeyboard());
        onView(withId(R.id.vacationStartInput))
                .check(matches(isDisplayed()))
                .perform(click());
        onView(withClassName(equalTo(DatePicker.class.getName()))).perform(PickerActions.setDate(2025, 7, 10));
        onView(withText("OK")).perform(click());
        Thread.sleep(2000);
        onView(withId(R.id.vacationEndInput))
                .check(matches(isDisplayed()))
                .perform(click());
        onView(withClassName(equalTo(DatePicker.class.getName()))).perform(PickerActions.setDate(2025, 7, 15));
        onView(withText("OK")).perform(click());
        Thread.sleep(2000);
        onView(withId(R.id.saveVacationButton))
                .check(matches(isDisplayed()))
                .perform(click());
        assertEquals("All fields are required", getLastToast());

        Thread.sleep(2000);

        // --- ADD COMPLETE VACATION ---
        onView(withId(R.id.vacationTitleInput))
                .check(matches(isDisplayed()))
                .perform(clearText(), closeSoftKeyboard())
                .perform(typeText("Hawaii Adventure"), closeSoftKeyboard());
        onView(withId(R.id.vacationHotelInput))
                .check(matches(isDisplayed()))
                .perform(clearText(), closeSoftKeyboard())
                .perform(typeText("Maui Resort"), closeSoftKeyboard());
        onView(withId(R.id.vacationStartInput))
                .check(matches(isDisplayed()))
                .perform(click());
        Thread.sleep(2000);
        onView(withClassName(equalTo(DatePicker.class.getName()))).perform(PickerActions.setDate(2025, 7, 10));
        onView(withText("OK")).perform(click());
        onView(withId(R.id.vacationEndInput))
                .check(matches(isDisplayed()))
                .perform(click());
        Thread.sleep(2000);
        onView(withClassName(equalTo(DatePicker.class.getName()))).perform(PickerActions.setDate(2025, 7, 15));
        onView(withText("OK")).perform(click());
        onView(withId(R.id.saveVacationButton))
                .check(matches(isDisplayed()))
                .perform(click());
        assertEquals("Saved Vacation", getLastToast());

        Thread.sleep(2000);

        // --- ADD EXCURSIONS TO VACATION 1 ---
        onView(withText("Hawaii Adventure")).perform(click());
        onView(withId(R.id.addExcursionFab))
                .check(matches(isDisplayed()))
                .perform(click());

        Thread.sleep(2000);

        // --- Excursion Start Date before Vacation Start Date ---
        onView(withId(R.id.excursionTitleInput)).check(matches(isDisplayed())).perform(replaceText("Start Before Vacation"), closeSoftKeyboard());
        onView(withId(R.id.excursionStartInput)).check(matches(isDisplayed())).perform(click());
        onView(withClassName(equalTo(DatePicker.class.getName()))).perform(PickerActions.setDate(2025, 7, 5));
        onView(withText("OK")).perform(click());
        Thread.sleep(2000);
        onView(withId(R.id.excursionEndInput)).check(matches(isDisplayed())).perform(click());
        onView(withClassName(equalTo(DatePicker.class.getName()))).perform(PickerActions.setDate(2025, 7, 11));
        onView(withText("OK")).perform(click());
        Thread.sleep(2000);
        onView(withId(R.id.saveExcursionButton)).check(matches(isDisplayed())).perform(click());
        //Thread.sleep(500);  // 1000 ms = 1 second (adjust if needed)
        assertEquals("Excursion Start Date must be after Vacation Start Date", getLastToast());

        Thread.sleep(2000);
        // --- Excursion Start Date after Vacation End Date ---
        onView(withId(R.id.excursionTitleInput)).check(matches(isDisplayed())).perform(replaceText("Start After Vacation"), closeSoftKeyboard());
        onView(withId(R.id.excursionStartInput)).check(matches(isDisplayed())).perform(click());
        onView(withClassName(equalTo(DatePicker.class.getName()))).perform(PickerActions.setDate(2025, 7, 20));
        onView(withText("OK")).perform(click());
        Thread.sleep(2000);
        onView(withId(R.id.excursionEndInput)).check(matches(isDisplayed())).perform(click());
        onView(withClassName(equalTo(DatePicker.class.getName()))).perform(PickerActions.setDate(2025, 7, 21));
        onView(withText("OK")).perform(click());
        Thread.sleep(2000);
        onView(withId(R.id.saveExcursionButton)).check(matches(isDisplayed())).perform(click());
        assertEquals("Excursion Start Date must be before Vacation End Date", getLastToast());
        Thread.sleep(2000);

        // --- Excursion End Date after Vacation End Date ---
        onView(withId(R.id.excursionTitleInput)).check(matches(isDisplayed())).perform(replaceText("End After Vacation"), closeSoftKeyboard());
        onView(withId(R.id.excursionStartInput)).check(matches(isDisplayed())).perform(click());
        onView(withClassName(equalTo(DatePicker.class.getName()))).perform(PickerActions.setDate(2025, 7, 13));
        onView(withText("OK")).perform(click());
        Thread.sleep(2000);
        onView(withId(R.id.excursionEndInput)).check(matches(isDisplayed())).perform(click());
        onView(withClassName(equalTo(DatePicker.class.getName()))).perform(PickerActions.setDate(2025, 7, 20));
        onView(withText("OK")).perform(click());
        Thread.sleep(2000);
        onView(withId(R.id.saveExcursionButton)).check(matches(isDisplayed())).perform(click());
        assertEquals("Excursion End Date must be before Vacation End Date", getLastToast());

        // Note: Excursion End Date before Vacation start date cannot be tested because It will always through the
        // error for Excursion End Date being before Excursion Start Date (and will never hit that logic)

        // --- Invalid Excursion - End Date earlier than Start Date ---
        Thread.sleep(2000);
        // --- Excursion End Date before Excursion Start Date ---
        onView(withId(R.id.excursionTitleInput)).check(matches(isDisplayed())).perform(replaceText("End Before Start"), closeSoftKeyboard());
        onView(withId(R.id.excursionStartInput)).check(matches(isDisplayed())).perform(click());
        onView(withClassName(equalTo(DatePicker.class.getName()))).perform(PickerActions.setDate(2025, 7, 14));
        onView(withText("OK")).perform(click());
        Thread.sleep(2000);
        onView(withId(R.id.excursionEndInput)).check(matches(isDisplayed())).perform(click());
        onView(withClassName(equalTo(DatePicker.class.getName()))).perform(PickerActions.setDate(2025, 7, 12));
        onView(withText("OK")).perform(click());
        Thread.sleep(2000);
        onView(withId(R.id.saveExcursionButton)).check(matches(isDisplayed())).perform(click());
        assertEquals("Excursion End Date must be after Excursion Start Date", getLastToast());

        Thread.sleep(2000);
        // --- Valid Excursion - Regular ---
        onView(withId(R.id.excursionTitleInput)).check(matches(isDisplayed())).perform(replaceText("Snorkeling"), closeSoftKeyboard());
        onView(withId(R.id.excursionStartInput)).check(matches(isDisplayed())).perform(click());
        onView(withClassName(equalTo(DatePicker.class.getName()))).perform(PickerActions.setDate(2025, 7, 12));
        onView(withText("OK")).perform(click());
        Thread.sleep(2000);
        onView(withId(R.id.excursionEndInput)).check(matches(isDisplayed())).perform(click());
        onView(withClassName(equalTo(DatePicker.class.getName()))).perform(PickerActions.setDate(2025, 7, 13));
        onView(withText("OK")).perform(click());
        Thread.sleep(2000);
        onView(withId(R.id.saveExcursionButton)).check(matches(isDisplayed())).perform(click());
        assertEquals("Saved Excursion", getLastToast());

        Thread.sleep(2000);

        onView(withId(R.id.addExcursionFab))
                .check(matches(isDisplayed()))
                .perform(click());

        Thread.sleep(2000);
        // --- Valid Excursion - Regular ---
        onView(withId(R.id.excursionTitleInput)).check(matches(isDisplayed())).perform(replaceText("Volcano Tour"), closeSoftKeyboard());
        onView(withId(R.id.excursionStartInput)).check(matches(isDisplayed())).perform(click());
        onView(withClassName(equalTo(DatePicker.class.getName()))).perform(PickerActions.setDate(2025, 7, 14));
        onView(withText("OK")).perform(click());
        Thread.sleep(2000);
        onView(withId(R.id.excursionEndInput)).check(matches(isDisplayed())).perform(click());
        onView(withClassName(equalTo(DatePicker.class.getName()))).perform(PickerActions.setDate(2025, 7, 15));
        onView(withText("OK")).perform(click());
        Thread.sleep(2000);
        onView(withId(R.id.saveExcursionButton)).check(matches(isDisplayed())).perform(click());
        assertEquals("Saved Excursion", getLastToast());

        Thread.sleep(2000);
        onView(withId(R.id.addExcursionFab))
                .check(matches(isDisplayed()))
                .perform(click());
        // --- Valid Excursion - Same Day Start/End ---
        onView(withId(R.id.excursionTitleInput)).check(matches(isDisplayed())).perform(replaceText("Same Day"), closeSoftKeyboard());
        onView(withId(R.id.excursionStartInput)).check(matches(isDisplayed())).perform(click());
        onView(withClassName(equalTo(DatePicker.class.getName()))).perform(PickerActions.setDate(2025, 7, 14));
        onView(withText("OK")).perform(click());
        Thread.sleep(2000);
        onView(withId(R.id.excursionEndInput)).check(matches(isDisplayed())).perform(click());
        onView(withClassName(equalTo(DatePicker.class.getName()))).perform(PickerActions.setDate(2025, 7, 14));
        onView(withText("OK")).perform(click());
        Thread.sleep(2000);
        onView(withId(R.id.saveExcursionButton)).check(matches(isDisplayed())).perform(click());
        assertEquals("Saved Excursion", getLastToast());

        Espresso.pressBack();

        // --- ADD VACATION 2 ---
        onView(withId(R.id.addVacationFab))
                .check(matches(isDisplayed()))
                .perform(click());
        Thread.sleep(2000);
        onView(withId(R.id.vacationTitleInput))
                .check(matches(isDisplayed()))
                .perform(typeText("Alaska Cruise"), closeSoftKeyboard());
        onView(withId(R.id.vacationHotelInput))
                .check(matches(isDisplayed()))
                .perform(typeText("Oceanic Suites"), closeSoftKeyboard());

        onView(withId(R.id.vacationStartInput))
                .check(matches(isDisplayed()))
                .perform(click());
        onView(withClassName(equalTo(DatePicker.class.getName()))).perform(PickerActions.setDate(2025, 8, 1));
        onView(withText("OK")).perform(click());
        Thread.sleep(2000);

        onView(withId(R.id.vacationEndInput))
                .check(matches(isDisplayed()))
                .perform(click());
        onView(withClassName(equalTo(DatePicker.class.getName()))).perform(PickerActions.setDate(2025, 8, 7));
        onView(withText("OK")).perform(click());
        Thread.sleep(2000);

        onView(withId(R.id.saveVacationButton))
                .check(matches(isDisplayed()))
                .perform(click());
        assertEquals("Saved Vacation", getLastToast());

        // --- SEARCH FUNCTIONALITY ---
        ActivityScenario<VacationList> scenario = ActivityScenario.launch(VacationList.class);
        scenario.onActivity(activity -> {
            SearchView sv = activity.findViewById(R.id.searchView);
            sv.setQuery("Hawaii", true);
        });
        onView(withText("Hawaii Adventure")).check(matches(isDisplayed()));

        // --- REPORT GENERATION ---
        openActionBarOverflowOrOptionsMenu(getInstrumentation().getTargetContext());
        onView(withText("Generate Report")).perform(click());        // Optionally check for file existence via instrumentation or logs
        Thread.sleep(2000);
        Context context = getInstrumentation().getTargetContext();
        File downloads = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
        File[] matchingFiles = downloads.listFiles((dir, name) -> name.startsWith("VacationReport"));
        assertTrue("Expected at least one VacationReport file", matchingFiles != null && matchingFiles.length > 0);
        Thread.sleep(2000);

        // --- SHARE FEATURE ---
        init();
        onView(withId(R.id.shareButton))
                .check(matches(isDisplayed()))
                .perform(click());
        intended(allOf(
                hasAction(Intent.ACTION_CHOOSER),
                hasExtra(equalTo(Intent.EXTRA_INTENT), hasAction(Intent.ACTION_SEND))
        ));
        release();
    }
}
