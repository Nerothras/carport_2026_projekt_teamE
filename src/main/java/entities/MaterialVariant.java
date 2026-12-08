package entities;

import java.math.BigDecimal;

// Et materiale i en bestemt længde, fx en stolpe på 300 cm, med den pris der står på materialet
public class MaterialVariant {

    private final int variantId;
    private final String category;
    private final String description;
    private final String unit;
    private final BigDecimal price;
    private final boolean pricePerMeter;
    private final int lengthCm;

    // Opretter en variant med alle oplysninger fra databasen
    public MaterialVariant(int variantId, String category, String description, String unit,
                           BigDecimal price, boolean pricePerMeter, int lengthCm) {
        this.variantId = variantId;
        this.category = category;
        this.description = description;
        this.unit = unit;
        this.price = price;
        this.pricePerMeter = pricePerMeter;
        this.lengthCm = lengthCm;
    }

    // Variantens id fra databasen, som gemmes på styklistelinjen
    public int getVariantId() {
        return variantId;
    }

    // Kategoriens navn, fx stolpe, rem eller spær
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

    // Længden i cm
    public int getLengthCm() {
        return lengthCm;
    }
}
