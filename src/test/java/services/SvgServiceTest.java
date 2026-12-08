package services;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

// Unit-test af tegningerne. Antallet af stolper, spær og remme skal passe med styklisten
class SvgServiceTest {

    private final SvgService svgService = new SvgService(new BomCalculator());

    // 600 x 780 set ovenfra: 8 stolper, 14 spær og 2 remme, som i styklisten
    @Test
    void topViewMatchesBom600x780() {
        String svg = svgService.generateTopView(600, 780);

        assertTrue(svg.startsWith("<svg"));
        assertTrue(svg.endsWith("</svg>"));
        assertEquals(8, count(svg, "class='svg-post'"));
        assertEquals(14, count(svg, "class='svg-rafter'"));
        assertEquals(2, count(svg, "class='svg-beam'"));
    }

    // 300 x 480 set ovenfra: 6 stolper og 9 spær
    @Test
    void topViewMatchesBom300x480() {
        String svg = svgService.generateTopView(300, 480);

        assertEquals(6, count(svg, "class='svg-post'"));
        assertEquals(9, count(svg, "class='svg-rafter'"));
    }

    // Fra siden ses kun stolperne i den ene side, og højden er den faste højde
    @Test
    void sideViewShowsOneSideAndFixedHeight() {
        String svg = svgService.generateSideView(780);

        assertEquals(4, count(svg, "class='svg-post'"));
        assertTrue(svg.contains("Højde: " + SvgService.CARPORT_HEIGHT + " cm"));
    }

    // Tæller hvor mange gange teksten står i SVG'en
    private int count(String svg, String text) {
        return (svg.length() - svg.replace(text, "").length()) / text.length();
    }
}
