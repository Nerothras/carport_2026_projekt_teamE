package services;

import exceptions.ValidationException;

// Tjekker felterne fra "Opret bruger" på serveren, fordi en formular kan ændres i browseren
public class UserValidator {

    public static final int MIN_PASSWORD_LENGTH = 8;

    // Tjekker alle felter og kaster en fejl ved det første felt, der er forkert
    public void validateRegistration(String name, String email, String phone, String address,
                                     String zip, String city, String password) throws ValidationException {
        requireText("name", name, "Skriv dit navn");
        requireText("email", email, "Skriv din email");
        if (!email.trim().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new ValidationException("email", "Skriv en gyldig email");
        }
        requireText("phone", phone, "Skriv dit telefonnummer");
        if (!phone.replace(" ", "").matches("^\\+?\\d{8,12}$")) {
            throw new ValidationException("phone", "Telefonnummeret skal være 8 cifre");
        }
        requireText("address", address, "Skriv din adresse");
        requireText("zip", zip, "Skriv dit postnummer");
        parseZip(zip);
        requireText("city", city, "Skriv din by");
        if (password == null || password.length() < MIN_PASSWORD_LENGTH) {
            throw new ValidationException("password", "Passwordet skal være mindst " + MIN_PASSWORD_LENGTH + " tegn");
        }
    }

    // Tjekker felterne, når admin opretter en sælger eller admin. Medarbejdere har ingen adresse i systemet
    public void validateEmployee(String name, String email, String password) throws ValidationException {
        requireText("name", name, "Skriv et navn");
        requireText("email", email, "Skriv en email");
        if (!email.trim().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new ValidationException("email", "Skriv en gyldig email");
        }
        if (password == null || password.length() < MIN_PASSWORD_LENGTH) {
            throw new ValidationException("password", "Passwordet skal være mindst " + MIN_PASSWORD_LENGTH + " tegn");
        }
    }

    // Laver postnummeret om til et tal og tjekker, at det er et dansk postnummer på 4 cifre
    public int parseZip(String zip) throws ValidationException {
        try {
            int value = Integer.parseInt(zip.trim());
            if (value < 1000 || value > 9999) {
                throw new ValidationException("zip", "Postnummeret skal være 4 cifre");
            }
            return value;
        } catch (NumberFormatException e) {
            throw new ValidationException("zip", "Postnummeret skal være 4 cifre");
        }
    }

    // Kaster en fejl, hvis feltet er tomt
    private void requireText(String field, String value, String message) throws ValidationException {
        if (value == null || value.isBlank()) {
            throw new ValidationException(field, message);
        }
    }
}
