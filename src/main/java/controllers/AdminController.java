package controllers;

import io.javalin.Javalin;
import io.javalin.http.Context;

// Adminens sider. AccessController sørger for, at kun admin kan åbne dem
public class AdminController {

    // Registrerer controllerens routes i Javalin
    public void addRoutes(Javalin app) {
        app.get("/admin", this::showAdminStart);
    }

    // Admin har sælgerens rettigheder, så admin starter på sælgerens oversigt
    private void showAdminStart(Context ctx) {
        ctx.redirect("/sales");
    }
}
