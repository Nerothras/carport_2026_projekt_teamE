package controllers;

import entities.User;
import exceptions.DatabaseException;
import exceptions.ValidationException;
import io.javalin.Javalin;
import io.javalin.http.Context;
import services.UserService;

import java.util.Map;

// Tager imod HTTP-kald om login, log ud og opret bruger og sender dem videre til UserService
public class UserController {

    private final UserService userService;

    // Får servicen udefra, så controlleren ikke selv opretter database-klasser
    public UserController(UserService userService) {
        this.userService = userService;
    }

    // Registrerer controllerens routes i Javalin
    public void addRoutes(Javalin app) {
        app.get("/login", this::showLogin);
        app.post("/login", this::login);
        app.get("/register", this::showRegister);
        app.post("/register", this::register);
        app.get("/logout", this::logout);
    }

    // Viser login-siden
    private void showLogin(Context ctx) {
        ctx.render("login.html", SessionHelper.baseModel(ctx));
    }

    // Tjekker email og password og gemmer brugeren i sessionen
    private void login(Context ctx) {
        String email = ctx.formParam("email");
        try {
            User user = userService.login(email, ctx.formParam("password"));
            startSession(ctx, user);
            ctx.redirect(redirectFor(ctx, user));
        } catch (ValidationException e) {
            Map<String, Object> model = SessionHelper.baseModel(ctx);
            model.put("error", e.getMessage());
            model.put("email", email);
            ctx.render("login.html", model);
        } catch (DatabaseException e) {
            showError(ctx, "login.html", "Der skete en fejl. Prøv igen senere");
        }
    }

    // Viser siden "Opret bruger"
    private void showRegister(Context ctx) {
        ctx.render("register.html", SessionHelper.baseModel(ctx));
    }

    // Opretter en ny kunde og logger kunden ind. Ved fejl vises formularen igen med de udfyldte felter
    private void register(Context ctx) {
        try {
            User user = userService.registerCustomer(
                    ctx.formParam("name"), ctx.formParam("email"), ctx.formParam("phone"),
                    ctx.formParam("address"), ctx.formParam("zip"), ctx.formParam("city"),
                    ctx.formParam("password"));
            startSession(ctx, user);
            ctx.redirect(redirectFor(ctx, user));
        } catch (ValidationException e) {
            Map<String, Object> model = SessionHelper.baseModel(ctx);
            model.put("error", e.getMessage());
            model.put("errorField", e.getField());
            model.put("form", ctx.formParamMap());
            ctx.render("register.html", model);
        } catch (DatabaseException e) {
            showError(ctx, "register.html", "Der skete en fejl. Prøv igen senere");
        }
    }

    // Logger brugeren ud ved at lukke sessionen
    private void logout(Context ctx) {
        ctx.req().getSession().invalidate();
        ctx.redirect("/");
    }

    // Laver en ny session ved login, så en gammel session-id ikke kan genbruges, og gemmer brugeren i den.
    // Siden efter login og de valgte carportmål flyttes med over i den nye session, så kunden ikke skal vælge igen
    private void startSession(Context ctx, User user) {
        String redirect = ctx.sessionAttribute(SessionHelper.REDIRECT_AFTER_LOGIN);
        Integer width = ctx.sessionAttribute(SessionHelper.CARPORT_WIDTH);
        Integer length = ctx.sessionAttribute(SessionHelper.CARPORT_LENGTH);
        ctx.req().getSession().invalidate();
        ctx.sessionAttribute(SessionHelper.CURRENT_USER, user);
        ctx.sessionAttribute(SessionHelper.REDIRECT_AFTER_LOGIN, redirect);
        ctx.sessionAttribute(SessionHelper.CARPORT_WIDTH, width);
        ctx.sessionAttribute(SessionHelper.CARPORT_LENGTH, length);
    }

    // Finder siden brugeren skal sendes til efter login: sælger og admin til forespørgslerne,
    // en kunde tilbage til sin forespørgsel eller til forsiden
    private String redirectFor(Context ctx, User user) {
        if (user.isSalesperson()) {
            return "/sales";
        }
        String redirect = ctx.sessionAttribute(SessionHelper.REDIRECT_AFTER_LOGIN);
        ctx.sessionAttribute(SessionHelper.REDIRECT_AFTER_LOGIN, null);
        return redirect != null ? redirect : "/";
    }

    // Viser en side med en generel fejlbesked
    private void showError(Context ctx, String template, String message) {
        Map<String, Object> model = SessionHelper.baseModel(ctx);
        model.put("error", message);
        ctx.render(template, model);
    }
}
