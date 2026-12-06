package controllers;

import entities.User;
import io.javalin.Javalin;
import io.javalin.http.Context;

// Tjekker på serveren, at kun de rigtige roller kan åbne sælgerens og adminens sider
public class AccessController {

    // Registrerer tjekket, så det kører før alle routes under /sales og /admin, og før kunden sender en forespørgsel
    public void addRoutes(Javalin app) {
        app.before("/sales", this::requireSalesperson);
        app.before("/sales/*", this::requireSalesperson);
        app.before("/admin", this::requireAdmin);
        app.before("/admin/*", this::requireAdmin);
        app.before("/carport/send", this::requireLogin);
        app.before("/carport/kvittering", this::requireLogin);
    }

    // Alle, der er logget ind, må komme videre. Ellers sendes man til login
    private void requireLogin(Context ctx) {
        if (SessionHelper.currentUser(ctx) == null) {
            stop(ctx, "/login");
        }
    }

    // Kun sælger og admin må komme videre
    private void requireSalesperson(Context ctx) {
        User user = SessionHelper.currentUser(ctx);
        if (user == null) {
            stop(ctx, "/login");
        } else if (!user.isSalesperson()) {
            stop(ctx, "/");
        }
    }

    // Kun admin må komme videre
    private void requireAdmin(Context ctx) {
        User user = SessionHelper.currentUser(ctx);
        if (user == null) {
            stop(ctx, "/login");
        } else if (!user.isAdmin()) {
            stop(ctx, "/");
        }
    }

    // Sender brugeren videre og stopper, så den beskyttede side aldrig bliver kørt
    private void stop(Context ctx, String location) {
        ctx.redirect(location);
        ctx.skipRemainingHandlers();
    }
}
