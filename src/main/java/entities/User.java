package entities;

// En bruger af systemet: kunde, sælger eller admin. Passwordet er ikke med, så det aldrig ligger i sessionen
public class User {

    public static final String CUSTOMER = "customer";
    public static final String SALESPERSON = "salesperson";
    public static final String ADMIN = "admin";

    private final int userId;
    private final String role;
    private final String email;
    private final String name;
    private final String phone;
    private final String address;
    private final Integer zip;
    private final String city;

    // Opretter en bruger med alle oplysninger fra databasen
    public User(int userId, String role, String email, String name, String phone, String address, Integer zip, String city) {
        this.userId = userId;
        this.role = role;
        this.email = email;
        this.name = name;
        this.phone = phone;
        this.address = address;
        this.zip = zip;
        this.city = city;
    }

    // Brugerens id fra databasen
    public int getUserId() {
        return userId;
    }

    // Rollens navn: customer, salesperson eller admin
    public String getRole() {
        return role;
    }

    // Brugerens email, som også bruges til login
    public String getEmail() {
        return email;
    }

    // Brugerens fulde navn
    public String getName() {
        return name;
    }

    // Telefonnummer, så sælgeren kan ringe kunden op
    public String getPhone() {
        return phone;
    }

    // Vejnavn og husnummer
    public String getAddress() {
        return address;
    }

    // Postnummer
    public Integer getZip() {
        return zip;
    }

    // By, hentet fra zip_code
    public String getCity() {
        return city;
    }

    // Sand hvis brugeren er kunde
    public boolean isCustomer() {
        return CUSTOMER.equals(role);
    }

    // Sand hvis brugeren må se sælgerens sider. Admin har samme rettigheder som en sælger
    public boolean isSalesperson() {
        return SALESPERSON.equals(role) || ADMIN.equals(role);
    }

    // Sand hvis brugeren er admin
    public boolean isAdmin() {
        return ADMIN.equals(role);
    }
}
