package controllers;

import entities.Order;
import exceptions.DatabaseException;
import io.javalin.Javalin;
import io.javalin.http.Context;
import services.OrderService;

import java.util.List;
import java.util.Map;

// Kundens egne ordrer: listen "Mine ordrer" og én ordre med status og pris.
// AccessController sørger for, at kun en kunde, der er logget ind, kan åbne siderne
public class OrderController {

    private final OrderService orderService;

    // Får servicen udefra, så controlleren ikke selv opretter database-klasser
    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // Registrerer controllerens routes i Javalin
    public void addRoutes(Javalin app) {
        app.get("/orders", this::showOrders);
        app.get("/orders/{id}", this::showOrder);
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

    // Viser én ordre. Hører ordren til en anden kunde, eller findes den ikke, sendes kunden tilbage til listen
    private void showOrder(Context ctx) {
        try {
            int orderId = Integer.parseInt(ctx.pathParam("id"));
            Order order = orderService.findCustomerOrder(SessionHelper.currentUser(ctx), orderId);
            if (order == null) {
                ctx.redirect("/orders");
                return;
            }
            Map<String, Object> model = SessionHelper.baseModel(ctx);
            model.put("order", order);
            model.put("statusClasses", StatusStyle.CSS_CLASSES);
            ctx.render("my-order.html", model);
        } catch (NumberFormatException | DatabaseException e) {
            ctx.redirect("/orders");
        }
    }
}
