package services;

import entities.User;
import exceptions.ValidationException;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import persistence.ConnectionPool;
import persistence.TestDatabase;
import persistence.UserMapper;

import static org.junit.jupiter.api.Assertions.*;

// Integrationstest af UserService sammen med testdatabasen
class UserServiceTest {

    private static ConnectionPool pool;
    private UserService userService;

    // Opretter forbindelsen til testdatabasen én gang
    @BeforeAll
    static void setUpPool() {
        pool = TestDatabase.createPool();
    }

    // Nulstiller databasen og laver en ny service før hver test
    @BeforeEach
    void setUp() throws Exception {
        TestDatabase.reset(pool);
        userService = new UserService(new UserMapper(pool), new UserValidator(), new PasswordHasher());
    }

    // Lukker forbindelserne, når alle tests er kørt
    @AfterAll
    static void tearDown() {
        pool.close();
    }

    // Opretter en kunde med gyldige værdier
    private User registerTestCustomer(String email) throws Exception {
        return userService.registerCustomer("Test Kunde", email, "12345678", "Testvej 1", "2100", "København Ø", "hemmelig1");
    }

    // US-1 AC-1: en ny bruger får rollen kunde og kan logge ind bagefter
    @Test
    void registeredCustomerCanLogIn() throws Exception {
        User created = registerTestCustomer("kunde@test.dk");

        User loggedIn = userService.login("kunde@test.dk", "hemmelig1");

        assertTrue(created.isCustomer());
        assertEquals(created.getUserId(), loggedIn.getUserId());
    }

    // US-1 AC-2: samme email to gange giver en fejlbesked ved emailfeltet
    @Test
    void duplicateEmailIsRejected() throws Exception {
        registerTestCustomer("kunde@test.dk");

        ValidationException e = assertThrows(ValidationException.class, () -> registerTestCustomer("kunde@test.dk"));
        assertEquals("email", e.getField());
        assertEquals("Der findes allerede en bruger med den email", e.getMessage());
    }

    // US-1 AC-5: forkert password og ukendt email giver samme fejlbesked
    @Test
    void wrongPasswordAndUnknownEmailGiveSameMessage() throws Exception {
        registerTestCustomer("kunde@test.dk");

        ValidationException wrongPassword = assertThrows(ValidationException.class,
                () -> userService.login("kunde@test.dk", "forkert123"));
        ValidationException unknownEmail = assertThrows(ValidationException.class,
                () -> userService.login("findes.ikke@test.dk", "hemmelig1"));

        assertEquals("Forkert email eller password", wrongPassword.getMessage());
        assertEquals(wrongPassword.getMessage(), unknownEmail.getMessage());
    }

    // US-1 AC-4: demosælgeren kan logge ind og har sælgerens rettigheder
    @Test
    void demoSalespersonCanLogIn() throws Exception {
        User user = userService.login("saelger@fog.dk", "Saelger2026!");

        assertTrue(user.isSalesperson());
        assertFalse(user.isAdmin());
    }

    // US-10 AC-1: admin opretter en sælger og en ny admin, og begge kan logge ind med den rigtige rolle
    @Test
    void adminCreatesSalespersonAndAdminWhoCanLogIn() throws Exception {
        User admin = new UserMapper(pool).findByEmail("admin@fog.dk");

        userService.createEmployee(admin, User.SALESPERSON, "Ny Sælger", "Ny.Saelger@fog.dk", "hemmelig1");
        userService.createEmployee(admin, User.ADMIN, "Ny Admin", "ny.admin@fog.dk", "hemmelig2");

        User salesperson = userService.login("ny.saelger@fog.dk", "hemmelig1");
        User newAdmin = userService.login("ny.admin@fog.dk", "hemmelig2");
        assertTrue(salesperson.isSalesperson());
        assertFalse(salesperson.isAdmin());
        assertTrue(newAdmin.isAdmin());
    }

    // US-10 AC-2 og AC-3: en email, der findes, giver en fejlbesked, og en sælger kan ikke oprette medarbejdere
    @Test
    void duplicateEmailOrSalespersonCreatesNoEmployee() throws Exception {
        User admin = new UserMapper(pool).findByEmail("admin@fog.dk");
        User salesperson = new UserMapper(pool).findByEmail("saelger@fog.dk");
        int before = userService.findEmployees().size();

        ValidationException e = assertThrows(ValidationException.class,
                () -> userService.createEmployee(admin, User.SALESPERSON, "Kopi", "saelger@fog.dk", "hemmelig1"));
        assertEquals("Der findes allerede en bruger med den email", e.getMessage());
        assertThrows(ValidationException.class,
                () -> userService.createEmployee(salesperson, User.SALESPERSON, "Ny Sælger", "ny@fog.dk", "hemmelig1"));

        assertEquals(before, userService.findEmployees().size());
    }
}
