package services;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

// Unit-test af PasswordHasher (T6.3)
class PasswordHasherTest {

    private final PasswordHasher hasher = new PasswordHasher();

    // Det rigtige password bliver godkendt
    @Test
    void correctPasswordMatches() {
        String hash = hasher.hash("hemmelig123");
        assertTrue(hasher.matches("hemmelig123", hash));
    }

    // Et forkert password bliver afvist
    @Test
    void wrongPasswordDoesNotMatch() {
        String hash = hasher.hash("hemmelig123");
        assertFalse(hasher.matches("forkert123", hash));
    }
}
