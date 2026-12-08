package services;

import exceptions.ValidationException;

import java.util.ArrayList;
import java.util.List;

// Tjekker bredde og længde på serveren, fordi dropdown-værdierne kan ændres i browseren
public class CarportValidator {

    public static final int MIN_WIDTH = 300;
    public static final int MAX_WIDTH = 600;
    public static final int MIN_LENGTH = 480;
    public static final int MAX_LENGTH = 780;
    public static final int STEP = 30;

    // Laver bredden om til et tal og tjekker, at den er 300-600 cm i trin af 30 cm
    public int parseWidth(String width) throws ValidationException {
        String message = "Bredden skal være mellem " + MIN_WIDTH + " og " + MAX_WIDTH + " cm i trin af " + STEP + " cm";
        if (width == null || width.isBlank()) {
            throw new ValidationException("width", "Vælg en bredde");
        }
        int value = parseNumber("width", width, message);
        if (value < MIN_WIDTH || value > MAX_WIDTH || value % STEP != 0) {
            throw new ValidationException("width", message);
        }
        return value;
    }

    // Laver længden om til et tal og tjekker, at den er 480-780 cm i trin af 30 cm
    public int parseLength(String length) throws ValidationException {
        String message = "Længden skal være mellem " + MIN_LENGTH + " og " + MAX_LENGTH + " cm";
        if (length == null || length.isBlank()) {
            throw new ValidationException("length", "Vælg en længde");
        }
        int value = parseNumber("length", length, message);
        if (value < MIN_LENGTH || value > MAX_LENGTH) {
            throw new ValidationException("length", message);
        }
        if (value % STEP != 0) {
            throw new ValidationException("length", "Længden skal være i trin af " + STEP + " cm");
        }
        return value;
    }

    // De bredder, kunden kan vælge i dropdown-menuen
    public List<Integer> widthOptions() {
        return options(MIN_WIDTH, MAX_WIDTH);
    }

    // De længder, kunden kan vælge i dropdown-menuen
    public List<Integer> lengthOptions() {
        return options(MIN_LENGTH, MAX_LENGTH);
    }

    // Laver listen min, min + 30, ... , max
    private List<Integer> options(int min, int max) {
        List<Integer> options = new ArrayList<>();
        for (int value = min; value <= max; value += STEP) {
            options.add(value);
        }
        return options;
    }

    // Laver teksten om til et tal. Er det ikke et tal, vises den samme besked som ved en forkert værdi
    private int parseNumber(String field, String text, String message) throws ValidationException {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            throw new ValidationException(field, message);
        }
    }
}
