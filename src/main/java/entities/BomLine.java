package entities;

import java.math.BigDecimal;
import java.math.RoundingMode;

// En linje i styklisten: hvilket materiale, hvor mange og hvad det skal bruges til
public class BomLine {

    private final MaterialVariant variant;
    private final int quantity;
    private final String instruction;

    // Opretter en linje med materiale, antal og brugsanvisning
    public BomLine(MaterialVariant variant, int quantity, String instruction) {
        this.variant = variant;
        this.quantity = quantity;
        this.instruction = instruction;
    }

    // Materialet i den længde, der skal bruges
    public MaterialVariant getVariant() {
        return variant;
    }

    // Antal stk
    public int getQuantity() {
        return quantity;
    }

    // Hvad materialet skal bruges til, fx "Remme i begge sider"
    public String getInstruction() {
        return instruction;
    }

    // Linjens pris. Træ: antal x længde i meter x meterpris. Ellers antal x stykpris
    public BigDecimal getLinePrice() {
        BigDecimal price = variant.getPrice().multiply(BigDecimal.valueOf(quantity));
        if (variant.isPricePerMeter()) {
            BigDecimal meters = BigDecimal.valueOf(variant.getLengthCm()).divide(BigDecimal.valueOf(100));
            price = price.multiply(meters);
        }
        return price.setScale(2, RoundingMode.HALF_UP);
    }
}
