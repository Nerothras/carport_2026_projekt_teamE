package services;

public class CarportService {

    // Tilladte dimensioner i centimeter
    private final int MIN_WIDTH = 300;
    private final int MAX_WIDTH = 800;

    private final int MIN_LENGTH = 600;
    private final int MAX_LENGTH = 1000;

    private final int MIN_HEIGHT = 200;
    private final int MAX_HEIGHT = 400;

    // Beregningsregler for stolper
    private final int MAX_POST_DISTANCE = 310;
    private final int FRONT_OVERHANG = 100;
    private final int REAR_OVERHANG = 30;
    private final int SIDE_OVERHANG = 35;
    private final int POST_ROWS = 2;

    // Beregningsregel for spær
    private final int MAX_RAFTER_DISTANCE = 55;

    // Beregningsregel for remme
    private final int BEAM_ROWS = 2;


    // Validerer kundens indtastede dimensioner
    public void validateDimensions(int width, int length, int height) {

        if (width < MIN_WIDTH || width > MAX_WIDTH) {
            throw new IllegalArgumentException(
                    "Bredden skal være mellem 300 og 800 cm."
            );
        }

        if (length < MIN_LENGTH || length > MAX_LENGTH) {
            throw new IllegalArgumentException(
                    "Længden skal være mellem 600 og 1000 cm."
            );
        }

        if (height < MIN_HEIGHT || height > MAX_HEIGHT) {
            throw new IllegalArgumentException(
                    "Højden skal være mellem 200 og 400 cm."
            );
        }
    }


    // Beregner carportens areal i kvadratmeter
    public double calculateArea(int width, int length) {

        return (width / 100.0) * (length / 100.0);
    }


    // Beregner længden mellem første og sidste stolpe
    public int calculateSupportLength(int length) {

        return length - FRONT_OVERHANG - REAR_OVERHANG;
    }


    // Beregner antal stolper på hver side
    public int calculatePostsPerSide(int length) {

        int supportLength = calculateSupportLength(length);

        int intervals = (int) Math.ceil(
                (double) supportLength / MAX_POST_DISTANCE
        );

        return intervals + 1;
    }


    // Beregner det samlede antal stolper
    public int calculateTotalPosts(int length) {

        return calculatePostsPerSide(length) * POST_ROWS;
    }


    // Beregner den faktiske afstand mellem stolperne
    public double calculatePostDistance(int length) {

        int supportLength = calculateSupportLength(length);

        int intervals = calculatePostsPerSide(length) - 1;

        return (double) supportLength / intervals;
    }


    // Beregner afstanden mellem de to stolperækker
    public int calculatePostRowDistance(int width) {

        return width - (2 * SIDE_OVERHANG);
    }

    // Beregner det samlede antal spær
    public int calculateTotalRafters(int length) {

        int intervals = (int) Math.ceil(
                (double) length / MAX_RAFTER_DISTANCE
        );

        return intervals + 1;
    }


    // Beregner den faktiske afstand mellem spærene
    public double calculateRafterDistance(int length) {

        int intervals = calculateTotalRafters(length) - 1;

        return (double) length / intervals;
    }


    // Beregner længden på hvert spær
    public int calculateRafterLength(int width) {

        return width;
    }

    // Returnerer antal remmerækker
    public int calculateBeamRows() {

        return BEAM_ROWS;
    }


    // Beregner længden på hver remmerække i centimeter
    public int calculateBeamLength(int length) {

        return length;
    }


    // Beregner remmenes samlede længde i centimeter
    public int calculateTotalBeamLength(int length) {

        return calculateBeamLength(length) * calculateBeamRows();
    }

    // Beregner samlet sternlængde langs carportens langsider
    public int calculateLongitudinalFasciaLength(int length) {

        return length * 2;
    }


    // Beregner samlet sternlængde langs carportens kortsider
    public int calculateTransverseFasciaLength(int width) {

        return width * 2;
    }


    // Beregner den samlede sternlængde i centimeter
    public int calculateTotalFasciaLength(int width, int length) {

        return calculateLongitudinalFasciaLength(length)
                + calculateTransverseFasciaLength(width);
    }

    // Returnerer overhænget foran carporten
    public int getFrontOverhang() {
        return FRONT_OVERHANG;
    }
}