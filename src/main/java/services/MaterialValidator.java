package services;

import exceptions.ValidationException;

import java.math.BigDecimal;
import java.math.RoundingMode;

// Tjekker den pris, admin skriver på et materiale, før den bliver gemt
public class MaterialValidator {

    // Ingen meterpris eller stykpris hos Fog er i nærheden af 100.000 kr., så en højere pris er en tastefejl
    private static final BigDecimal MAX_PRICE = new BigDecimal("100000");

    // Laver teksten om til en pris med to decimaler. Både komma og punktum kan bruges som decimaltegn
    public BigDecimal parsePrice(String text) throws ValidationException {
        if (text == null || text.isBlank()) {
            throw new ValidationException("price", "Skriv en pris");
        }
        String cleaned = text.trim().replace(" ", "").replace(',', '.');

        BigDecimal price;
        try {
            price = new BigDecimal(cleaned);
        } catch (NumberFormatException e) {
            throw new ValidationException("price", "Prisen skal være et tal");
        }

        if (price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidationException("price", "Prisen skal være over 0 kr.");
        }
        if (price.compareTo(MAX_PRICE) >= 0) {
            throw new ValidationException("price", "Prisen er for høj");
        }
        return price.setScale(2, RoundingMode.HALF_UP);
    }
}
