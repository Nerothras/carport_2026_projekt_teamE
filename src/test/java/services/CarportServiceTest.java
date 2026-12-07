package services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;

class CarportServiceTest {

    private CarportService carportService;

    // Opretter et nyt serviceobjekt inden hver test
    @BeforeEach
    void setUp() {
        carportService = new CarportService();
    }


   //TEST AF ALLE DIMITIONER

    // Tester gyldige dimensioner
    @Test
    void testValidDimensions() {

        Assertions.assertDoesNotThrow(() ->
                carportService.validateDimensions(400, 600, 230));
    }


    // Tester de mindst tilladte dimensioner
    @Test
    void testMinimumDimensions() {

        Assertions.assertDoesNotThrow(() ->
                carportService.validateDimensions(300, 600, 200));
    }


    // Tester de størst tilladte dimensioner
    @Test
    void testMaximumDimensions() {

        Assertions.assertDoesNotThrow(() ->
                carportService.validateDimensions(800, 1000, 400));
    }


    // Tester ugyldig bredde
    @Test
    void testInvalidWidth() {

        Assertions.assertThrows(IllegalArgumentException.class, () ->
                carportService.validateDimensions(299, 600, 230));

        Assertions.assertThrows(IllegalArgumentException.class, () ->
                carportService.validateDimensions(801, 600, 230));
    }


    // Tester ugyldig længde
    @Test
    void testInvalidLength() {

        Assertions.assertThrows(IllegalArgumentException.class, () ->
                carportService.validateDimensions(400, 599, 230));

        Assertions.assertThrows(IllegalArgumentException.class, () ->
                carportService.validateDimensions(400, 1001, 230));
    }


    // Tester ugyldig højde
    @Test
    void testInvalidHeight() {

        Assertions.assertThrows(IllegalArgumentException.class, () ->
                carportService.validateDimensions(400, 600, 199));

        Assertions.assertThrows(IllegalArgumentException.class, () ->
                carportService.validateDimensions(400, 600, 401));
    }


    // ==========================================
    // AREALBEREGNING
    // ==========================================

    // Tester carportens areal i kvadratmeter
    @Test
    void testCalculateArea() {

        double area = carportService.calculateArea(400, 600);

        Assertions.assertEquals(24.0, area, 0.0001);
    }


    // ==========================================
    // STOLPEBEREGNING
    // ==========================================

    // Tester længden mellem første og sidste stolpe
    @Test
    void testCalculateSupportLength() {

        Assertions.assertEquals(470,
                carportService.calculateSupportLength(600));

        Assertions.assertEquals(870,
                carportService.calculateSupportLength(1000));
    }


    // Tester antal stolper pr. side
    @Test
    void testCalculatePostsPerSide() {

        Assertions.assertEquals(3,
                carportService.calculatePostsPerSide(600));

        Assertions.assertEquals(4,
                carportService.calculatePostsPerSide(1000));
    }


    // Tester det samlede antal stolper
    @Test
    void testCalculateTotalPosts() {

        Assertions.assertEquals(6,
                carportService.calculateTotalPosts(600));

        Assertions.assertEquals(8,
                carportService.calculateTotalPosts(1000));
    }


    // Tester afstanden mellem stolperne
    @Test
    void testCalculatePostDistance() {

        Assertions.assertEquals(235.0,
                carportService.calculatePostDistance(600), 0.0001);

        Assertions.assertEquals(290.0,
                carportService.calculatePostDistance(1000), 0.0001);
    }


    // Tester afstanden mellem de to stolperækker
    @Test
    void testCalculatePostRowDistance() {

        Assertions.assertEquals(230,
                carportService.calculatePostRowDistance(300));

        Assertions.assertEquals(730,
                carportService.calculatePostRowDistance(800));
    }


    // Tester grænsen for tilføjelse af ekstra stolper
    @Test
    void testPostDistanceBoundary() {

        Assertions.assertEquals(6,
                carportService.calculateTotalPosts(750));

        Assertions.assertEquals(8,
                carportService.calculateTotalPosts(751));
    }


    // ==========================================
    // SPÆRBEREGNING - MAKSIMALT 55 CM AFSTAND
    // ==========================================

    // Tester det samlede antal spær
    @Test
    void testCalculateTotalRafters() {

        Assertions.assertEquals(12,
                carportService.calculateTotalRafters(600));

        Assertions.assertEquals(16,
                carportService.calculateTotalRafters(780));

        Assertions.assertEquals(20,
                carportService.calculateTotalRafters(1000));
    }


