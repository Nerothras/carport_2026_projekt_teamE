import config.ThymeleafConfig;
import controllers.AccessController;
import controllers.AdminController;
import controllers.CarportController;
import controllers.OrderController;
import controllers.PageController;
import controllers.SalesController;
import controllers.UserController;
import io.javalin.Javalin;
// Kobler Thymeleaf på Javalin, så ctx.render kan bruge vores templates
import io.javalin.rendering.template.JavalinThymeleaf;
import persistence.ConnectionPool;
import persistence.MaterialMapper;
import persistence.OrderMapper;
import persistence.UserMapper;
import services.BomCalculator;
import services.CarportValidator;
import services.MaterialService;
import services.MaterialValidator;
import services.OfferValidator;
import services.OrderService;
import services.PasswordHasher;
import services.PriceCalculator;
import services.SvgService;
import services.UserService;
import services.UserValidator;

public class Main { // starter programmet på port 7070

    // Opretter alle klasser og kobler dem sammen: mapper -> service -> controller
    public static void main(String[] args) {
        ConnectionPool connectionPool = ConnectionPool.fromEnvironment("carport");

        UserMapper userMapper = new UserMapper(connectionPool);
        UserService userService = new UserService(userMapper, new UserValidator(), new PasswordHasher());

        OrderMapper orderMapper = new OrderMapper(connectionPool);
        MaterialMapper materialMapper = new MaterialMapper(connectionPool);
        // Styklisten og tegningen bruger samme beregner, så de altid passer sammen
        BomCalculator bomCalculator = new BomCalculator();
        OrderService orderService = new OrderService(orderMapper, materialMapper, new CarportValidator(),
                new OfferValidator(), bomCalculator, new PriceCalculator());
        SvgService svgService = new SvgService(bomCalculator);
        MaterialService materialService = new MaterialService(materialMapper, new MaterialValidator());

        Javalin app = Javalin.create(config -> { // laver serveren
            config.staticFiles.add("/public");
            config.fileRenderer(new JavalinThymeleaf(new ThymeleafConfig().templateEngine()));
        });

        // adgangstjekket skal registreres før de sider, det beskytter
        new AccessController().addRoutes(app);
        new PageController().addRoutes(app);
        new UserController(userService).addRoutes(app);
        new CarportController(orderService, svgService).addRoutes(app);
        new OrderController(orderService, svgService).addRoutes(app);
        new SalesController(orderService, svgService).addRoutes(app);
        new AdminController(materialService, orderService, userService).addRoutes(app);

        app.start(7070);
    }
}
