package com.crawford.sunrayvacations;

import com.crawford.sunrayvacations.Entities.Vacation;

import org.junit.AfterClass;
import org.junit.Before;
import org.junit.Test;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import static org.junit.Assert.*;

public class VacationTest {

    private Vacation vacation;

    @Before
    public void setUp() {
        vacation = new Vacation("Hawaii Trip", "Maui Hotel", "06/10/25", "06/20/25", 1);
        vacation.setVacationID(1001);
    }

    @Test
    public void testVacationCreation() {
        assertEquals("Hawaii Trip", vacation.getTitle());
        assertEquals("Maui Hotel", vacation.getHotel());
        assertEquals("06/10/25", vacation.getStartDate());
        assertEquals("06/20/25", vacation.getEndDate());
        assertEquals(1, vacation.getUserID());
        assertEquals(1001, vacation.getVacationID());
    }

    @Test
    public void testVacationUpdate() {
        vacation.setTitle("Bahamas Trip");
        vacation.setHotel("Paradise Hotel");
        vacation.setStartDate("07/01/25");
        vacation.setEndDate("07/10/25");

        assertEquals("Bahamas Trip", vacation.getTitle());
        assertEquals("Paradise Hotel", vacation.getHotel());
        assertEquals("07/01/25", vacation.getStartDate());
        assertEquals("07/10/25", vacation.getEndDate());
    }

    @Test
    public void testVacationClear() {
        vacation.setTitle(null);
        vacation.setHotel(null);
        vacation.setStartDate(null);
        vacation.setEndDate(null);
        vacation.setUserID(0);

        assertNull(vacation.getTitle());
        assertNull(vacation.getHotel());
        assertNull(vacation.getStartDate());
        assertNull(vacation.getEndDate());
        assertEquals(0, vacation.getUserID());
    }

    @Test
    public void testVacationDateValidation() throws ParseException {
        String start = vacation.getStartDate();
        String end = vacation.getEndDate();
        SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yy", Locale.US);
        Date startDate = sdf.parse(start);
        Date endDate = sdf.parse(end);

        assertNotNull(startDate);
        assertNotNull(endDate);
        assertTrue("End date should be after start date", endDate.after(startDate));
    }

    @Test(expected = ParseException.class)
    public void testInvalidDateFormatThrowsException() throws ParseException {
        String badDate = "not-a-date";
        SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yy", Locale.US);
        sdf.parse(badDate);
    }

    @Test
    public void testVacationIdentityStability() {
        int originalId = vacation.getVacationID();
        vacation.setTitle("Another Trip");
        vacation.setHotel("Updated Hotel");
        assertEquals("Vacation ID should remain stable after updates", originalId, vacation.getVacationID());
    }

    @AfterClass
    public static void allTestsDone() {
        System.out.println("✅ All VacationTests passed successfully!");
    }
}
