package persistence;

// HikariCP holder et antal forbindelser åbne, så vi ikke skal oprette en ny forbindelse ved hver forespørgsel
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.sql.Connection;
import java.sql.SQLException;

// Står for forbindelsen til PostgreSQL. Login til databasen hentes fra miljøvariabler, så det ikke ligger i koden
public class ConnectionPool {

    private final HikariDataSource dataSource;

    // Opretter puljen ud fra en adresse, brugernavn og password
    public ConnectionPool(String url, String user, String password) {
        HikariConfig config = new HikariConfig();
        config.setDriverClassName("org.postgresql.Driver");
        config.setJdbcUrl(url);
        config.setUsername(user);
        config.setPassword(password);
        config.setMaximumPoolSize(5);
        config.setPoolName("carport-pool");
        this.dataSource = new HikariDataSource(config);
    }

    // Bygger puljen ud fra miljøvariablerne JDBC_CONNECTION_STRING, JDBC_USER og JDBC_PASSWORD.
    // Findes de ikke, bruges den lokale database på udviklerens egen computer
    public static ConnectionPool fromEnvironment(String localDatabase) {
        String url = System.getenv().getOrDefault("JDBC_CONNECTION_STRING", "jdbc:postgresql://localhost:5432/" + localDatabase);
        String user = System.getenv().getOrDefault("JDBC_USER", "postgres");
        String password = System.getenv().getOrDefault("JDBC_PASSWORD", "postgres");
        return new ConnectionPool(url, user, password);
    }

    // Låner en forbindelse fra puljen. Den skal lukkes med try-with-resources, så den kommer tilbage i puljen
    public Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }

    // Lukker alle forbindelser, fx når testene er færdige
    public void close() {
        dataSource.close();
    }
}