    // Tester den faktiske afstand mellem spærene
    @Test
    void testCalculateRafterDistance() {

        Assertions.assertEquals(54.5455,
                carportService.calculateRafterDistance(600), 0.0001);

        Assertions.assertEquals(52.0,
                carportService.calculateRafterDistance(780), 0.0001);

        Assertions.assertEquals(52.6316,
                carportService.calculateRafterDistance(1000), 0.0001);
    }


    // Tester længden på spærene
    @Test
    void testCalculateRafterLength() {

        Assertions.assertEquals(300,
                carportService.calculateRafterLength(300));

        Assertions.assertEquals(600,
                carportService.calculateRafterLength(600));

        Assertions.assertEquals(800,
                carportService.calculateRafterLength(800));
    }


    // Tester grænsen for tilføjelse af et ekstra spær
    @Test
    void testRafterDistanceBoundary() {

        Assertions.assertEquals(12,
                carportService.calculateTotalRafters(605));

        Assertions.assertEquals(13,
                carportService.calculateTotalRafters(606));

        Assertions.assertEquals(13,
                carportService.calculateTotalRafters(660));

        Assertions.assertEquals(14,
                carportService.calculateTotalRafters(661));
    }


    // Tester at spærafstanden aldrig overstiger 55 cm
    @Test
    void testMaximumRafterDistance() {

        for (int length = 600; length <= 1000; length++) {

            double distance =
                    carportService.calculateRafterDistance(length);

            Assertions.assertTrue(distance <= 55.0);
        }
    }


    // ==========================================
    // REMMEBEREGNING
    // ==========================================

    // Tester antal remmerækker
    @Test
    void testCalculateBeamRows() {

        Assertions.assertEquals(2,
                carportService.calculateBeamRows());
    }


    // Tester længden på hver remmerække
    @Test
    void testCalculateBeamLength() {

        Assertions.assertEquals(600,
                carportService.calculateBeamLength(600));

        Assertions.assertEquals(780,
                carportService.calculateBeamLength(780));

        Assertions.assertEquals(1000,
                carportService.calculateBeamLength(1000));
    }


    // Tester remmenes samlede længde
    @Test
    void testCalculateTotalBeamLength() {

        Assertions.assertEquals(1200,
                carportService.calculateTotalBeamLength(600));

        Assertions.assertEquals(1560,
                carportService.calculateTotalBeamLength(780));

        Assertions.assertEquals(2000,
                carportService.calculateTotalBeamLength(1000));
    }


    // Tester remmenes samlede længde ved alle tilladte længder
    @Test
    void testBeamLengthForAllDimensions() {

        for (int length = 600; length <= 1000; length++) {

            Assertions.assertEquals(length * 2,
                    carportService.calculateTotalBeamLength(length));
        }
    }


    // ==========================================
    // STERNBEREGNING
    // ==========================================

    // Tester sternlængden langs carportens langsider
    @Test
    void testCalculateLongitudinalFasciaLength() {

        Assertions.assertEquals(1200,
                carportService.calculateLongitudinalFasciaLength(600));

        Assertions.assertEquals(1560,
                carportService.calculateLongitudinalFasciaLength(780));

        Assertions.assertEquals(2000,
                carportService.calculateLongitudinalFasciaLength(1000));
    }


    // Tester sternlængden langs carportens kortsider
    @Test
    void testCalculateTransverseFasciaLength() {

        Assertions.assertEquals(600,
                carportService.calculateTransverseFasciaLength(300));

        Assertions.assertEquals(1200,
                carportService.calculateTransverseFasciaLength(600));

        Assertions.assertEquals(1600,
                carportService.calculateTransverseFasciaLength(800));
    }


    // Tester den samlede sternlængde
    @Test
    void testCalculateTotalFasciaLength() {

        Assertions.assertEquals(2000,
                carportService.calculateTotalFasciaLength(400, 600));

        Assertions.assertEquals(2760,
                carportService.calculateTotalFasciaLength(600, 780));
    }


    // Tester sternlængden ved minimums- og maksimumsdimensioner
    @Test
    void testFasciaLengthBoundary() {

        Assertions.assertEquals(1800,
                carportService.calculateTotalFasciaLength(300, 600));

        Assertions.assertEquals(3600,
                carportService.calculateTotalFasciaLength(800, 1000));
    }
}