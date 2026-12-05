package exceptions;

// Kastes når brugeren har udfyldt noget forkert, fx en ugyldig email
public class ValidationException extends Exception {

    private final String field;

    // Gemmer hvilket felt fejlen hører til og beskeden, der vises til brugeren
    public ValidationException(String field, String message) {
        super(message);
        this.field = field;
    }

    // Navnet på feltet, så fejlbeskeden kan vises ved det rigtige felt
    public String getField() {
        return field;
    }
}
