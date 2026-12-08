package persistence;

import entities.BomLine;
import entities.Order;
import exceptions.DatabaseException;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

// Al SQL for ordrer og deres stykliste
public class OrderMapper {

    private static final String SELECT_ORDER =
            "SELECT o.order_id, o.customer_id, s.name AS status, o.created_at, o.width_cm, o.length_cm, " +
            "o.cost_price, o.sales_price " +
            "FROM orders o " +
            "JOIN order_status s ON s.status_id = o.status_id ";

    private final ConnectionPool connectionPool;

    // Får forbindelsespuljen udefra, så testene kan bruge en testdatabase
    public OrderMapper(ConnectionPool connectionPool) {
        this.connectionPool = connectionPool;
    }

    // Gemmer en ny ordre med status NY og hele dens stykliste.
    // Det sker i én transaktion, så der aldrig ligger en ordre uden stykliste, hvis noget fejler halvvejs
    public Order createOrder(int customerId, int widthCm, int lengthCm, BigDecimal costPrice,
                             BigDecimal salesPrice, List<BomLine> lines) throws DatabaseException {
        String insertOrder = "INSERT INTO orders (customer_id, status_id, width_cm, length_cm, cost_price, sales_price) " +
                "VALUES (?, (SELECT status_id FROM order_status WHERE name = ?), ?, ?, ?, ?) RETURNING order_id";
        String insertLine = "INSERT INTO bom_line (order_id, variant_id, quantity, instruction) VALUES (?, ?, ?, ?)";

        try (Connection connection = connectionPool.getConnection()) {
            connection.setAutoCommit(false);
            try {
                int orderId;
                try (PreparedStatement ps = connection.prepareStatement(insertOrder)) {
                    ps.setInt(1, customerId);
                    ps.setString(2, Order.NEW);
                    ps.setInt(3, widthCm);
                    ps.setInt(4, lengthCm);
                    ps.setBigDecimal(5, costPrice);
                    ps.setBigDecimal(6, salesPrice);
                    try (ResultSet rs = ps.executeQuery()) {
                        rs.next();
                        orderId = rs.getInt("order_id");
                    }
                }

                // Alle linjer sendes til databasen på én gang med addBatch
                try (PreparedStatement ps = connection.prepareStatement(insertLine)) {
                    for (BomLine line : lines) {
                        ps.setInt(1, orderId);
                        ps.setInt(2, line.getVariant().getVariantId());
                        ps.setInt(3, line.getQuantity());
                        ps.setString(4, line.getInstruction());
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }

                connection.commit();
                return findById(connection, orderId);
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Forespørgslen kunne ikke gemmes", e);
        }
    }

    // Finder en ordre ud fra ordrenummeret. Returnerer null, hvis den ikke findes
    public Order findById(int orderId) throws DatabaseException {
        try (Connection connection = connectionPool.getConnection()) {
            return findById(connection, orderId);
        } catch (SQLException e) {
            throw new DatabaseException("Ordren kunne ikke hentes", e);
        }
    }

    // Tæller linjerne i en ordres stykliste
    public int countBomLines(int orderId) throws DatabaseException {
        try (Connection connection = connectionPool.getConnection();
             PreparedStatement ps = connection.prepareStatement("SELECT COUNT(*) FROM bom_line WHERE order_id = ?")) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Styklisten kunne ikke tælles", e);
        }
    }

    // Tæller alle ordrer, så testene kan se, at en forkert forespørgsel ikke blev gemt
    public int countOrders() throws DatabaseException {
        try (Connection connection = connectionPool.getConnection();
             PreparedStatement ps = connection.prepareStatement("SELECT COUNT(*) FROM orders");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        } catch (SQLException e) {
            throw new DatabaseException("Ordrerne kunne ikke tælles", e);
        }
    }

    // Henter en ordre på en forbindelse, der allerede er åben
    private Order findById(Connection connection, int orderId) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(SELECT_ORDER + "WHERE o.order_id = ?")) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? toOrder(rs) : null;
            }
        }
    }

    // Laver en række fra databasen om til et Order-objekt
    private Order toOrder(ResultSet rs) throws SQLException {
        return new Order(
                rs.getInt("order_id"),
                rs.getInt("customer_id"),
                rs.getString("status"),
                rs.getTimestamp("created_at").toLocalDateTime(),
                rs.getInt("width_cm"),
                rs.getInt("length_cm"),
                rs.getBigDecimal("cost_price"),
                rs.getBigDecimal("sales_price"));
    }
}
