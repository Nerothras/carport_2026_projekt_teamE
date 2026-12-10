package controllers;

import entities.Order;
import exceptions.DatabaseException;
import exceptions.ValidationException;
import io.javalin.Javalin;
import io.javalin.http.Context;
import services.MaterialService;
import services.OrderService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

// Adminens sider: materialepriser og betalinger. AccessController sørger for, at kun admin kan åbne dem
public class AdminController {

    private final MaterialService materialService;
    private final OrderService orderService;

    // Får servicerne udefra, så controlleren ikke selv opretter database-klasser
    public AdminController(MaterialService materialService, OrderService orderService) {
        this.materialService = materialService;
        this.orderService = orderService;
    }

    // Registrerer controllerens routes i Javalin
    public void addRoutes(Javalin app) {
        app.get("/admin", this::showAdminStart);
        app.get("/admin/materials", this::showMaterials);
        app.post("/admin/materials/{id}/price", this::updatePrice);
        app.get("/admin/payments", this::showPayments);
    }

    // Admin har sælgerens rettigheder, så admin starter på sælgerens oversigt
    private void showAdminStart(Context ctx) {
        ctx.redirect("/sales");
    }

    // Viser alle materialer med pris. saved i adressen er det materiale, hvis pris lige er gemt
    private void showMaterials(Context ctx) {
        renderMaterials(ctx, ctx.queryParam("saved"), null, null, null);
    }

    // Gemmer en ny pris. Går det godt, vises listen igen med en besked. Ellers vises fejlen ved materialet
    private void updatePrice(Context ctx) {
        String price = ctx.formParam("price");
        int materialId;
        try {
            materialId = Integer.parseInt(ctx.pathParam("id"));
        } catch (NumberFormatException e) {
            ctx.redirect("/admin/materials");
            return;
        }
        try {
            materialService.updatePrice(SessionHelper.currentUser(ctx), materialId, price);
            ctx.redirect("/admin/materials?saved=" + materialId);
        } catch (ValidationException e) {
            renderMaterials(ctx, null, materialId, price, e.getMessage());
        } catch (DatabaseException e) {
            renderMaterials(ctx, null, materialId, price, "Prisen kunne ikke gemmes. Prøv igen senere");
        }
    }

    // Viser listen over betalte ordrer med summen af beløbene
    private void showPayments(Context ctx) {
        Map<String, Object> model = SessionHelper.baseModel(ctx);
        try {
            List<Order> payments = orderService.findPayments();
            model.put("payments", payments);
            model.put("total", payments.stream()
                    .map(Order::getSalesPrice)
                    .reduce(BigDecimal.ZERO, BigDecimal::add));
        } catch (DatabaseException e) {
            model.put("payments", List.of());
            model.put("total", BigDecimal.ZERO);
            model.put("error", "Betalingerne kunne ikke hentes. Prøv igen senere");
        }
        model.put("active", "payments");
        ctx.render("admin/payments.html", model);
    }

    // Laver siden med materialerne. errorId og enteredPrice bruges til at vise fejlen og den skrevne pris ved det rigtige materiale
    private void renderMaterials(Context ctx, String saved, Integer errorId, String enteredPrice, String error) {
        Map<String, Object> model = SessionHelper.baseModel(ctx);
        try {
            model.put("materials", materialService.findAll());
        } catch (DatabaseException e) {
            model.put("materials", List.of());
            error = "Materialerne kunne ikke hentes. Prøv igen senere";
        }
        model.put("saved", saved);
        model.put("errorId", errorId);
        model.put("enteredPrice", enteredPrice);
        model.put("error", error);
        model.put("active", "materials");
        ctx.render("admin/materials.html", model);
    }
}
