package controllers;

import entities.Order;
import exceptions.DatabaseException;
import exceptions.ValidationException;
import io.javalin.Javalin;
import io.javalin.http.Context;
import services.OrderService;
import services.SvgService;

import java.util.List;
import java.util.Map;

// Kundens egne ordrer: listen "Mine ordrer", én ordre med status og pris, og betaling af et tilbud.
// AccessController sørger for, at kun en kunde, der er logget ind, kan åbne siderne
public class OrderController {

    private final OrderService orderService;
    private final SvgService svgService;

    // Får servicerne udefra, så controlleren ikke selv opretter database-klasser
    public OrderController(OrderService orderService, SvgService svgService) {
        this.svgService = svgService;
        this.orderService = orderService;
    }

    // Registrerer controllerens routes i Javalin
    public void addRoutes(Javalin app) {
        app.get("/orders", this::showOrders);
        app.get("/orders/{id}", this::showOrder);
        app.post("/orders/{id}/pay", this::payOrder);
    }

    // Viser alle kundens egne ordrer
    private void showOrders(Context ctx) {
        Map<String, Object> model = SessionHelper.baseModel(ctx);
        try {
            model.put("orders", orderService.findCustomerOrders(SessionHelper.currentUser(ctx)));
        } catch (DatabaseException e) {
            model.put("orders", List.of());
            model.put("error", "Dine ordrer kunne ikke hentes. Prøv igen senere");
        }
        model.put("statusClasses", StatusStyle.CSS_CLASSES);
        ctx.render("my-orders.html", model);
    }

    // Viser én ordre
    private void showOrder(Context ctx) {
        Integer orderId = orderId(ctx);
        if (orderId == null) {
            ctx.redirect("/orders");
            return;
        }
        renderOrder(ctx, orderId, null);
    }

    // Kunden trykker "Betal". Går det godt, vises ordren igen med styklisten. Ellers vises ordren med en fejlbesked
    private void payOrder(Context ctx) {
        Integer orderId = orderId(ctx);
        if (orderId == null) {
            ctx.redirect("/orders");
            return;
        }
        try {
            orderService.payOrder(SessionHelper.currentUser(ctx), orderId);
            ctx.redirect("/orders/" + orderId);
        } catch (ValidationException e) {
            renderOrder(ctx, orderId, e.getMessage());
        } catch (DatabaseException e) {
            renderOrder(ctx, orderId, "Betalingen kunne ikke gemmes. Prøv igen senere");
        }
    }

    // Viser ordren med en eventuel fejlbesked. Styklisten kommer kun med, når ordren er betalt.
    // Hører ordren til en anden kunde, eller findes den ikke, sendes kunden tilbage til listen
    private void renderOrder(Context ctx, int orderId, String error) {
        try {
            Order order = orderService.findCustomerOrder(SessionHelper.currentUser(ctx), orderId);
            if (order == null) {
                ctx.redirect("/orders");
                return;
            }
            Map<String, Object> model = SessionHelper.baseModel(ctx);
            model.put("order", order);
            model.put("bomLines", order.isPaid() ? orderService.findBomLines(orderId) : List.of());
            // Kunden ser først tegningen, når Fog har sendt et tilbud
            model.put("topViewSvg", order.isOfferSent() || order.isPaid()
                    ? svgService.generateTopView(order.getWidthCm(), order.getLengthCm()) : null);
            model.put("statusClasses", StatusStyle.CSS_CLASSES);
            model.put("error", error);
            ctx.render("my-order.html", model);
        } catch (DatabaseException e) {
            ctx.redirect("/orders");
        }
    }

    // Læser ordrenummeret fra adressen. Er det ikke et tal, returneres null
    private Integer orderId(Context ctx) {
        try {
            return Integer.parseInt(ctx.pathParam("id"));
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
