package services;

import exceptions.ValidationException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

// Unit-test af tjekket af bredde og længde
class CarportValidatorTest {

    private final CarportValidator validator = new CarportValidator();

    // US-2 AC-4: en længde på 9999 cm bliver afvist
    @Test
    void tooLongLengthIsRejected() {
        ValidationException e = assertThrows(ValidationException.class, () -> validator.parseLength("9999"));
        assertEquals("Længden skal være mellem 480 og 780 cm", e.getMessage());
    }

    // US-2 AC-5: en bredde på 310 cm passer ikke i trin af 30 cm
    @Test
    void widthOutsideStepIsRejected() {
        ValidationException e = assertThrows(ValidationException.class, () -> validator.parseWidth("310"));
        assertEquals("Bredden skal være mellem 300 og 600 cm i trin af 30 cm", e.getMessage());
    }

    // US-2 AC-6: mangler bredden, bliver kunden bedt om at vælge en
    @Test
    void missingWidthIsRejected() {
        ValidationException e = assertThrows(ValidationException.class, () -> validator.parseWidth(null));
        assertEquals("Vælg en bredde", e.getMessage());
    }
}
