package services;

import entities.BomLine;
import entities.MaterialVariant;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// Unit-test af indkøbspris og foreslået salgspris
class PriceCalculatorTest {

    private final PriceCalculator calculator = new PriceCalculator();

    // US-3 AC-9: 8 stolper i 300 cm til 50 kr. pr. meter koster 1.200 kr., og indkøbsprisen er summen af linjerne
    @Test
    void costPriceIsSumOfLines() {
        MaterialVariant post = new MaterialVariant(1, "stolpe", "97x97 mm trykimp. stolpe", "stk", new BigDecimal("50.00"), true, 300);
        MaterialVariant rafter = new MaterialVariant(2, "spær", "45x195 mm spærtræ ubh.", "stk", new BigDecimal("40.00"), true, 600);
        BomLine posts = new BomLine(post, 8, "Stolper");
        BomLine rafters = new BomLine(rafter, 14, "Spær");

        assertEquals(new BigDecimal("1200.00"), posts.getLinePrice());
        assertEquals(new BigDecimal("4560.00"), calculator.costPrice(List.of(posts, rafters)));
    }

    // US-4: en indkøbspris på 11.000 kr. giver en foreslået salgspris på 18.032,79 kr.
    @Test
    void suggestedSalesPriceUses39PercentMargin() {
        assertEquals(new BigDecimal("18032.79"), calculator.suggestedSalesPrice(new BigDecimal("11000.00")));
    }
}
