package controllers;

import io.javalin.Javalin;
import io.javalin.http.Context;

// Sælgerens sider. AccessController sørger for, at kun sælger og admin kan åbne dem
public class SalesController {

    // Registrerer controllerens routes i Javalin
    public void addRoutes(Javalin app) {
        app.get("/sales", this::showDashboard);
    }

    // Viser sælgerens oversigt over forespørgsler
    private void showDashboard(Context ctx) {
        ctx.render("admin/dashboard.html", SessionHelper.baseModel(ctx));
    }
}
