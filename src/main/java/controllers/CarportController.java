package controllers;

import io.javalin.Javalin;
import io.javalin.http.Context;
import services.CarportService;
import services.SvgService;

import java.util.HashMap;
import java.util.Map;

public class CarportController {

    private final CarportService carportService;
    private final SvgService svgService;


    // Constructor injection
    public CarportController(CarportService carportService,
                             SvgService svgService) {

        this.carportService = carportService;
        this.svgService = svgService;
    }


    // Registrerer carportens routes
    public void addRoutes(Javalin app) {

        app.post("/carport/calculate", this::calculateCarport);
    }


    // Modtager og beregner kundens ønskede carport
    private void calculateCarport(Context ctx) {

        Map<String, Object> model =
                new HashMap<>(SessionHelper.baseModel(ctx));

        // Henter kundens indtastede dimensioner
        String widthInput = ctx.formParam("width");
        String lengthInput = ctx.formParam("length");
        String heightInput = ctx.formParam("height");

        // Beholder kundens indtastninger ved eventuelle fejl
        model.put("width", widthInput);
        model.put("length", lengthInput);
        model.put("height", heightInput);
        model.put("calculated", false);

        try {

            // Konverterer dimensionerne til heltal
            int width = Integer.parseInt(widthInput);
            int length = Integer.parseInt(lengthInput);
            int height = Integer.parseInt(heightInput);

            // Validerer dimensionerne
            carportService.validateDimensions(width, length, height);

            // Beregner carportens areal
            double area = carportService.calculateArea(width, length);

            // Tilføjer dimensioner til modellen
            model.put("width", width);
            model.put("length", length);
            model.put("height", height);
            model.put("area", area);

            // Beregner stolper
            model.put("totalPosts",
                    carportService.calculateTotalPosts(length));

            model.put("postDistance",
                    carportService.calculatePostDistance(length));

            // Beregner spær
            model.put("totalRafters",
                    carportService.calculateTotalRafters(length));

            model.put("rafterDistance",
                    carportService.calculateRafterDistance(length));

            // Beregner remme
            model.put("beamRows",
                    carportService.calculateBeamRows());

            model.put("totalBeamLength",
                    carportService.calculateTotalBeamLength(length));

            // Beregner stern
            model.put("totalFasciaLength",
                    carportService.calculateTotalFasciaLength(width, length));

            // Genererer carportens tegning ovenfra
            model.put("topViewSvg",
                    svgService.generateTopView(width, length, height));

            // Genererer carportens tegning fra siden
            model.put("sideViewSvg",
                    svgService.generateSideView(width, length, height));

            // Beregningen er gennemført
            model.put("calculated", true);

        } catch (NumberFormatException e) {

            model.put("errorMessage",
                    "Alle dimensioner skal indtastes i hele centimeter.");

        } catch (IllegalArgumentException e) {

            model.put("errorMessage", e.getMessage());
        }

        // Viser siden med beregningsresultaterne
        ctx.render("carport.html", model);
    }
}