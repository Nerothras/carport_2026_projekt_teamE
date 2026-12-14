package services;

import org.junit.jupiter.api.Test;

import java.util.List;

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

    // US-11 AC-4: ved 600 x 780 står remmene 35 cm inde fra siderne, den forreste stolpe 100 cm fra forenden
    // og den bageste 30 cm fra bagenden. Tegningen har 80 cm margen, og en rem er 4,5 cm bred
    @Test
    void beamsAndPostsArePlacedLikeTheBom600x780() {
        String svg = svgService.generateTopView(600, 780);
        List<Double> posts = new BomCalculator().postPositions(780);

        // Remmens midte 35 cm fra siden: 80 + 35 - 2,25 = 112,8 og 80 + 565 - 2,25 = 642,8
        assertTrue(svg.contains("class='svg-beam' x='80.0' y='112.8'"));
        assertTrue(svg.contains("class='svg-beam' x='80.0' y='642.8'"));
        assertEquals(100.0, posts.get(0));
        assertEquals(750.0, posts.get(posts.size() - 1));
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
