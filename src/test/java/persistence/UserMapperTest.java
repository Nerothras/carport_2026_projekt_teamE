package persistence;

import entities.User;
import exceptions.DatabaseException;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

// Integrationstest af UserMapper mod testdatabasen
class UserMapperTest {

    private static ConnectionPool pool;
    private UserMapper userMapper;

    // Opretter forbindelsen til testdatabasen én gang
    @BeforeAll
    static void setUpPool() {
        pool = TestDatabase.createPool();
    }

    // Nulstiller databasen før hver test, så testene ikke påvirker hinanden
    @BeforeEach
    void setUp() throws Exception {
        TestDatabase.reset(pool);
        userMapper = new UserMapper(pool);
    }

    // Lukker forbindelserne, når alle tests er kørt
    @AfterAll
    static void tearDown() {
        pool.close();
    }

    // T6.2: en bruger gemmes og kan findes igen ud fra emailen
    @Test
    void createdUserCanBeFoundByEmail() throws DatabaseException {
        User created = userMapper.createUser(User.CUSTOMER, "kunde@test.dk", "hash", "Test Kunde",
                "12345678", "Testvej 1", 2100, "København Ø");

        User found = userMapper.findByEmail("kunde@test.dk");

        assertNotNull(found);
        assertEquals(created.getUserId(), found.getUserId());
        assertEquals("customer", found.getRole());
        assertEquals("København Ø", found.getCity());
        assertEquals("hash", userMapper.findPasswordHash("kunde@test.dk"));
    }

    // En email, der ikke findes, giver null
    @Test
    void unknownEmailReturnsNull() throws DatabaseException {
        assertNull(userMapper.findByEmail("findes.ikke@test.dk"));
        assertNull(userMapper.findPasswordHash("findes.ikke@test.dk"));
    }

    // Databasen afviser en email med store bogstaver (CHECK-constraint)
    @Test
    void uppercaseEmailIsRejectedByDatabase() {
        assertThrows(DatabaseException.class, () -> userMapper.createUser(User.CUSTOMER, "Kunde@Test.dk", "hash",
                "Test Kunde", "12345678", "Testvej 1", 2100, "København Ø"));
    }

    // Databasen afviser to brugere med samme email (UNIQUE-constraint)
    @Test
    void duplicateEmailIsRejectedByDatabase() throws DatabaseException {
        userMapper.createUser(User.CUSTOMER, "kunde@test.dk", "hash", "A", "12345678", "Testvej 1", 2100, "København Ø");

        assertThrows(DatabaseException.class, () -> userMapper.createUser(User.CUSTOMER, "kunde@test.dk", "hash",
                "B", "12345678", "Testvej 2", 2100, "København Ø"));
    }

    // Demobrugerne fra 02-data.sql har de rigtige roller
    @Test
    void demoUsersHaveCorrectRoles() throws DatabaseException {
        assertEquals("salesperson", userMapper.findByEmail("saelger@fog.dk").getRole());
        assertEquals("admin", userMapper.findByEmail("admin@fog.dk").getRole());
    }
}
