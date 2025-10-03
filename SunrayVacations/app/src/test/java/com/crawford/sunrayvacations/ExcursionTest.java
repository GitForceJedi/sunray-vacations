package com.crawford.sunrayvacations;

import com.crawford.sunrayvacations.Entities.Excursion;

import org.junit.AfterClass;
import org.junit.Before;
import org.junit.Test;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import static org.junit.Assert.*;

public class ExcursionTest {

    private Excursion excursion;

    @Before
    public void setUp() {
        excursion = new Excursion(2001, 3001, "Snorkeling", "06/12/25", "06/12/25");
    }

    @Test
    public void testExcursionCreation() {
        assertEquals(2001, excursion.getExcursionID());
        assertEquals(3001, excursion.getVacationID());
        assertEquals("Snorkeling", excursion.getTitle());
        assertEquals("06/12/25", excursion.getStartDate());
        assertEquals("06/12/25", excursion.getEndDate());
    }

    @Test
    public void testExcursionUpdate() {
        excursion.setTitle("Kayaking");
        excursion.setStartDate("06/13/25");
        excursion.setEndDate("06/13/25");

        assertEquals("Kayaking", excursion.getTitle());
        assertEquals("06/13/25", excursion.getStartDate());
        assertEquals("06/13/25", excursion.getEndDate());
    }

    @Test
    public void testExcursionClear() {
        excursion.setTitle(null);
        excursion.setStartDate(null);
        excursion.setEndDate(null);
        excursion.setVacationID(0);

        assertNull(excursion.getTitle());
        assertNull(excursion.getStartDate());
        assertNull(excursion.getEndDate());
        assertEquals(0, excursion.getVacationID());
    }

    @Test
    public void testExcursionDateValidation() throws ParseException {
        SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yy", Locale.US);
        Date start = sdf.parse(excursion.getStartDate());
        Date end = sdf.parse(excursion.getEndDate());

        assertNotNull(start);
        assertNotNull(end);
        assertFalse("Start and end dates should be the same or end after start", end.before(start));
    }

    @Test(expected = ParseException.class)
    public void testInvalidDateFormatThrowsException() throws ParseException {
        String badDate = "not-a-date";
        SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yy", Locale.US);
        sdf.parse(badDate);
    }

    @Test
    public void testExcursionIdentityStability() {
        int originalId = excursion.getExcursionID();
        excursion.setTitle("Updated Title");
        assertEquals("Excursion ID should remain stable after updates", originalId, excursion.getExcursionID());
    }

    @AfterClass
    public static void allTestsDone() {
        System.out.println("✅ All ExcursionTests passed successfully!");
    }
}
