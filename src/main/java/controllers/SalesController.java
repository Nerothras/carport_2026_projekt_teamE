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

// Sælgerens sider: oversigt over ordrer, en ordre med stykliste og pris, send tilbud og afvis.
// AccessController sørger for, at kun sælger og admin kan åbne dem
public class SalesController {

    private final OrderService orderService;
    private final SvgService svgService;

    // Får servicerne udefra, så controlleren ikke selv opretter database-klasser
    public SalesController(OrderService orderService, SvgService svgService) {
        this.svgService = svgService;
        this.orderService = orderService;
    }

    // Registrerer controllerens routes i Javalin
    public void addRoutes(Javalin app) {
        app.get("/sales", this::showDashboard);
        app.get("/sales/orders/{id}", this::showOrder);
        app.post("/sales/orders/{id}/offer", this::sendOffer);
        app.post("/sales/orders/{id}/reject", this::rejectOrder);
    }

    // Viser oversigten med statuskort og alle ordrer. Kan filtreres på status og søges på kunde
    private void showDashboard(Context ctx) {
        String status = ctx.queryParam("status");
        String search = ctx.queryParam("q");
        Map<String, Object> model = SessionHelper.baseModel(ctx);
        try {
            model.put("orders", orderService.findOrders(status, search));
            model.put("counts", orderService.countByStatus());
        } catch (DatabaseException e) {
            model.put("orders", List.of());
            model.put("counts", Map.of());
            model.put("error", "Ordrerne kunne ikke hentes. Prøv igen senere");
        }
        model.put("statusFilter", status == null ? "" : status);
        model.put("search", search == null ? "" : search);
        model.put("statusClasses", StatusStyle.CSS_CLASSES);
        model.put("active", activeMenu(status));
        ctx.render("admin/dashboard.html", model);
    }

    // Viser én ordre med kunde, stykliste og pris
    private void showOrder(Context ctx) {
        Integer orderId = orderId(ctx);
        if (orderId == null) {
            ctx.redirect("/sales");
            return;
        }
        renderOrder(ctx, orderId, null, null);
    }

    // Sender tilbuddet med den pris, sælgeren har skrevet. Ved fejl vises ordren igen med fejlbesked og den skrevne pris
    private void sendOffer(Context ctx) {
        Integer orderId = orderId(ctx);
        if (orderId == null) {
            ctx.redirect("/sales");
            return;
        }
        String salesPrice = ctx.formParam("salesPrice");
        try {
            orderService.sendOffer(SessionHelper.currentUser(ctx), orderId, salesPrice);
            ctx.redirect("/sales/orders/" + orderId);
        } catch (ValidationException e) {
            renderOrder(ctx, orderId, e.getMessage(), salesPrice);
        } catch (DatabaseException e) {
            renderOrder(ctx, orderId, "Tilbuddet kunne ikke gemmes. Prøv igen senere", salesPrice);
        }
    }

    // Afviser ordren
    private void rejectOrder(Context ctx) {
        Integer orderId = orderId(ctx);
        if (orderId == null) {
            ctx.redirect("/sales");
            return;
        }
        try {
            orderService.rejectOrder(SessionHelper.currentUser(ctx), orderId);
            ctx.redirect("/sales/orders/" + orderId);
        } catch (ValidationException e) {
            renderOrder(ctx, orderId, e.getMessage(), null);
        } catch (DatabaseException e) {
            renderOrder(ctx, orderId, "Ordren kunne ikke afvises. Prøv igen senere", null);
        }
    }

    // Henter ordren og viser siden. Findes ordren ikke, sendes sælgeren tilbage til oversigten
    private void renderOrder(Context ctx, int orderId, String error, String enteredPrice) {
        try {
            Order order = orderService.findOrder(orderId);
            if (order == null) {
                ctx.redirect("/sales");
                return;
            }
            Map<String, Object> model = SessionHelper.baseModel(ctx);
            model.put("order", order);
            model.put("bomLines", orderService.findBomLines(orderId));
            // Tegningen set ovenfra laves med samme regler som styklisten
            model.put("topViewSvg", svgService.generateTopView(order.getWidthCm(), order.getLengthCm()));
            model.put("suggestedPrice", orderService.suggestedSalesPrice(order));
            model.put("suggestedCoverage", orderService.coverageRatio(order.getCostPrice(), orderService.suggestedSalesPrice(order)));
            model.put("coverage", orderService.coverageRatio(order.getCostPrice(), order.getSalesPrice()));
            model.put("statusClasses", StatusStyle.CSS_CLASSES);
            model.put("active", order.isNew() ? "requests" : "overview");
            model.put("error", error);
            model.put("enteredPrice", enteredPrice);
            ctx.render("admin/order.html", model);
        } catch (DatabaseException e) {
            ctx.redirect("/sales");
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

    // Hvilket menupunkt der skal være markeret ud fra statusfilteret
    private String activeMenu(String status) {
        if (Order.NEW.equals(status)) {
            return "requests";
        }
        if (Order.PAID.equals(status)) {
            return "orders";
        }
        return "overview";
    }
}
