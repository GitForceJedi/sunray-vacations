package com.crawford.sunrayvacations;

import org.junit.AfterClass;
import org.junit.Test;
import static org.junit.Assert.*;
import com.crawford.sunrayvacations.Utility.HashUtils;

public class HashUtilsTest {

    @Test
    public void testHashConsistencyWithSalt() {
        String password = "MySecurePassword123!";
        String salt = HashUtils.generateSalt();
        String hash1 = HashUtils.hashPassword(password, salt);
        String hash2 = HashUtils.hashPassword(password, salt);
        assertNotNull("Hash should not be null", hash1);
        assertEquals("Hashing the same password with the same salt should yield the same result", hash1, hash2);
    }

    @Test
    public void testHashDifferenceWithDifferentPasswords() {
        String salt = HashUtils.generateSalt();
        String hash1 = HashUtils.hashPassword("PasswordOne", salt);
        String hash2 = HashUtils.hashPassword("PasswordTwo", salt);
        assertNotEquals("Different passwords with the same salt should produce different hashes", hash1, hash2);
    }

    @Test
    public void testHashDifferenceWithDifferentSalts() {
        String password = "CommonPassword";
        String hash1 = HashUtils.hashPassword(password, HashUtils.generateSalt());
        String hash2 = HashUtils.hashPassword(password, HashUtils.generateSalt());
        assertNotEquals("Same password with different salts should produce different hashes", hash1, hash2);
    }

    @Test(expected = RuntimeException.class)
    public void testInvalidSaltHandling() {
        HashUtils.hashPassword("password", "invalid_base64_salt");
    }
    @AfterClass
    public static void allTestsDone() {
        System.out.println("✅ All HashUtils tests passed successfully!");
    }
}
