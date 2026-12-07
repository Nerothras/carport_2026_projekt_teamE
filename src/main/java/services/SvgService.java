package services;

public class SvgService {

    private final CarportService carportService;

    // Plads omkring SVG-tegningen
    private final int DRAWING_MARGIN = 80;

    // Materialernes dimensioner i centimeter
    private final double BEAM_WIDTH = 4.5;
    private final double RAFTER_WIDTH = 4.5;
    private final double POST_SIZE = 9.7;
    private final double BEAM_HEIGHT = 19.5;


    // Constructor
    public SvgService(CarportService carportService) {
        this.carportService = carportService;
    }


    // Genererer carportens tegning set ovenfra
    public String generateTopView(int width, int length, int height) {

        carportService.validateDimensions(width, length, height);

        StringBuilder svg = new StringBuilder();

        // Beregner SVG-områdets størrelse
        int svgWidth = length + (2 * DRAWING_MARGIN);
        int svgHeight = width + (2 * DRAWING_MARGIN);

        // Starter SVG-tegningen
        svg.append("<svg xmlns='http://www.w3.org/2000/svg' ")
                .append("viewBox='0 0 ")
                .append(svgWidth).append(" ")
                .append(svgHeight)
                .append("' role='img' ")
                .append("aria-label='Carport set ovenfra'>");

        // Tegner carportens forskellige dele
        drawBeams(svg, width, length);
        drawRafters(svg, width, length);
        drawPosts(svg, width, length);
        drawFascia(svg, width, length);
        drawDimensions(svg, width, length);

        // Afslutter SVG-tegningen
        svg.append("</svg>");

        return svg.toString();
    }


    // Tegner carportens remme
    private void drawBeams(StringBuilder svg, int width, int length) {

        int beamRows = carportService.calculateBeamRows();
        int beamLength = carportService.calculateBeamLength(length);
        int rowDistance = carportService.calculatePostRowDistance(width);

        double sideOverhang = (width - rowDistance) / 2.0;
        double beamDistance = (double) rowDistance / (beamRows - 1);

        for (int i = 0; i < beamRows; i++) {

            double x = DRAWING_MARGIN;

            double y = DRAWING_MARGIN
                    + sideOverhang
                    + i * beamDistance
                    - BEAM_WIDTH / 2;

            drawRectangle(svg, x, y,
                    beamLength, BEAM_WIDTH, "svg-beam");
        }
    }


    // Tegner carportens spær
    private void drawRafters(StringBuilder svg, int width, int length) {

        int totalRafters = carportService.calculateTotalRafters(length);
        double rafterDistance = carportService.calculateRafterDistance(length);
        int rafterLength = carportService.calculateRafterLength(width);

        for (int i = 0; i < totalRafters; i++) {

            double x = DRAWING_MARGIN
                    + i * rafterDistance
                    - RAFTER_WIDTH / 2;

            double y = DRAWING_MARGIN;

            drawRectangle(svg, x, y,
                    RAFTER_WIDTH, rafterLength, "svg-rafter");
        }
    }


    // Tegner carportens stolper
    private void drawPosts(StringBuilder svg, int width, int length) {

        int postsPerSide = carportService.calculatePostsPerSide(length);
        int totalPosts = carportService.calculateTotalPosts(length);
        double postDistance = carportService.calculatePostDistance(length);
        int rowDistance = carportService.calculatePostRowDistance(width);
        int frontOverhang = carportService.getFrontOverhang();

        int postRows = totalPosts / postsPerSide;

        double sideOverhang = (width - rowDistance) / 2.0;
        double rowSpacing = (double) rowDistance / (postRows - 1);

        // Gennemgår stolperækkerne
        for (int row = 0; row < postRows; row++) {

            // Gennemgår stolperne i hver række
            for (int i = 0; i < postsPerSide; i++) {

                double x = DRAWING_MARGIN
                        + frontOverhang
                        + i * postDistance
                        - POST_SIZE / 2;

                double y = DRAWING_MARGIN
                        + sideOverhang
                        + row * rowSpacing
                        - POST_SIZE / 2;

                drawRectangle(svg, x, y,
                        POST_SIZE, POST_SIZE, "svg-post");
            }
        }
    }


