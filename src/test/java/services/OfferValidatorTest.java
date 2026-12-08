package services;

import exceptions.ValidationException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

// Unit-test af tjekket af sælgerens salgspris
class OfferValidatorTest {

    private final OfferValidator validator = new OfferValidator();

    // US-4 AC-5: 0, en negativ pris og tekst bliver afvist
    @Test
    void invalidPricesAreRejected() {
        assertThrows(ValidationException.class, () -> validator.parseSalesPrice("0"));
        assertThrows(ValidationException.class, () -> validator.parseSalesPrice("-100"));
        assertThrows(ValidationException.class, () -> validator.parseSalesPrice("tusind"));
    }

    // En gyldig pris kan skrives med komma eller punktum
    @Test
    void validPriceIsParsed() throws Exception {
        assertEquals(new BigDecimal("17000.00"), validator.parseSalesPrice("17000"));
        assertEquals(new BigDecimal("17000.50"), validator.parseSalesPrice("17000,50"));
    }
}
