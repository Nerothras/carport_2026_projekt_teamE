package services;

import entities.Material;
import entities.User;
import exceptions.DatabaseException;
import exceptions.ValidationException;
import persistence.MaterialMapper;

import java.util.List;

// Forretningslogikken for materialer: adminens liste og rettelse af priser.
// Ordrer, der allerede er beregnet, har deres indkøbspris gemt, så en ny pris kun påvirker nye forespørgsler
public class MaterialService {

    private final MaterialMapper materialMapper;
    private final MaterialValidator validator;

    // Får sine hjælpeklasser udefra, så de kan udskiftes i test
    public MaterialService(MaterialMapper materialMapper, MaterialValidator validator) {
        this.materialMapper = materialMapper;
        this.validator = validator;
    }

    // Alle materialer med deres nuværende pris
    public List<Material> findAll() throws DatabaseException {
        return materialMapper.findAll();
    }

    // Admin retter prisen på et materiale. Prisen tjekkes, før den gemmes, og en forkert pris ændrer intet
    public void updatePrice(User admin, int materialId, String price) throws ValidationException, DatabaseException {
        // Tjekker igen i servicen, at det er admin, selvom AccessController også gør det
        if (admin == null || !admin.isAdmin()) {
            throw new ValidationException("user", "Kun admin kan rette priser");
        }
        if (!materialMapper.updatePrice(materialId, validator.parsePrice(price))) {
            throw new ValidationException("material", "Materialet findes ikke");
        }
    }
}
