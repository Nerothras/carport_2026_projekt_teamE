package services;

import java.util.List;
import java.util.Locale;

// Laver tegningerne af carporten som SVG. Stolper og spær placeres med de samme regler som styklisten,
// så tegningen og styklisten altid passer sammen
public class SvgService {

    // Carportens faste højde i cm. Gruppen har valgt 250 cm
    public static final int CARPORT_HEIGHT = 250;

    // Plads omkring tegningen til mål og tekst
    private static final int DRAWING_MARGIN = 80;

    // Materialernes mål i cm
    private static final double BEAM_WIDTH = 4.5;
    private static final double RAFTER_WIDTH = 4.5;
    private static final double POST_SIZE = 9.7;
    private static final double BEAM_HEIGHT = 19.5;

    private final BomCalculator bomCalculator;

    // Får beregneren udefra, så tegningen bruger de samme regler som styklisten
    public SvgService(BomCalculator bomCalculator) {
        this.bomCalculator = bomCalculator;
    }

    // Tegner carporten set ovenfra. Forenden er til venstre. Målene skal være tjekket af CarportValidator først
    public String generateTopView(int width, int length) {
        StringBuilder svg = new StringBuilder();
        startSvg(svg, length + 2 * DRAWING_MARGIN, width + 2 * DRAWING_MARGIN, "Carport set ovenfra");

        drawBeams(svg, width, length);
        drawRafters(svg, width, length);
        drawPosts(svg, width, length);
        drawRectangle(svg, DRAWING_MARGIN, DRAWING_MARGIN, length, width, "svg-fascia");
        drawText(svg, DRAWING_MARGIN + length / 2.0, DRAWING_MARGIN - 25, "Længde: " + length + " cm");
        drawText(svg, DRAWING_MARGIN + length / 2.0, DRAWING_MARGIN + width + 45, "Bredde: " + width + " cm");

        svg.append("</svg>");
        return svg.toString();
    }

    // Tegner carporten set fra siden med den faste højde. Kun stolperne i den nærmeste side kan ses
    public String generateSideView(int length) {
        StringBuilder svg = new StringBuilder();
        startSvg(svg, length + 2 * DRAWING_MARGIN, CARPORT_HEIGHT + 2 * DRAWING_MARGIN, "Carport set fra siden");

        // Stolperne står under remmen, så deres synlige højde er højden minus remmen
        double postHeight = CARPORT_HEIGHT - BEAM_HEIGHT;
        for (double position : bomCalculator.postPositions(length)) {
            drawRectangle(svg, DRAWING_MARGIN + position - POST_SIZE / 2, DRAWING_MARGIN + BEAM_HEIGHT,
                    POST_SIZE, postHeight, "svg-post");
        }
        drawRectangle(svg, DRAWING_MARGIN, DRAWING_MARGIN, length, BEAM_HEIGHT, "svg-beam");

        drawText(svg, DRAWING_MARGIN + length / 2.0, DRAWING_MARGIN - 25, "Længde: " + length + " cm");
        drawText(svg, DRAWING_MARGIN + length / 2.0, DRAWING_MARGIN + CARPORT_HEIGHT + 45, "Højde: " + CARPORT_HEIGHT + " cm");

        svg.append("</svg>");
        return svg.toString();
    }

    // To remme i hele længden, 35 cm inde fra hver side
    private void drawBeams(StringBuilder svg, int width, int length) {
        for (double y : sideRows(width)) {
            drawRectangle(svg, DRAWING_MARGIN, DRAWING_MARGIN + y - BEAM_WIDTH / 2, length, BEAM_WIDTH, "svg-beam");
        }
    }

    // Spærene fordeles med lige stor afstand fra forenden til bagenden og går over hele bredden
    private void drawRafters(StringBuilder svg, int width, int length) {
        int rafters = bomCalculator.rafterCount(length);
        double spacing = (double) length / (rafters - 1);
        for (int i = 0; i < rafters; i++) {
            drawRectangle(svg, DRAWING_MARGIN + i * spacing - RAFTER_WIDTH / 2, DRAWING_MARGIN, RAFTER_WIDTH, width, "svg-rafter");
        }
    }

    // Stolperne står under remmene på de samme pladser, som styklisten regner med
    private void drawPosts(StringBuilder svg, int width, int length) {
        List<Double> positions = bomCalculator.postPositions(length);
        for (double y : sideRows(width)) {
            for (double x : positions) {
                drawRectangle(svg, DRAWING_MARGIN + x - POST_SIZE / 2, DRAWING_MARGIN + y - POST_SIZE / 2,
                        POST_SIZE, POST_SIZE, "svg-post");
            }
        }
    }

    // Afstanden fra carportens ene side til de to rækker med stolper og remme
    private double[] sideRows(int width) {
        return new double[]{BomCalculator.SIDE_OVERHANG, width - BomCalculator.SIDE_OVERHANG};
    }

    // Starter SVG-tegningen med en viewBox, så den skalerer med siden
    private void startSvg(StringBuilder svg, double width, double height, String label) {
        svg.append("<svg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 ")
                .append(number(width)).append(" ").append(number(height))
                .append("' role='img' aria-label='").append(label).append("'>");
    }

    // Tegner et rektangel med en CSS-klasse, så farverne står i CSS-filen
    private void drawRectangle(StringBuilder svg, double x, double y, double width, double height, String cssClass) {
        svg.append("<rect class='").append(cssClass).append("'")
                .append(" x='").append(number(x)).append("'")
                .append(" y='").append(number(y)).append("'")
                .append(" width='").append(number(width)).append("'")
                .append(" height='").append(number(height)).append("'/>");
    }

    // Skriver en tekst centreret om punktet
    private void drawText(StringBuilder svg, double x, double y, String text) {
        svg.append("<text class='svg-dimension-text' x='").append(number(x))
                .append("' y='").append(number(y)).append("'>").append(text).append("</text>");
    }

    // Skriver et tal med punktum og én decimal, som SVG kræver, uanset computerens sprog
    private String number(double value) {
        return String.format(Locale.ROOT, "%.1f", value);
    }
}
