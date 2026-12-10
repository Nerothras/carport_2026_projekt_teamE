package entities;

import java.math.BigDecimal;

// Et materiale med beskrivelse og pris, som admin kan rette. Prisen gælder alle materialets længder
public class Material {

    private final int materialId;
    private final String category;
    private final String description;
    private final String unit;
    private final BigDecimal price;
    private final boolean pricePerMeter;

    // Opretter et materiale med alle oplysninger fra databasen
    public Material(int materialId, String category, String description, String unit,
                    BigDecimal price, boolean pricePerMeter) {
        this.materialId = materialId;
        this.category = category;
        this.description = description;
        this.unit = unit;
        this.price = price;
        this.pricePerMeter = pricePerMeter;
    }

    // Materialets id fra databasen
    public int getMaterialId() {
        return materialId;
    }

    // Kategoriens navn, fx stolpe eller understern
    public String getCategory() {
        return category;
    }

    // Beskrivelse af materialet, fx 97x97 mm trykimp. stolpe
    public String getDescription() {
        return description;
    }

    // Enheden, materialet sælges i, fx stk
    public String getUnit() {
        return unit;
    }

    // Meterprisen for træ eller stykprisen for beslag
    public BigDecimal getPrice() {
        return price;
    }

    // Sand hvis prisen er pr. meter og ikke pr. stk
    public boolean isPricePerMeter() {
        return pricePerMeter;
    }
}
