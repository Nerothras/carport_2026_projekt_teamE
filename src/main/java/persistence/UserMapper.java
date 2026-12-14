package persistence;

import entities.User;
import exceptions.DatabaseException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// Al SQL for brugere. Alle forespørgsler bruger PreparedStatement, så der ikke kan laves SQL-injection
public class UserMapper {

    private static final String SELECT_USER =
            "SELECT u.user_id, r.name AS role, u.email, u.name, u.phone, u.address, u.zip, z.city " +
            "FROM users u " +
            "JOIN role r ON r.role_id = u.role_id " +
            "LEFT JOIN zip_code z ON z.zip = u.zip ";

    private final ConnectionPool connectionPool;

    // Får forbindelsespuljen udefra, så testene kan bruge en testdatabase
    public UserMapper(ConnectionPool connectionPool) {
        this.connectionPool = connectionPool;
    }

    // Gemmer en ny bruger og returnerer den med det id, databasen har givet den.
    // Postnummer og bruger gemmes i én transaktion, så der ikke ligger halve data, hvis noget fejler
    public User createUser(String role, String email, String passwordHash, String name,
                           String phone, String address, Integer zip, String city) throws DatabaseException {
        String insertZip = "INSERT INTO zip_code (zip, city) VALUES (?, ?) ON CONFLICT (zip) DO NOTHING";
        String insertUser = "INSERT INTO users (role_id, email, password_hash, name, phone, address, zip) " +
                "VALUES ((SELECT role_id FROM role WHERE name = ?), ?, ?, ?, ?, ?, ?) RETURNING user_id";

        try (Connection connection = connectionPool.getConnection()) {
            connection.setAutoCommit(false);
            try {
                if (zip != null) {
                    try (PreparedStatement ps = connection.prepareStatement(insertZip)) {
                        ps.setInt(1, zip);
                        ps.setString(2, city);
                        ps.executeUpdate();
                    }
                }

                int userId;
                try (PreparedStatement ps = connection.prepareStatement(insertUser)) {
                    ps.setString(1, role);
                    ps.setString(2, email);
                    ps.setString(3, passwordHash);
                    ps.setString(4, name);
                    ps.setString(5, phone);
                    ps.setString(6, address);
                    if (zip != null) {
                        ps.setInt(7, zip);
                    } else {
                        ps.setNull(7, java.sql.Types.INTEGER);
                    }
                    try (ResultSet rs = ps.executeQuery()) {
                        rs.next();
                        userId = rs.getInt("user_id");
                    }
                }

                connection.commit();
                return findById(connection, userId);
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Brugeren kunne ikke gemmes", e);
        }
    }

    // Finder en bruger ud fra email. Returnerer null, hvis der ikke findes en bruger med den email
    public User findByEmail(String email) throws DatabaseException {
        try (Connection connection = connectionPool.getConnection();
             PreparedStatement ps = connection.prepareStatement(SELECT_USER + "WHERE u.email = ?")) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? toUser(rs) : null;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Brugeren kunne ikke hentes", e);
        }
    }

    // Henter alle sælgere og admins til adminens liste over medarbejdere, sorteret efter navn
    public List<User> findEmployees() throws DatabaseException {
        String sql = SELECT_USER + "WHERE r.name IN (?, ?) ORDER BY u.name";

        try (Connection connection = connectionPool.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, User.SALESPERSON);
            ps.setString(2, User.ADMIN);
            try (ResultSet rs = ps.executeQuery()) {
                List<User> users = new ArrayList<>();
                while (rs.next()) {
                    users.add(toUser(rs));
                }
                return users;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Medarbejderne kunne ikke hentes", e);
        }
    }

    // Henter den gemte hash af passwordet, så servicen kan tjekke et login. Returnerer null, hvis emailen ikke findes
    public String findPasswordHash(String email) throws DatabaseException {
        try (Connection connection = connectionPool.getConnection();
             PreparedStatement ps = connection.prepareStatement("SELECT password_hash FROM users WHERE email = ?")) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString("password_hash") : null;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Login kunne ikke tjekkes", e);
        }
    }

    // Henter en bruger ud fra id på en forbindelse, der allerede er åben
    private User findById(Connection connection, int userId) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(SELECT_USER + "WHERE u.user_id = ?")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return toUser(rs);
            }
        }
    }

    // Laver en række fra databasen om til et User-objekt
    private User toUser(ResultSet rs) throws SQLException {
        int zip = rs.getInt("zip");
        Integer zipOrNull = rs.wasNull() ? null : zip;
        return new User(
                rs.getInt("user_id"),
                rs.getString("role"),
                rs.getString("email"),
                rs.getString("name"),
                rs.getString("phone"),
                rs.getString("address"),
                zipOrNull,
                rs.getString("city"));
    }
}
