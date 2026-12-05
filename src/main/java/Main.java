import config.ThymeleafConfig;
import controllers.AccessController;
import controllers.AdminController;
import controllers.PageController;
import controllers.SalesController;
import controllers.UserController;
import io.javalin.Javalin;
// Kobler Thymeleaf på Javalin, så ctx.render kan bruge vores templates
import io.javalin.rendering.template.JavalinThymeleaf;
import persistence.ConnectionPool;
import persistence.UserMapper;
import services.PasswordHasher;
import services.UserService;
import services.UserValidator;

public class Main { // starter programmet på port 7070

    // Opretter alle klasser og kobler dem sammen: mapper -> service -> controller
    public static void main(String[] args) {
        ConnectionPool connectionPool = ConnectionPool.fromEnvironment("carport");

        UserMapper userMapper = new UserMapper(connectionPool);
        UserService userService = new UserService(userMapper, new UserValidator(), new PasswordHasher());

        Javalin app = Javalin.create(config -> { // laver serveren
            config.staticFiles.add("/public");
            config.fileRenderer(new JavalinThymeleaf(new ThymeleafConfig().templateEngine()));
        });

        // adgangstjekket skal registreres før de sider, det beskytter
        new AccessController().addRoutes(app);
        new PageController().addRoutes(app);
        new UserController(userService).addRoutes(app);
        new SalesController().addRoutes(app);
        new AdminController().addRoutes(app);

        app.start(7070);
    }
}
