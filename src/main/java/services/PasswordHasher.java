package services;

// BCrypt laver en hash med salt, så det samme password ikke giver den samme hash to gange
import org.mindrot.jbcrypt.BCrypt;

// Hasher passwords og tjekker et password mod en gemt hash. Passwords gemmes aldrig i klartekst
public class PasswordHasher {

    // Laver en hash af passwordet, som kan gemmes i databasen
    public String hash(String password) {
        return BCrypt.hashpw(password, BCrypt.gensalt());
    }

    // Tjekker om passwordet passer til den gemte hash
    public boolean matches(String password, String hash) {
        if (password == null || hash == null) {
            return false;
        }
        return BCrypt.checkpw(password, hash);
    }
}
