package entities;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// En ordre: kundens forespørgsel på en carport med mål, status og priser
public class Order {

    public static final String NEW = "NY";

    private final int orderId;
    private final int customerId;
    private final String status;
    private final LocalDateTime createdAt;
    private final int widthCm;
    private final int lengthCm;
    private final BigDecimal costPrice;
    private final BigDecimal salesPrice;

    // Opretter en ordre med alle oplysninger fra databasen
    public Order(int orderId, int customerId, String status, LocalDateTime createdAt,
                 int widthCm, int lengthCm, BigDecimal costPrice, BigDecimal salesPrice) {
        this.orderId = orderId;
        this.customerId = customerId;
        this.status = status;
        this.createdAt = createdAt;
        this.widthCm = widthCm;
        this.lengthCm = lengthCm;
        this.costPrice = costPrice;
        this.salesPrice = salesPrice;
    }

    // Ordrenummeret, som kunden ser på kvitteringen
    public int getOrderId() {
        return orderId;
    }

    // Id på kunden, der har sendt forespørgslen
    public int getCustomerId() {
        return customerId;
    }

    // Status: NY, TILBUD_SENDT, BETALT eller AFVIST
    public String getStatus() {
        return status;
    }

    // Tidspunktet forespørgslen blev sendt
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    // Carportens bredde i cm
    public int getWidthCm() {
        return widthCm;
    }

    // Carportens længde i cm
    public int getLengthCm() {
        return lengthCm;
    }

    // Summen af styklistens linjer
    public BigDecimal getCostPrice() {
        return costPrice;
    }

    // Salgsprisen. Ved en ny forespørgsel er det den foreslåede pris
    public BigDecimal getSalesPrice() {
        return salesPrice;
    }
}
