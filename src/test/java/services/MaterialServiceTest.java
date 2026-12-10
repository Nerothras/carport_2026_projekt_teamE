package services;

import entities.Material;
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

// Integrationstest af adminens rettelse af materialepriser sammen med testdatabasen
class MaterialServiceTest {

    private static ConnectionPool pool;
    private MaterialService materialService;
    private OrderService orderService;
    private UserService userService;
    private User admin;
    private Material post;

    // Opretter forbindelsen til testdatabasen én gang
    @BeforeAll
    static void setUpPool() {
        pool = TestDatabase.createPool();
    }

    // Nulstiller databasen og henter admin og stolpen før hver test
    @BeforeEach
    void setUp() throws Exception {
        TestDatabase.reset(pool);
        MaterialMapper materialMapper = new MaterialMapper(pool);
        materialService = new MaterialService(materialMapper, new MaterialValidator());
        orderService = new OrderService(new OrderMapper(pool), materialMapper, new CarportValidator(),
                new OfferValidator(), new BomCalculator(), new PriceCalculator());
        userService = new UserService(new UserMapper(pool), new UserValidator(), new PasswordHasher());
        admin = new UserMapper(pool).findByEmail("admin@fog.dk");
        post = findMaterial(BomCalculator.POST);
    }

    // Lukker forbindelserne, når alle tests er kørt
    @AfterAll
    static void tearDown() {
        pool.close();
    }

    // Finder materialet i en kategori, som det står i databasen lige nu
    private Material findMaterial(String category) throws Exception {
        return materialService.findAll().stream()
                .filter(material -> material.getCategory().equals(category))
                .findFirst()
                .orElseThrow();
    }

    // US-7 AC-1 og AC-2: en ny meterpris på stolpen bliver gemt og bruges til nye forespørgsler,
    // mens en ordre fra før ændringen beholder sin indkøbspris, og dens styklistelinjer stadig summer til den
    @Test
    void newPriceIsUsedForNewRequestsOnly() throws Exception {
        User customer = userService.registerCustomer("Test Kunde", "kunde@test.dk", "12345678", "Testvej 1", "2100", "København Ø", "hemmelig1");
        Order before = orderService.sendRequest(customer, "600", "780");

        materialService.updatePrice(admin, post.getMaterialId(), "60,00");

        assertEquals(new BigDecimal("60.00"), findMaterial(BomCalculator.POST).getPrice());
        Order after = orderService.sendRequest(customer, "600", "780");
        // 8 stolper x 3 m x 10 kr. mere pr. meter = 240 kr. mere
        assertEquals(before.getCostPrice().add(new BigDecimal("240.00")), after.getCostPrice());
        assertEquals(before.getCostPrice(), orderService.findOrder(before.getOrderId()).getCostPrice());
        assertEquals(before.getCostPrice(), new PriceCalculator().costPrice(orderService.findBomLines(before.getOrderId())));
    }

    // US-7 AC-3 og AC-4: en negativ pris eller tekst ændrer ikke prisen, og en sælger kan ikke rette prisen
    @Test
    void invalidPriceOrSalespersonChangesNothing() throws Exception {
        User salesperson = new UserMapper(pool).findByEmail("saelger@fog.dk");

        assertThrows(ValidationException.class, () -> materialService.updatePrice(admin, post.getMaterialId(), "-10"));
        assertThrows(ValidationException.class, () -> materialService.updatePrice(admin, post.getMaterialId(), "halvtreds"));
        assertThrows(ValidationException.class, () -> materialService.updatePrice(salesperson, post.getMaterialId(), "60"));

        assertEquals(new BigDecimal("50.00"), findMaterial(BomCalculator.POST).getPrice());
    }
}
