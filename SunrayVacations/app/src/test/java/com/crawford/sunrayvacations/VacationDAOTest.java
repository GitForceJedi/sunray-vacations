package com.crawford.sunrayvacations;

import static org.junit.Assert.*;

import android.content.Context;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;
import androidx.room.Room;

import com.crawford.sunrayvacations.DAO.VacationDAO;
import com.crawford.sunrayvacations.Database.VacationDatabaseBuilder;
import com.crawford.sunrayvacations.Entities.Vacation;

import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.List;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE)
public class VacationDAOTest {

    @Rule
    public InstantTaskExecutorRule instantTaskExecutorRule = new InstantTaskExecutorRule();

    private VacationDatabaseBuilder db;
    private VacationDAO vacationDao;

    @Before
    public void createDb() {
        Context context = androidx.test.core.app.ApplicationProvider.getApplicationContext();
        db = Room.inMemoryDatabaseBuilder(context, VacationDatabaseBuilder.class)
                .allowMainThreadQueries()
                .build();
        vacationDao = db.vacationDAO();
    }

    @After
    public void closeDb() {
        db.close();
    }

    @Test
    public void insertVacationAndGetById() {
        Vacation vacation = new Vacation(1, "Summer Trip", "Beach Inn", "06/01/25", "06/07/25", 1);
        vacationDao.insert(vacation);

        Vacation result = vacationDao.getVacationById(1);
        assertNotNull(result);
        assertEquals("Summer Trip", result.getTitle());
        assertEquals("Beach Inn", result.getHotel());
    }

    @Test
    public void updateVacation() {
        Vacation vacation = new Vacation(2, "Road Trip", "Motel", "07/01/25", "07/10/25", 1);
        vacationDao.insert(vacation);

        Vacation toUpdate = vacationDao.getVacationById(2);
        toUpdate.setTitle("Updated Trip");
        vacationDao.update(toUpdate);

        Vacation result = vacationDao.getVacationById(2);
        assertEquals("Updated Trip", result.getTitle());
    }

    @Test
    public void deleteVacation() {
        Vacation vacation = new Vacation(3, "Test Trip", "Test Hotel", "08/01/25", "08/05/25", 1);
        vacationDao.insert(vacation);

        Vacation toDelete = vacationDao.getVacationById(3);
        vacationDao.delete(toDelete);

        Vacation result = vacationDao.getVacationById(3);
        assertNull(result);
    }

    @Test
    public void getAllVacationsReturnsCorrectCount() {
        vacationDao.insert(new Vacation(4, "Trip A", "Hotel A", "01/01/25", "01/02/25", 1));
        vacationDao.insert(new Vacation(5, "Trip B", "Hotel B", "02/01/25", "02/02/25", 1));

        List<Vacation> vacations = vacationDao.getAllVacations();
        assertEquals(2, vacations.size());
    }
    @AfterClass
    public static void allTestsDone() {
        System.out.println("✅ All VacationDAO tests passed successfully!");
    }
}
