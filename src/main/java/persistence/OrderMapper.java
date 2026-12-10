package persistence;

import entities.BomLine;
import entities.MaterialVariant;
import entities.Order;
import entities.User;
import exceptions.DatabaseException;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// Al SQL for ordrer og deres stykliste
public class OrderMapper {

    // Henter ordren med kunden og sælgerens navn. Sælgeren er LEFT JOIN, fordi en ny ordre ikke har nogen sælger endnu
    private static final String SELECT_ORDER =
            "SELECT o.order_id, s.name AS status, o.created_at, o.width_cm, o.length_cm, " +
            "o.cost_price, o.sales_price, o.offer_sent_at, o.paid_at, " +
            "c.user_id AS customer_id, c.email AS customer_email, c.name AS customer_name, " +
            "c.phone AS customer_phone, c.address AS customer_address, c.zip AS customer_zip, z.city AS customer_city, " +
            "sp.name AS salesperson_name " +
            "FROM orders o " +
            "JOIN order_status s ON s.status_id = o.status_id " +
            "JOIN users c ON c.user_id = o.customer_id " +
            "LEFT JOIN zip_code z ON z.zip = c.zip " +
            "LEFT JOIN users sp ON sp.user_id = o.salesperson_id ";

    // Nyeste ordre først
    private static final String NEWEST_FIRST = "ORDER BY o.created_at DESC, o.order_id DESC";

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
        String insertLine = "INSERT INTO bom_line (order_id, variant_id, quantity, instruction, price) VALUES (?, ?, ?, ?, ?)";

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
                        // Materialets pris lige nu gemmes på linjen, så linjen ikke ændrer sig, hvis prisen rettes senere
                        ps.setBigDecimal(5, line.getVariant().getPrice());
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

    // Henter alle ordrer til sælgerens oversigt, nyeste først
    public List<Order> findAll() throws DatabaseException {
        try (Connection connection = connectionPool.getConnection();
             PreparedStatement ps = connection.prepareStatement(SELECT_ORDER + NEWEST_FIRST)) {
            return toOrders(ps);
        } catch (SQLException e) {
            throw new DatabaseException("Ordrerne kunne ikke hentes", e);
        }
    }

    // Henter én kundes ordrer, nyeste først. Andre kunders ordrer kommer aldrig med
    public List<Order> findByCustomer(int customerId) throws DatabaseException {
        try (Connection connection = connectionPool.getConnection();
             PreparedStatement ps = connection.prepareStatement(SELECT_ORDER + "WHERE o.customer_id = ? " + NEWEST_FIRST)) {
            ps.setInt(1, customerId);
            return toOrders(ps);
        } catch (SQLException e) {
            throw new DatabaseException("Dine ordrer kunne ikke hentes", e);
        }
    }

    // Henter styklisten for en ordre med materiale og længde. Prisen er den, der stod på linjen, da ordren blev beregnet,
    // og ikke materialets pris i dag
    public List<BomLine> findBomLines(int orderId) throws DatabaseException {
        String sql = "SELECT b.quantity, b.instruction, b.price, v.variant_id, c.name AS category, m.description, m.unit, " +
                "c.price_per_meter, v.length_cm " +
                "FROM bom_line b " +
                "JOIN material_variant v ON v.variant_id = b.variant_id " +
                "JOIN material m ON m.material_id = v.material_id " +
                "JOIN material_category c ON c.category_id = m.category_id " +
                "WHERE b.order_id = ? " +
                "ORDER BY b.bom_line_id";

        try (Connection connection = connectionPool.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                List<BomLine> lines = new ArrayList<>();
                while (rs.next()) {
                    MaterialVariant variant = new MaterialVariant(
                            rs.getInt("variant_id"),
                            rs.getString("category"),
                            rs.getString("description"),
                            rs.getString("unit"),
                            rs.getBigDecimal("price"),
                            rs.getBoolean("price_per_meter"),
                            rs.getInt("length_cm"));
                    lines.add(new BomLine(variant, rs.getInt("quantity"), rs.getString("instruction")));
                }
                return lines;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Styklisten kunne ikke hentes", e);
        }
    }

