package services;

import entities.BomLine;
import entities.Order;
import entities.User;
import exceptions.DatabaseException;
import exceptions.ValidationException;
import persistence.MaterialMapper;
import persistence.OrderMapper;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// Forretningslogikken for ordrer: kundens forespørgsel, sælgerens tilbud og kundens oversigt
public class OrderService {

    private final OrderMapper orderMapper;
    private final MaterialMapper materialMapper;
    private final CarportValidator validator;
    private final OfferValidator offerValidator;
    private final BomCalculator bomCalculator;
    private final PriceCalculator priceCalculator;

    // Får sine hjælpeklasser udefra, så de kan udskiftes i test
    public OrderService(OrderMapper orderMapper, MaterialMapper materialMapper, CarportValidator validator,
                        OfferValidator offerValidator, BomCalculator bomCalculator, PriceCalculator priceCalculator) {
        this.orderMapper = orderMapper;
        this.materialMapper = materialMapper;
        this.validator = validator;
        this.offerValidator = offerValidator;
        this.bomCalculator = bomCalculator;
        this.priceCalculator = priceCalculator;
    }

    // Tjekker bredde og længde og returnerer dem som tal: [bredde, længde]
    public int[] validateDimensions(String width, String length) throws ValidationException {
        return new int[]{validator.parseWidth(width), validator.parseLength(length)};
    }

    // Sender en forespørgsel: tjekker målene igen, beregner styklisten og prisen og gemmer det hele som en ordre med status NY.
    // Kun kunder kan sende en forespørgsel
    public Order sendRequest(User customer, String width, String length) throws ValidationException, DatabaseException {
        if (customer == null || !customer.isCustomer()) {
            throw new ValidationException("user", "Kun kunder kan sende en forespørgsel");
        }
        int[] dimensions = validateDimensions(width, length);
        int widthCm = dimensions[0];
        int lengthCm = dimensions[1];

        List<BomLine> lines = bomCalculator.calculate(widthCm, lengthCm, materialMapper.findVariantsWithLength());
        BigDecimal costPrice = priceCalculator.costPrice(lines);
        BigDecimal salesPrice = priceCalculator.suggestedSalesPrice(costPrice);

        return orderMapper.createOrder(customer.getUserId(), widthCm, lengthCm, costPrice, salesPrice, lines);
    }

    // Henter en ordre til kunden. Kunden kan kun se sine egne ordrer, så en andens ordre giver null
    public Order findCustomerOrder(User customer, int orderId) throws DatabaseException {
        Order order = orderMapper.findById(orderId);
        if (order == null || customer == null || order.getCustomerId() != customer.getUserId()) {
            return null;
        }
        return order;
    }

    // Henter alle kundens egne ordrer til "Mine ordrer"
    public List<Order> findCustomerOrders(User customer) throws DatabaseException {
        return orderMapper.findByCustomer(customer.getUserId());
    }

    // Henter ordrer til sælgerens oversigt. status og search må være tomme. search finder kundens navn, email eller telefon
    public List<Order> findOrders(String status, String search) throws DatabaseException {
        String text = search == null ? "" : search.trim().toLowerCase();
        return orderMapper.findAll().stream()
                .filter(order -> status == null || status.isBlank() || order.getStatus().equals(status))
                .filter(order -> text.isEmpty() || matches(order.getCustomer(), text))
                .toList();
    }

    // Tæller ordrerne pr. status til statuskortene på sælgerens oversigt
    public Map<String, Long> countByStatus() throws DatabaseException {
        Map<String, Long> counts = new LinkedHashMap<>();
        for (String status : List.of(Order.NEW, Order.OFFER_SENT, Order.PAID, Order.REJECTED)) {
            counts.put(status, 0L);
        }
        for (Order order : orderMapper.findAll()) {
            counts.merge(order.getStatus(), 1L, Long::sum);
        }
        return counts;
    }

