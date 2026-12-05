package services;

import exceptions.ValidationException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

// Unit-test af valideringen af "Opret bruger"
class UserValidatorTest {

    private final UserValidator validator = new UserValidator();

    // Kalder valideringen med gyldige værdier, hvor ét felt kan skiftes ud
    private void validate(String name, String email, String phone, String address, String zip, String city, String password)
            throws ValidationException {
        validator.validateRegistration(name, email, phone, address, zip, city, password);
    }

    // Alle felter er gyldige
    @Test
    void validFormPasses() {
        assertDoesNotThrow(() -> validate("Test Kunde", "kunde@test.dk", "12345678", "Testvej 1", "2100", "København Ø", "hemmelig1"));
    }

    // US-1 AC-3: manglende telefonnummer giver fejl ved telefonfeltet
    @Test
    void missingPhoneFails() {
        ValidationException e = assertThrows(ValidationException.class,
                () -> validate("Test Kunde", "kunde@test.dk", "", "Testvej 1", "2100", "København Ø", "hemmelig1"));
        assertEquals("phone", e.getField());
    }

    // En email uden @ bliver afvist
    @Test
    void invalidEmailFails() {
        ValidationException e = assertThrows(ValidationException.class,
                () -> validate("Test Kunde", "kunde.test.dk", "12345678", "Testvej 1", "2100", "København Ø", "hemmelig1"));
        assertEquals("email", e.getField());
    }

    // Postnummer med bogstaver eller forkert antal cifre bliver afvist
    @Test
    void invalidZipFails() {
        assertThrows(ValidationException.class,
                () -> validate("Test Kunde", "kunde@test.dk", "12345678", "Testvej 1", "21a0", "København Ø", "hemmelig1"));
        assertThrows(ValidationException.class,
                () -> validate("Test Kunde", "kunde@test.dk", "12345678", "Testvej 1", "999", "København Ø", "hemmelig1"));
    }

    // Grænseværdi: 7 tegn afvises, 8 tegn godkendes
    @Test
    void passwordLengthBoundary() {
        assertThrows(ValidationException.class,
                () -> validate("Test Kunde", "kunde@test.dk", "12345678", "Testvej 1", "2100", "København Ø", "1234567"));
        assertDoesNotThrow(() -> validate("Test Kunde", "kunde@test.dk", "12345678", "Testvej 1", "2100", "København Ø", "12345678"));
    }
}
