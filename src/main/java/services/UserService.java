package services;

import entities.User;
import exceptions.DatabaseException;
import exceptions.ValidationException;
import persistence.UserMapper;

// Forretningslogikken for brugere: oprettelse og login. Kender ikke til HTTP og ikke til SQL
public class UserService {

    private static final String LOGIN_ERROR = "Forkert email eller password";

    private final UserMapper userMapper;
    private final UserValidator validator;
    private final PasswordHasher passwordHasher;

    // Får sine hjælpeklasser udefra, så de kan udskiftes i test
    public UserService(UserMapper userMapper, UserValidator validator, PasswordHasher passwordHasher) {
        this.userMapper = userMapper;
        this.validator = validator;
        this.passwordHasher = passwordHasher;
    }

    // Opretter en ny kunde. Email gemmes med små bogstaver, så "Test@test.dk" og "test@test.dk" er samme bruger
    public User registerCustomer(String name, String email, String phone, String address,
                                 String zip, String city, String password) throws ValidationException, DatabaseException {
        validator.validateRegistration(name, email, phone, address, zip, city, password);
        String normalizedEmail = normalizeEmail(email);

        if (userMapper.findByEmail(normalizedEmail) != null) {
            throw new ValidationException("email", "Der findes allerede en bruger med den email");
        }

        return userMapper.createUser(User.CUSTOMER, normalizedEmail, passwordHasher.hash(password),
                name.trim(), phone.replace(" ", ""), address.trim(), validator.parseZip(zip), city.trim());
    }

    // Logger en bruger ind. Samme fejlbesked uanset om emailen eller passwordet er forkert,
    // så man ikke kan bruge login-siden til at finde ud af, hvilke emails der findes
    public User login(String email, String password) throws ValidationException, DatabaseException {
        if (email == null || email.isBlank() || password == null || password.isEmpty()) {
            throw new ValidationException("login", LOGIN_ERROR);
        }
        String normalizedEmail = normalizeEmail(email);
        String hash = userMapper.findPasswordHash(normalizedEmail);
        if (!passwordHasher.matches(password, hash)) {
            throw new ValidationException("login", LOGIN_ERROR);
        }
        return userMapper.findByEmail(normalizedEmail);
    }

    // Fjerner mellemrum og laver emailen om til små bogstaver
    private String normalizeEmail(String email) {
        return email.trim().toLowerCase();
    }
}
