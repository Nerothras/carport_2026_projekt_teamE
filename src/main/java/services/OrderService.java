package services;

import entities.BomLine;
import entities.Order;
import entities.User;
import exceptions.DatabaseException;
import exceptions.ValidationException;
import persistence.MaterialMapper;
import persistence.OrderMapper;

import java.math.BigDecimal;
import java.util.List;

// Forretningslogikken for forespørgsler: tjek af mål, beregning af stykliste og pris, og gem af ordren
public class OrderService {

    private final OrderMapper orderMapper;
    private final MaterialMapper materialMapper;
    private final CarportValidator validator;
    private final BomCalculator bomCalculator;
    private final PriceCalculator priceCalculator;

    // Får sine hjælpeklasser udefra, så de kan udskiftes i test
    public OrderService(OrderMapper orderMapper, MaterialMapper materialMapper, CarportValidator validator,
                        BomCalculator bomCalculator, PriceCalculator priceCalculator) {
        this.orderMapper = orderMapper;
        this.materialMapper = materialMapper;
        this.validator = validator;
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

    // Henter en ordre til kundens kvittering. Kunden kan kun se sine egne ordrer
    public Order findCustomerOrder(User customer, int orderId) throws DatabaseException {
        Order order = orderMapper.findById(orderId);
        if (order == null || customer == null || order.getCustomerId() != customer.getUserId()) {
            return null;
        }
        return order;
    }

    // De bredder, kunden kan vælge
    public List<Integer> widthOptions() {
        return validator.widthOptions();
    }

    // De længder, kunden kan vælge
    public List<Integer> lengthOptions() {
        return validator.lengthOptions();
    }
}
