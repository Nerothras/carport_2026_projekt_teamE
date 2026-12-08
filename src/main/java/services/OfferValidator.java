package services;

import exceptions.ValidationException;

import java.math.BigDecimal;
import java.math.RoundingMode;

// Tjekker den salgspris, sælgeren skriver, før tilbuddet bliver gemt
public class OfferValidator {

    // Databasen gemmer prisen som NUMERIC(10, 2), så prisen skal være under 100 mio. kr.
    private static final BigDecimal MAX_PRICE = new BigDecimal("100000000");

    // Laver teksten om til et beløb med to decimaler. Både komma og punktum kan bruges som decimaltegn
    public BigDecimal parseSalesPrice(String text) throws ValidationException {
        if (text == null || text.isBlank()) {
            throw new ValidationException("salesPrice", "Skriv en salgspris");
        }
        String cleaned = text.trim().replace(" ", "").replace(',', '.');

        BigDecimal price;
        try {
            price = new BigDecimal(cleaned);
        } catch (NumberFormatException e) {
            throw new ValidationException("salesPrice", "Salgsprisen skal være et tal");
        }

        if (price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidationException("salesPrice", "Salgsprisen skal være over 0 kr.");
        }
        if (price.compareTo(MAX_PRICE) >= 0) {
            throw new ValidationException("salesPrice", "Salgsprisen er for høj");
        }
        return price.setScale(2, RoundingMode.HALF_UP);
    }
}
