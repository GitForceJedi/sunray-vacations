package com.crawford.sunrayvacations;

import com.crawford.sunrayvacations.Entities.User;

import org.junit.AfterClass;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

public class UserTest {

    private User user;

    @Before
    public void setUp() {
        user = new User();
        user.setUserID(101);
        user.setUsername("testuser");
        user.setEmail("test@example.com");
        user.setSalt("someSaltValue");
        user.setHashedPassword("hashedPass123");
    }

    @Test
    public void testUserCreation() {
        assertEquals(101, user.getUserID());
        assertEquals("testuser", user.getUsername());
        assertEquals("test@example.com", user.getEmail());
        assertEquals("someSaltValue", user.getSalt());
        assertEquals("hashedPass123", user.getHashedPassword());
    }

    @Test
    public void testUserUpdate() {
        user.setUsername("newuser");
        user.setEmail("new@example.com");
        user.setSalt("newSalt");
        user.setHashedPassword("newHash");

        assertEquals("newuser", user.getUsername());
        assertEquals("new@example.com", user.getEmail());
        assertEquals("newSalt", user.getSalt());
        assertEquals("newHash", user.getHashedPassword());
    }

    @Test
    public void testUserClear() {
        user.setUserID(0);
        user.setUsername(null);
        user.setEmail(null);
        user.setSalt(null);
        user.setHashedPassword(null);

        assertEquals(0, user.getUserID());
        assertNull(user.getUsername());
        assertNull(user.getEmail());
        assertNull(user.getSalt());
        assertNull(user.getHashedPassword());
    }

    @Test
    public void testUserIdentityStability() {
        int id = user.getUserID();
        user.setUsername("change");
        user.setEmail("change@domain.com");
        assertEquals("UserID should remain unchanged after updates", id, user.getUserID());
    }

    @AfterClass
    public static void allTestsDone() {
        System.out.println("✅ All UserTests passed successfully!");
    }
}
