package persistence;

import entities.MaterialVariant;
import exceptions.DatabaseException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// Al SQL for materialer og deres længder
public class MaterialMapper {

    private final ConnectionPool connectionPool;

    // Får forbindelsespuljen udefra, så testene kan bruge en testdatabase
    public MaterialMapper(ConnectionPool connectionPool) {
        this.connectionPool = connectionPool;
    }

    // Henter alle materialer, der har en længde, med kategori og pris. Beslag uden længde kommer ikke med
    public List<MaterialVariant> findVariantsWithLength() throws DatabaseException {
        String sql = "SELECT v.variant_id, c.name AS category, m.description, m.unit, m.price, c.price_per_meter, v.length_cm " +
                "FROM material_variant v " +
                "JOIN material m ON m.material_id = v.material_id " +
                "JOIN material_category c ON c.category_id = m.category_id " +
                "WHERE v.length_cm IS NOT NULL " +
                "ORDER BY c.name, v.length_cm";

        try (Connection connection = connectionPool.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<MaterialVariant> variants = new ArrayList<>();
            while (rs.next()) {
                variants.add(new MaterialVariant(
                        rs.getInt("variant_id"),
                        rs.getString("category"),
                        rs.getString("description"),
                        rs.getString("unit"),
                        rs.getBigDecimal("price"),
                        rs.getBoolean("price_per_meter"),
                        rs.getInt("length_cm")));
            }
            return variants;
        } catch (SQLException e) {
            throw new DatabaseException("Materialerne kunne ikke hentes", e);
        }
    }
}
