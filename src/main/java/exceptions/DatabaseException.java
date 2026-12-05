package exceptions;

// Kastes når noget går galt i databasen, så controlleren kan vise en fejlbesked i stedet for at crashe
public class DatabaseException extends Exception {

    // Gemmer en besked og den oprindelige SQL-fejl
    public DatabaseException(String message, Throwable cause) {
        super(message, cause);
    }
}
