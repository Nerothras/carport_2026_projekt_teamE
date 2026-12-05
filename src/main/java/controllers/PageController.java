package controllers;

import io.javalin.Javalin;
import io.javalin.http.Context;

// Sider uden egen logik, fx forsiden
public class PageController {

    // Registrerer controllerens routes i Javalin
    public void addRoutes(Javalin app) {
        app.get("/", this::showFrontPage);
    }

    // Viser forsiden, som kunden ser
    private void showFrontPage(Context ctx) {
        ctx.render("index.html", SessionHelper.baseModel(ctx));
    }
}