    // Tegner sternen langs carportens yderkanter
    private void drawFascia(StringBuilder svg, int width, int length) {

        drawRectangle(svg,
                DRAWING_MARGIN,
                DRAWING_MARGIN,
                length,
                width,
                "svg-fascia");
    }


    // Viser carportens samlede længde og bredde
    private void drawDimensions(StringBuilder svg, int width, int length) {

        // Viser længden over tegningen
        drawText(svg,
                DRAWING_MARGIN + length / 2.0,
                DRAWING_MARGIN - 25,
                length + " cm");

        // Viser bredden under tegningen
        drawText(svg,
                DRAWING_MARGIN + length / 2.0,
                DRAWING_MARGIN + width + 35,
                "Bredde: " + width + " cm");
    }


    // Hjælpemetode til at tegne rektangler
    private void drawRectangle(StringBuilder svg,
                               double x, double y,
                               double width, double height,
                               String cssClass) {

        svg.append("<rect class='").append(cssClass).append("' ")
                .append("x='").append(x).append("' ")
                .append("y='").append(y).append("' ")
                .append("width='").append(width).append("' ")
                .append("height='").append(height).append("' ")
                .append("/>");
    }


    // Hjælpemetode til at skrive tekst
    private void drawText(StringBuilder svg,
                          double x, double y, String text) {

        svg.append("<text class='svg-dimension-text' ")
                .append("x='").append(x).append("' ")
                .append("y='").append(y).append("' ")
                .append("style='font-size: 24px;'>")
                .append(text)
                .append("</text>");
    }

    // Genererer carportens tegning set fra siden
    public String generateSideView(int width, int length, int height) {

        carportService.validateDimensions(width, length, height);

        StringBuilder svg = new StringBuilder();

        // Beregner SVG-områdets størrelse
        int svgWidth = length + (2 * DRAWING_MARGIN);
        int svgHeight = height + (2 * DRAWING_MARGIN);

        // Starter SVG-tegningen
        svg.append("<svg xmlns='http://www.w3.org/2000/svg' ")
                .append("viewBox='0 0 ")
                .append(svgWidth).append(" ")
                .append(svgHeight)
                .append("' role='img' ")
                .append("aria-label='Carport set fra siden'>");

        // Henter stolpernes beregninger fra CarportService
        int postsPerSide = carportService.calculatePostsPerSide(length);
        double postDistance = carportService.calculatePostDistance(length);
        int frontOverhang = carportService.getFrontOverhang();

        // Beregner stolpernes synlige højde
        double postHeight = height - BEAM_HEIGHT;

        // Tegner stolperne i den synlige stolperække
        for (int i = 0; i < postsPerSide; i++) {

            double x = DRAWING_MARGIN
                    + frontOverhang
                    + i * postDistance
                    - POST_SIZE / 2;

            double y = DRAWING_MARGIN + BEAM_HEIGHT;

            drawRectangle(svg, x, y,
                    POST_SIZE, postHeight, "svg-post");
        }

        // Tegner remmen
        drawRectangle(svg,
                DRAWING_MARGIN,
                DRAWING_MARGIN,
                length,
                BEAM_HEIGHT,
                "svg-beam");

        // Viser carportens længde
        drawText(svg,
                DRAWING_MARGIN + length / 2.0,
                DRAWING_MARGIN - 25,
                "Længde: " + length + " cm");

        // Viser carportens højde
        drawText(svg,
                DRAWING_MARGIN + length / 2.0,
                DRAWING_MARGIN + height + 35,
                "Højde: " + height + " cm");

        svg.append("</svg>");

        return svg.toString();
    }
}