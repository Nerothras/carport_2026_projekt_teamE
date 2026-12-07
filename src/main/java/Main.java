import config.ThymeleafConfig;
import controllers.AccessController;
import controllers.AdminController;
import controllers.PageController;
import controllers.SalesController;
import controllers.UserController;
import controllers.CarportController;
import io.javalin.Javalin;
import io.javalin.rendering.template.JavalinThymeleaf;
import persistence.ConnectionPool;
import persistence.UserMapper;
import services.PasswordHasher;
import services.UserService;
import services.UserValidator;
import services.CarportService;
import services.SvgService;

public class Main {

    public static void main(String[] args) {

        // Opretter forbindelse til databasen
        ConnectionPool connectionPool =
                ConnectionPool.fromEnvironment("carport");

        // Opretter mappers
        UserMapper userMapper = new UserMapper(connectionPool);

        // Opretter services
        UserService userService = new UserService(
                userMapper,
                new UserValidator(),
                new PasswordHasher()
        );

        CarportService carportService = new CarportService();
        SvgService svgService = new SvgService(carportService);

        // Konfigurerer Javalin og Thymeleaf
        Javalin app = Javalin.create(config -> {

            config.staticFiles.add("/public");

            config.fileRenderer(
                    new JavalinThymeleaf(
                            new ThymeleafConfig().templateEngine()
                    )
            );
        });

        // Registrerer controllers og deres routes
        new AccessController().addRoutes(app);
        new PageController().addRoutes(app);
        new UserController(userService).addRoutes(app);
        new SalesController().addRoutes(app);
        new AdminController().addRoutes(app);
        new CarportController(carportService, svgService).addRoutes(app);

        // Starter serveren på port 7070
        app.start(7070);
    }
}