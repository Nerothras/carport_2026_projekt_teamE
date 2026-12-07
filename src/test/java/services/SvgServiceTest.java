package services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SvgServiceTest {

    private CarportService carportService;
    private SvgService svgService;

    // Opretter services inden hver test
    @BeforeEach
    void setUp() {
        carportService = new CarportService();
        svgService = new SvgService(carportService);
    }

    // Tester at tegningen ovenfra genererer SVG
    @Test
    void testGenerateTopView() {

        String svg = svgService.generateTopView(600, 780, 250);

        assertTrue(svg.startsWith("<svg"));
        assertTrue(svg.endsWith("</svg>"));
    }

    // Tester at tegningen fra siden genererer SVG
    @Test
    void testGenerateSideView() {

        String svg = svgService.generateSideView(600, 780, 250);

        assertTrue(svg.startsWith("<svg"));
        assertTrue(svg.endsWith("</svg>"));
    }

    // Tester antallet af stolper set ovenfra
    @Test
    void testTopViewPostCount() {

        String svg = svgService.generateTopView(600, 780, 250);

        assertEquals(8, countOccurrences(svg, "class='svg-post'"));
    }

    // Tester antallet af spær
    @Test
    void testTopViewRafterCount() {

        String svg = svgService.generateTopView(600, 780, 250);

        assertEquals(16, countOccurrences(svg, "class='svg-rafter'"));
    }

    // Tester antallet af remmerækker
    @Test
    void testTopViewBeamCount() {

        String svg = svgService.generateTopView(600, 780, 250);

        assertEquals(2, countOccurrences(svg, "class='svg-beam'"));
    }

    // Tester antallet af synlige stolper fra siden
    @Test
    void testSideViewPostCount() {

        String svg = svgService.generateSideView(600, 780, 250);

        assertEquals(4, countOccurrences(svg, "class='svg-post'"));
    }

    // Tester at tegningen ændrer sig ved nye dimensioner
    @Test
    void testDynamicDrawing() {

        String smallCarport =
                svgService.generateTopView(300, 600, 200);

        String largeCarport =
                svgService.generateTopView(800, 1000, 400);

        assertNotEquals(smallCarport, largeCarport);

        assertEquals(12,
                countOccurrences(smallCarport, "class='svg-rafter'"));

        assertEquals(20,
                countOccurrences(largeCarport, "class='svg-rafter'"));
    }

    // Tester ugyldige dimensioner ved tegning ovenfra
    @Test
    void testInvalidTopViewDimensions() {

        assertThrows(IllegalArgumentException.class,
                () -> svgService.generateTopView(200, 780, 250));
    }

    // Tester ugyldige dimensioner ved tegning fra siden
    @Test
    void testInvalidSideViewDimensions() {

        assertThrows(IllegalArgumentException.class,
                () -> svgService.generateSideView(600, 780, 500));
    }

    // Hjælpemetode til at tælle forekomster i SVG
    private int countOccurrences(String svg, String searchText) {

        return (svg.length() - svg.replace(searchText, "").length())
                / searchText.length();
    }
}