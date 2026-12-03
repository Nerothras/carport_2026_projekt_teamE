import config.ThymeleafConfig;
import io.javalin.Javalin;
import io.javalin.rendering.template.JavalinThymeleaf;

public class Main { //starter programmet på port 7070

    public static void main(String[] args) {

        Javalin app = Javalin.create(config -> { // Laver serveren
            config.staticFiles.add("/public");
            config.fileRenderer(new JavalinThymeleaf(new ThymeleafConfig().templateEngine()));
        }).start(7070);


        // forsiden som kunden ser
        app.get("/", ctx -> ctx.render("index.html"));


        //SKAL ÆNDRES -SKAL ÆNDRES - SKAL ÆNDRES - SKAL ÆNDRES - SKAL ÆNDRES - SKAL ÆNDRES//
        //route til administrationens forsiden hvor ordre kan ses
        app.get("/admin", ctx -> ctx.render("admin/dashboard.html"));
    }

}
