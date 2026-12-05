package persistence;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

// Opretter en frisk testdatabase før integrationstestene, så de altid starter fra samme data
public class TestDatabase {

    // Puljen peger på carport_test og ikke på den rigtige database
    public static ConnectionPool createPool() {
        String url = System.getenv().getOrDefault("JDBC_TEST_CONNECTION_STRING", "jdbc:postgresql://localhost:5432/carport_test");
        String user = System.getenv().getOrDefault("JDBC_USER", "postgres");
        String password = System.getenv().getOrDefault("JDBC_PASSWORD", "postgres");
        return new ConnectionPool(url, user, password);
    }

    // Sletter alle tabeller og kører de samme SQL-scripts, som den rigtige database bygges med
    public static void reset(ConnectionPool pool) throws SQLException, IOException {
        try (Connection connection = pool.getConnection();
             Statement statement = connection.createStatement()) {
            statement.execute("DROP SCHEMA public CASCADE; CREATE SCHEMA public;");
            statement.execute(readScript("/sql/01-schema.sql"));
            statement.execute(readScript("/sql/02-data.sql"));
        }
    }

    // Læser et SQL-script fra resources-mappen
    private static String readScript(String path) throws IOException {
        try (InputStream in = TestDatabase.class.getResourceAsStream(path)) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
