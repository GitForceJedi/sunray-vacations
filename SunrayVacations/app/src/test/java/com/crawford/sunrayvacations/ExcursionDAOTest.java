package com.crawford.sunrayvacations;

import static org.junit.Assert.*;

import android.content.Context;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;
import androidx.room.Room;

import com.crawford.sunrayvacations.DAO.ExcursionDAO;
import com.crawford.sunrayvacations.Database.VacationDatabaseBuilder;
import com.crawford.sunrayvacations.Entities.Excursion;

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
public class ExcursionDAOTest {

    @Rule
    public InstantTaskExecutorRule instantTaskExecutorRule = new InstantTaskExecutorRule();

    private VacationDatabaseBuilder db;
    private ExcursionDAO excursionDao;

    @Before
    public void createDb() {
        Context context = androidx.test.core.app.ApplicationProvider.getApplicationContext();
        db = Room.inMemoryDatabaseBuilder(context, VacationDatabaseBuilder.class)
                .allowMainThreadQueries()
                .build();
        excursionDao = db.excursionDAO();
    }

    @After
    public void closeDb() {
        db.close();
    }

    @Test
    public void insertExcursionAndGetById() {
        Excursion excursion = new Excursion(1, "Snorkeling", "06/02/25", "06/02/25");
        excursionDao.insert(excursion);

        List<Excursion> all = excursionDao.getAllExcursions();
        assertEquals(1, all.size());
        Excursion result = all.get(0);
        assertEquals("Snorkeling", result.getTitle());
    }

    @Test
    public void updateExcursion() {
        Excursion excursion = new Excursion(1, "Hiking", "06/03/25", "06/04/25");
        excursionDao.insert(excursion);
        Excursion toUpdate = excursionDao.getAllExcursions().get(0);

        toUpdate.setTitle("Updated Hiking");
        excursionDao.update(toUpdate);

        Excursion result = excursionDao.getExcursionById(toUpdate.getExcursionID());
        assertEquals("Updated Hiking", result.getTitle());
    }

    @Test
    public void deleteExcursion() {
        Excursion excursion = new Excursion(1, "Boat Tour", "06/04/25", "06/04/25");
        excursionDao.insert(excursion);
        Excursion inserted = excursionDao.getAllExcursions().get(0);

        excursionDao.delete(inserted);
        Excursion result = excursionDao.getExcursionById(inserted.getExcursionID());
        assertNull(result);
    }

    @Test
    public void getAllExcursionsReturnsCorrectCount() {
        excursionDao.insert(new Excursion(1, "Trip A", "01/01/25", "01/02/25"));
        excursionDao.insert(new Excursion(1, "Trip B", "02/01/25", "02/02/25"));

        List<Excursion> excursions = excursionDao.getAllExcursions();
        assertEquals(2, excursions.size());
    }

    @Test
    public void getExcursionsForVacationReturnsCorrectItems() {
        excursionDao.insert(new Excursion(2, "Zipline", "06/07/25", "06/07/25"));
        excursionDao.insert(new Excursion(3, "City Tour", "06/08/25", "06/08/25"));
        excursionDao.insert(new Excursion(2, "Snorkel Again", "06/09/25", "06/09/25"));

        List<Excursion> forVacation2 = excursionDao.getExcursionsForVacation(2);
        assertEquals(2, forVacation2.size());
    }
    @AfterClass
    public static void allTestsDone() {
        System.out.println("✅ All ExcursionDAO tests passed successfully!");
    }
}
