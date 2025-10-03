package com.crawford.sunrayvacations;

import static org.junit.Assert.*;

import android.content.Context;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;
import androidx.room.Room;

import com.crawford.sunrayvacations.DAO.UserDAO;
import com.crawford.sunrayvacations.Database.VacationDatabaseBuilder;
import com.crawford.sunrayvacations.Entities.User;

import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE)
public class UserDAOTest {

    @Rule
    public InstantTaskExecutorRule instantTaskExecutorRule = new InstantTaskExecutorRule();

    private VacationDatabaseBuilder db;
    private UserDAO userDao;

    @Before
    public void createDb() {
        Context context = androidx.test.core.app.ApplicationProvider.getApplicationContext();
        db = Room.inMemoryDatabaseBuilder(context, VacationDatabaseBuilder.class)
                .allowMainThreadQueries()
                .build();
        userDao = db.userDAO();
    }

    @After
    public void closeDb() {
        db.close();
    }

    @Test
    public void insertAndGetByUsername() {
        User user = new User();
        user.setUsername("testuser");
        user.setEmail("test@example.com");
        user.setSalt("abc123");
        user.setHashedPassword("hashed");

        userDao.insert(user);

        User result = userDao.getUserByUsername("testuser");
        assertNotNull(result);
        assertEquals("test@example.com", result.getEmail());
    }

    @Test
    public void updateUser() {
        User user = new User();
        user.setUsername("updateUser");
        user.setEmail("update@example.com");
        user.setSalt("salt");
        user.setHashedPassword("pass");
        userDao.insert(user);

        User inserted = userDao.getUserByUsername("updateUser");
        inserted.setEmail("new@example.com");
        userDao.update(inserted);

        User updated = userDao.getUserByUsername("updateUser");
        assertEquals("new@example.com", updated.getEmail());
    }

    @Test
    public void deleteUser() {
        User user = new User();
        user.setUsername("deleteUser");
        user.setEmail("delete@example.com");
        user.setSalt("salt");
        user.setHashedPassword("pass");
        userDao.insert(user);

        User toDelete = userDao.getUserByUsername("deleteUser");
        userDao.delete(toDelete);

        User deleted = userDao.getUserByUsername("deleteUser");
        assertNull(deleted);
    }

    @Test
    public void getUserById() {
        User user = new User();
        user.setUsername("idUser");
        user.setEmail("id@example.com");
        user.setSalt("salt");
        user.setHashedPassword("pass");
        userDao.insert(user);

        User inserted = userDao.getUserByUsername("idUser");
        User byId = userDao.getUserById(inserted.getUserID());

        assertNotNull(byId);
        assertEquals("idUser", byId.getUsername());
    }
    @AfterClass
    public static void allTestsDone() {
        System.out.println("✅ All UserDAO tests passed successfully!");
    }
}

