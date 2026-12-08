package entities;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// En ordre: kundens forespørgsel på en carport med mål, status, priser og hvem der har givet tilbuddet
public class Order {

    public static final String NEW = "NY";
    public static final String OFFER_SENT = "TILBUD_SENDT";
    public static final String PAID = "BETALT";
    public static final String REJECTED = "AFVIST";

    private final int orderId;
    private final User customer;
    private final String status;
    private final LocalDateTime createdAt;
    private final int widthCm;
    private final int lengthCm;
    private final BigDecimal costPrice;
    private final BigDecimal salesPrice;
    private final String salespersonName;
    private final LocalDateTime offerSentAt;
    private final LocalDateTime paidAt;

    // Opretter en ordre med alle oplysninger fra databasen. salespersonName, offerSentAt og paidAt er null,
    // indtil der er sendt et tilbud eller betalt
    public Order(int orderId, User customer, String status, LocalDateTime createdAt, int widthCm, int lengthCm,
                 BigDecimal costPrice, BigDecimal salesPrice, String salespersonName,
                 LocalDateTime offerSentAt, LocalDateTime paidAt) {
        this.orderId = orderId;
        this.customer = customer;
        this.status = status;
        this.createdAt = createdAt;
        this.widthCm = widthCm;
        this.lengthCm = lengthCm;
        this.costPrice = costPrice;
        this.salesPrice = salesPrice;
        this.salespersonName = salespersonName;
        this.offerSentAt = offerSentAt;
        this.paidAt = paidAt;
    }

    // Ordrenummeret, som kunden ser på kvitteringen
    public int getOrderId() {
        return orderId;
    }

    // Kunden, der har sendt forespørgslen, med navn og telefonnummer til sælgeren
    public User getCustomer() {
        return customer;
    }

    // Id på kunden, så servicen kan tjekke, at kunden kun ser sine egne ordrer
    public int getCustomerId() {
        return customer.getUserId();
    }

    // Status: NY, TILBUD_SENDT, BETALT eller AFVIST
    public String getStatus() {
        return status;
    }

    // Status skrevet som almindelig tekst til siderne
    public String getStatusText() {
        return switch (status) {
            case NEW -> "Ny";
            case OFFER_SENT -> "Tilbud sendt";
            case PAID -> "Betalt";
            case REJECTED -> "Afvist";
            default -> status;
        };
    }

    // Sand hvis ordren venter på et tilbud
    public boolean isNew() {
        return NEW.equals(status);
    }

    // Sand hvis kunden har fået et tilbud, men ikke har betalt
    public boolean isOfferSent() {
        return OFFER_SENT.equals(status);
    }

    // Sand hvis kunden har betalt
    public boolean isPaid() {
        return PAID.equals(status);
    }

    // Sand hvis Fog har afvist forespørgslen
    public boolean isRejected() {
        return REJECTED.equals(status);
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

    // Summen af styklistens linjer. Må kun vises for sælger og admin
    public BigDecimal getCostPrice() {
        return costPrice;
    }

    // Salgsprisen. Ved en ny forespørgsel er det den foreslåede pris
    public BigDecimal getSalesPrice() {
        return salesPrice;
    }

    // Navnet på sælgeren, der sendte tilbuddet, eller null
    public String getSalespersonName() {
        return salespersonName;
    }

    // Tidspunktet tilbuddet blev sendt, eller null
    public LocalDateTime getOfferSentAt() {
        return offerSentAt;
    }

    // Tidspunktet kunden betalte, eller null
    public LocalDateTime getPaidAt() {
        return paidAt;
    }
}