    // Gemmer tilbuddet: ny salgspris, sælgeren og tidspunktet, og status bliver TILBUD_SENDT.
    // WHERE tjekker, at ordren stadig er NY, så to sælgere ikke kan sende tilbud på samme ordre.
    // Returnerer false, hvis ordren ikke findes eller ikke er NY
    public boolean sendOffer(int orderId, int salespersonId, BigDecimal salesPrice) throws DatabaseException {
        String sql = "UPDATE orders SET sales_price = ?, salesperson_id = ?, offer_sent_at = NOW(), " +
                "status_id = (SELECT status_id FROM order_status WHERE name = ?) " +
                "WHERE order_id = ? AND status_id = (SELECT status_id FROM order_status WHERE name = ?)";

        try (Connection connection = connectionPool.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setBigDecimal(1, salesPrice);
            ps.setInt(2, salespersonId);
            ps.setString(3, Order.OFFER_SENT);
            ps.setInt(4, orderId);
            ps.setString(5, Order.NEW);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new DatabaseException("Tilbuddet kunne ikke gemmes", e);
        }
    }

    // Afviser en ordre, der stadig er NY. Returnerer false, hvis ordren ikke findes eller ikke er NY
    public boolean reject(int orderId) throws DatabaseException {
        String sql = "UPDATE orders SET status_id = (SELECT status_id FROM order_status WHERE name = ?) " +
                "WHERE order_id = ? AND status_id = (SELECT status_id FROM order_status WHERE name = ?)";

        try (Connection connection = connectionPool.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, Order.REJECTED);
            ps.setInt(2, orderId);
            ps.setString(3, Order.NEW);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new DatabaseException("Ordren kunne ikke afvises", e);
        }
    }

    // Kunden betaler et tilbud: status bliver BETALT, og tidspunktet gemmes.
    // WHERE tjekker, at ordren er kundens egen og har status TILBUD_SENDT, så en ordre kun kan betales én gang.
    // Returnerer false, hvis det ikke er tilfældet
    public boolean pay(int orderId, int customerId) throws DatabaseException {
        String sql = "UPDATE orders SET paid_at = NOW(), " +
                "status_id = (SELECT status_id FROM order_status WHERE name = ?) " +
                "WHERE order_id = ? AND customer_id = ? " +
                "AND status_id = (SELECT status_id FROM order_status WHERE name = ?)";

        try (Connection connection = connectionPool.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, Order.PAID);
            ps.setInt(2, orderId);
            ps.setInt(3, customerId);
            ps.setString(4, Order.OFFER_SENT);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new DatabaseException("Betalingen kunne ikke gemmes", e);
        }
    }

    // Henter alle betalte ordrer til adminens liste over betalinger, nyeste betaling først
    public List<Order> findPaid() throws DatabaseException {
        String sql = SELECT_ORDER + "WHERE s.name = ? ORDER BY o.paid_at DESC, o.order_id DESC";

        try (Connection connection = connectionPool.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, Order.PAID);
            return toOrders(ps);
        } catch (SQLException e) {
            throw new DatabaseException("Betalingerne kunne ikke hentes", e);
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

    // Kører forespørgslen og laver alle rækker om til Order-objekter
    private List<Order> toOrders(PreparedStatement ps) throws SQLException {
        try (ResultSet rs = ps.executeQuery()) {
            List<Order> orders = new ArrayList<>();
            while (rs.next()) {
                orders.add(toOrder(rs));
            }
            return orders;
        }
    }

    // Laver en række fra databasen om til et Order-objekt med kunden
    private Order toOrder(ResultSet rs) throws SQLException {
        int zip = rs.getInt("customer_zip");
        Integer zipOrNull = rs.wasNull() ? null : zip;
        User customer = new User(
                rs.getInt("customer_id"),
                User.CUSTOMER,
                rs.getString("customer_email"),
                rs.getString("customer_name"),
                rs.getString("customer_phone"),
                rs.getString("customer_address"),
                zipOrNull,
                rs.getString("customer_city"));

        return new Order(
                rs.getInt("order_id"),
                customer,
                rs.getString("status"),
                rs.getTimestamp("created_at").toLocalDateTime(),
                rs.getInt("width_cm"),
                rs.getInt("length_cm"),
                rs.getBigDecimal("cost_price"),
                rs.getBigDecimal("sales_price"),
                rs.getString("salesperson_name"),
                toDateTime(rs.getTimestamp("offer_sent_at")),
                toDateTime(rs.getTimestamp("paid_at")));
    }

    // Laver et tidspunkt fra databasen om til LocalDateTime. Er feltet tomt, returneres null
    private LocalDateTime toDateTime(Timestamp timestamp) {
        return timestamp == null ? null : timestamp.toLocalDateTime();
    }
}
