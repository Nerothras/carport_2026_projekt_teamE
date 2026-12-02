import config.ThymeleafConfig;
import io.javalin.Javalin;
import io.javalin.rendering.template.JavalinThymeleaf;

public class Main { //starter programmet på port 7070

    public static void main(String[] args) {

        Javalin app = Javalin.create(config -> { // Laver serveren
            config.staticFiles.add("/public");
            config.fileRenderer(new JavalinThymeleaf(new ThymeleafConfig().templateEngine()));
        }).start(7070);




    }

}
