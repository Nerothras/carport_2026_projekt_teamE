package controllers;

import entities.User;
import io.javalin.http.Context;

import java.util.HashMap;
import java.util.Map;

// Samler det, alle controllere skal bruge omkring sessionen, så det kun står ét sted
public class SessionHelper {

    public static final String CURRENT_USER = "currentUser";
    public static final String REDIRECT_AFTER_LOGIN = "redirectAfterLogin";
    public static final String CARPORT_WIDTH = "carportWidth";
    public static final String CARPORT_LENGTH = "carportLength";
    public static final String LAST_ORDER_ID = "lastOrderId";

    // Henter den bruger, der er logget ind, eller null hvis ingen er logget ind
    public static User currentUser(Context ctx) {
        return ctx.sessionAttribute(CURRENT_USER);
    }

    // Laver det model-map, alle sider får med, så headeren kan vise "Log ud", når man er logget ind.
    // HashMap bruges i stedet for Map.of, fordi currentUser må være null
    public static Map<String, Object> baseModel(Context ctx) {
        Map<String, Object> model = new HashMap<>();
        model.put(CURRENT_USER, currentUser(ctx));
        return model;
    }
}