    // Henter en ordre til sælgeren. Returnerer null, hvis den ikke findes
    public Order findOrder(int orderId) throws DatabaseException {
        return orderMapper.findById(orderId);
    }

    // Henter ordrens stykliste
    public List<BomLine> findBomLines(int orderId) throws DatabaseException {
        return orderMapper.findBomLines(orderId);
    }

    // Den salgspris, Fog foreslår ud fra indkøbsprisen og 39 % dækningsgrad
    public BigDecimal suggestedSalesPrice(Order order) {
        return priceCalculator.suggestedSalesPrice(order.getCostPrice());
    }

    // Dækningsgraden i procent ved en given salgspris
    public BigDecimal coverageRatio(BigDecimal costPrice, BigDecimal salesPrice) {
        return priceCalculator.coverageRatio(costPrice, salesPrice);
    }

    // Sælgeren sender et tilbud. Prisen tjekkes, og ordren skal være NY.
    // Sælgeren bliver gemt på ordren, og status bliver TILBUD_SENDT
    public void sendOffer(User salesperson, int orderId, String salesPrice) throws ValidationException, DatabaseException {
        requireSalesperson(salesperson);
        BigDecimal price = offerValidator.parseSalesPrice(salesPrice);
        if (!orderMapper.sendOffer(orderId, salesperson.getUserId(), price)) {
            throw new ValidationException("status", "Der kan kun sendes tilbud på en ordre med status NY");
        }
    }

    // Sælgeren afviser en ordre, der er NY
    public void rejectOrder(User salesperson, int orderId) throws ValidationException, DatabaseException {
        requireSalesperson(salesperson);
        if (!orderMapper.reject(orderId)) {
            throw new ValidationException("status", "Kun en ordre med status NY kan afvises");
        }
    }

    // Kunden betaler et tilbud. Ordren skal være kundens egen og have status TILBUD_SENDT.
    // Er den allerede betalt, ændres intet, og kunden får en besked om det
    public void payOrder(User customer, int orderId) throws ValidationException, DatabaseException {
        if (customer == null || !customer.isCustomer()) {
            throw new ValidationException("user", "Kun kunder kan betale en ordre");
        }
        Order order = findCustomerOrder(customer, orderId);
        if (order == null) {
            throw new ValidationException("order", "Ordren findes ikke");
        }
        if (!orderMapper.pay(orderId, customer.getUserId())) {
            // Statussen hentes igen, så beskeden også passer, hvis ordren lige er blevet betalt i en anden fane
            Order current = orderMapper.findById(orderId);
            if (current != null && current.isPaid()) {
                throw new ValidationException("status", "Ordren er allerede betalt");
            }
            throw new ValidationException("status", "Ordren kan først betales, når Fog har sendt et tilbud");
        }
    }

    // Alle betalte ordrer til adminens liste over betalinger, nyeste først
    public List<Order> findPayments() throws DatabaseException {
        return orderMapper.findPaid();
    }

    // De bredder, kunden kan vælge
    public List<Integer> widthOptions() {
        return validator.widthOptions();
    }

    // De længder, kunden kan vælge
    public List<Integer> lengthOptions() {
        return validator.lengthOptions();
    }

    // Tjekker igen i servicen, at det er en sælger eller admin, selvom AccessController også gør det
    private void requireSalesperson(User user) throws ValidationException {
        if (user == null || !user.isSalesperson()) {
            throw new ValidationException("user", "Kun sælgere kan ændre ordrer");
        }
    }

    // Sand hvis søgeteksten står i kundens navn, email eller telefonnummer
    private boolean matches(User customer, String text) {
        return contains(customer.getName(), text) || contains(customer.getEmail(), text) || contains(customer.getPhone(), text);
    }

    // Sand hvis value indeholder text uden at se på store og små bogstaver
    private boolean contains(String value, String text) {
        return value != null && value.toLowerCase().contains(text);
    }
}
