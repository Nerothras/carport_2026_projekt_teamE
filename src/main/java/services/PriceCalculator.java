package services;

import entities.BomLine;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

// Beregner indkøbspris og foreslået salgspris ud fra styklisten
public class PriceCalculator {

    // Fogs standard-dækningsgrad på 39 %
    public static final BigDecimal DEFAULT_MARGIN = new BigDecimal("0.39");

    // Indkøbsprisen er summen af alle linjer i styklisten
    public BigDecimal costPrice(List<BomLine> lines) {
        BigDecimal total = BigDecimal.ZERO;
        for (BomLine line : lines) {
            total = total.add(line.getLinePrice());
        }
        return total.setScale(2, RoundingMode.HALF_UP);
    }

    // Foreslået salgspris = indkøbspris / (1 - 0,39), rundet til hele øre
    public BigDecimal suggestedSalesPrice(BigDecimal costPrice) {
        return costPrice.divide(BigDecimal.ONE.subtract(DEFAULT_MARGIN), 2, RoundingMode.HALF_UP);
    }

    // Dækningsgrad i procent med én decimal: (salg - indkøb) / salg x 100
    public BigDecimal coverageRatio(BigDecimal costPrice, BigDecimal salesPrice) {
        return salesPrice.subtract(costPrice)
                .multiply(BigDecimal.valueOf(100))
                .divide(salesPrice, 1, RoundingMode.HALF_UP);
    }
}
