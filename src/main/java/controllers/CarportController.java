package controllers;

import entities.Order;
import entities.User;
import exceptions.DatabaseException;
import exceptions.ValidationException;
import io.javalin.Javalin;
import io.javalin.http.Context;
import services.OrderService;
import services.SvgService;

import java.util.Map;

// Kundens vej fra valg af mål til en sendt forespørgsel. Målene huskes i sessionen, så kunden kan logge ind undervejs
public class CarportController {

    private static final String CONFIRM_PAGE = "/carport/bekraeft";

    private final OrderService orderService;
    private final SvgService svgService;

    // Får servicerne udefra, så controlleren ikke selv opretter database-klasser
    public CarportController(OrderService orderService, SvgService svgService) {
        this.orderService = orderService;
        this.svgService = svgService;
    }

    // Registrerer controllerens routes i Javalin
    public void addRoutes(Javalin app) {
        app.get("/carport", this::showDesign);
        app.post("/carport", this::chooseDimensions);
        app.get(CONFIRM_PAGE, this::showConfirm);
        app.post("/carport/send", this::sendRequest);
        app.get("/carport/kvittering", this::showReceipt);
    }

    // Viser siden, hvor kunden vælger bredde og længde. Har kunden valgt før, er de mål valgt i forvejen
    private void showDesign(Context ctx) {
        ctx.render("carport.html", designModel(ctx));
    }

    // Tjekker de valgte mål og gemmer dem i sessionen. Kunden behøver ikke være logget ind her
    private void chooseDimensions(Context ctx) {
        try {
            int[] dimensions = orderService.validateDimensions(ctx.formParam("width"), ctx.formParam("length"));
            ctx.sessionAttribute(SessionHelper.CARPORT_WIDTH, dimensions[0]);
            ctx.sessionAttribute(SessionHelper.CARPORT_LENGTH, dimensions[1]);
            ctx.redirect(CONFIRM_PAGE);
        } catch (ValidationException e) {
            showDesignWithError(ctx, e.getMessage());
        }
    }

    // Viser de valgte mål og tegningerne. Er kunden ikke logget ind, huskes siden, så kunden kommer tilbage hertil efter login.
    // Målene i sessionen er allerede tjekket i chooseDimensions, så de kan tegnes direkte
    private void showConfirm(Context ctx) {
        Integer width = ctx.sessionAttribute(SessionHelper.CARPORT_WIDTH);
        Integer length = ctx.sessionAttribute(SessionHelper.CARPORT_LENGTH);
        if (width == null || length == null) {
            ctx.redirect("/carport");
            return;
        }
        if (SessionHelper.currentUser(ctx) == null) {
            ctx.sessionAttribute(SessionHelper.REDIRECT_AFTER_LOGIN, CONFIRM_PAGE);
        }
        Map<String, Object> model = SessionHelper.baseModel(ctx);
        model.put("width", width);
        model.put("length", length);
        model.put("height", SvgService.CARPORT_HEIGHT);
        model.put("topViewSvg", svgService.generateTopView(width, length));
        model.put("sideViewSvg", svgService.generateSideView(length));
        ctx.render("carport-confirm.html", model);
    }

    // Gemmer forespørgslen. AccessController har allerede tjekket, at brugeren er logget ind.
    // Målene kommer fra formularen og bliver tjekket igen i servicen, fordi formularen kan ændres i browseren
    private void sendRequest(Context ctx) {
        User user = SessionHelper.currentUser(ctx);
        try {
            Order order = orderService.sendRequest(user, ctx.formParam("width"), ctx.formParam("length"));
            ctx.sessionAttribute(SessionHelper.CARPORT_WIDTH, null);
            ctx.sessionAttribute(SessionHelper.CARPORT_LENGTH, null);
            ctx.sessionAttribute(SessionHelper.LAST_ORDER_ID, order.getOrderId());
            // Kvitteringen vises på sin egen adresse, så en genindlæsning ikke sender forespørgslen igen
            ctx.redirect("/carport/kvittering");
        } catch (ValidationException e) {
            showDesignWithError(ctx, e.getMessage());
        } catch (DatabaseException e) {
            showDesignWithError(ctx, "Forespørgslen kunne ikke sendes. Prøv igen senere");
        }
    }

    // Viser kvitteringen for den forespørgsel, kunden lige har sendt
    private void showReceipt(Context ctx) {
        Integer orderId = ctx.sessionAttribute(SessionHelper.LAST_ORDER_ID);
        if (orderId == null) {
            ctx.redirect("/carport");
            return;
        }
        try {
            Order order = orderService.findCustomerOrder(SessionHelper.currentUser(ctx), orderId);
            if (order == null) {
                ctx.redirect("/carport");
                return;
            }
            Map<String, Object> model = SessionHelper.baseModel(ctx);
            model.put("order", order);
            ctx.render("receipt.html", model);
        } catch (DatabaseException e) {
            showDesignWithError(ctx, "Kvitteringen kunne ikke hentes. Prøv igen senere");
        }
    }

    // Viser designsiden igen med en fejlbesked
    private void showDesignWithError(Context ctx, String message) {
        Map<String, Object> model = designModel(ctx);
        model.put("error", message);
        ctx.render("carport.html", model);
    }

    // Laver modellen til designsiden med de mål, man kan vælge, og de mål, der er valgt i forvejen
    private Map<String, Object> designModel(Context ctx) {
        Map<String, Object> model = SessionHelper.baseModel(ctx);
        model.put("widthOptions", orderService.widthOptions());
        model.put("lengthOptions", orderService.lengthOptions());
        model.put("selectedWidth", ctx.sessionAttribute(SessionHelper.CARPORT_WIDTH));
        model.put("selectedLength", ctx.sessionAttribute(SessionHelper.CARPORT_LENGTH));
        return model;
    }
}
