package services;

import entities.Order;
import entities.User;
import exceptions.ValidationException;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import persistence.ConnectionPool;
import persistence.MaterialMapper;
import persistence.OrderMapper;
import persistence.TestDatabase;
import persistence.UserMapper;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

// Integrationstest af OrderService sammen med testdatabasen
class OrderServiceTest {

    private static ConnectionPool pool;
    private OrderService orderService;
    private OrderMapper orderMapper;
    private UserService userService;

    // Opretter forbindelsen til testdatabasen én gang
    @BeforeAll
    static void setUpPool() {
        pool = TestDatabase.createPool();
    }

    // Nulstiller databasen og laver nye services før hver test
    @BeforeEach
    void setUp() throws Exception {
        TestDatabase.reset(pool);
        orderMapper = new OrderMapper(pool);
        orderService = new OrderService(orderMapper, new MaterialMapper(pool), new CarportValidator(),
                new OfferValidator(), new BomCalculator(), new PriceCalculator());
        userService = new UserService(new UserMapper(pool), new UserValidator(), new PasswordHasher());
    }

    // Lukker forbindelserne, når alle tests er kørt
    @AfterAll
    static void tearDown() {
        pool.close();
    }

    // Opretter en kunde, der kan sende forespørgsler
    private User createCustomer() throws Exception {
        return userService.registerCustomer("Test Kunde", "kunde@test.dk", "12345678", "Testvej 1", "2100", "København Ø", "hemmelig1");
    }

    // US-2 AC-3: en forespørgsel på 600 x 780 gemmes med status NY og stykliste
    @Test
    void requestIsSavedWithStatusNewAndBom() throws Exception {
        User customer = createCustomer();

        Order order = orderService.sendRequest(customer, "600", "780");

        assertTrue(order.getOrderId() > 0);
        assertEquals(Order.NEW, order.getStatus());
        assertEquals(600, order.getWidthCm());
        assertEquals(780, order.getLengthCm());
        assertEquals(customer.getUserId(), order.getCustomerId());
        // Stolper, to linjer remme og spær
        assertEquals(4, orderMapper.countBomLines(order.getOrderId()));
        // 8 stolper x 3 m x 50 kr. + 2 x 3,6 m + 2 x 4,8 m remme x 40 kr. + 14 x 6 m spær x 40 kr. med de fiktive priser
        assertEquals(new BigDecimal("5232.00"), order.getCostPrice());
        assertEquals(new BigDecimal("8577.05"), order.getSalesPrice());
    }

    // US-2 AC-4: en længde på 9999 cm gemmer ingen ordre
    @Test
    void invalidLengthSavesNoOrder() throws Exception {
        User customer = createCustomer();

        ValidationException e = assertThrows(ValidationException.class,
                () -> orderService.sendRequest(customer, "600", "9999"));

        assertEquals("Længden skal være mellem 480 og 780 cm", e.getMessage());
        assertEquals(0, orderMapper.countOrders());
    }

    // US-4 AC-3: et tilbud på 17.000 kr. giver status TILBUD_SENDT, prisen gemmes, og sælgeren står på ordren.
    // Et nyt tilbud på samme ordre bliver afvist, fordi den ikke længere er NY
    @Test
    void offerIsSavedWithSalesperson() throws Exception {
        Order order = orderService.sendRequest(createCustomer(), "600", "780");
        User salesperson = new UserMapper(pool).findByEmail("saelger@fog.dk");

        orderService.sendOffer(salesperson, order.getOrderId(), "17000");

        Order updated = orderService.findOrder(order.getOrderId());
        assertEquals(Order.OFFER_SENT, updated.getStatus());
        assertEquals(new BigDecimal("17000.00"), updated.getSalesPrice());
        assertEquals("Demo Sælger", updated.getSalespersonName());
        assertNotNull(updated.getOfferSentAt());
        assertThrows(ValidationException.class, () -> orderService.sendOffer(salesperson, order.getOrderId(), "16000"));
    }

    // US-4 AC-4 og AC-5: en pris på 0 ændrer ikke ordren, og "Afvis" giver status AFVIST
    @Test
    void invalidPriceChangesNothingAndRejectWorks() throws Exception {
        Order order = orderService.sendRequest(createCustomer(), "600", "780");
        User salesperson = new UserMapper(pool).findByEmail("saelger@fog.dk");

        assertThrows(ValidationException.class, () -> orderService.sendOffer(salesperson, order.getOrderId(), "0"));
        assertEquals(Order.NEW, orderService.findOrder(order.getOrderId()).getStatus());

        orderService.rejectOrder(salesperson, order.getOrderId());
        assertEquals(Order.REJECTED, orderService.findOrder(order.getOrderId()).getStatus());
    }

    // US-5 AC-1 og AC-4: en kunde ser sine egne to ordrer og ingen fra andre. En ny kunde har ingen ordrer
    @Test
    void customerSeesOnlyOwnOrders() throws Exception {
        User customer = createCustomer();
        User other = userService.registerCustomer("Anden Kunde", "anden@test.dk", "87654321", "Testvej 2", "2100", "København Ø", "hemmelig2");
        orderService.sendRequest(customer, "600", "780");
        orderService.sendRequest(customer, "300", "480");

        assertEquals(2, orderService.findCustomerOrders(customer).size());
        assertTrue(orderService.findCustomerOrders(other).isEmpty());
    }
}
