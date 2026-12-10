package services;

import entities.BomLine;
import entities.MaterialVariant;
import exceptions.ValidationException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// Unit-test af beregningen af styklisten. Materialerne laves i testen, så der ikke skal bruges en database
class BomCalculatorTest {

    private static final List<Integer> STANDARD_LENGTHS = List.of(300, 360, 420, 480, 540, 600);

    private final BomCalculator calculator = new BomCalculator();

    // Laver de samme materialer, som ligger i 02-data.sql
    private List<MaterialVariant> variants() {
        List<MaterialVariant> variants = new ArrayList<>();
        variants.add(new MaterialVariant(1, BomCalculator.POST, "97x97 mm trykimp. stolpe", "stk", new BigDecimal("50.00"), true, 300));
        int id = 2;
        for (int length : STANDARD_LENGTHS) {
            variants.add(new MaterialVariant(id++, BomCalculator.BEAM, "45x195 mm spærtræ ubh.", "stk", new BigDecimal("40.00"), true, length));
            variants.add(new MaterialVariant(id++, BomCalculator.RAFTER, "45x195 mm spærtræ ubh.", "stk", new BigDecimal("40.00"), true, length));
            variants.add(new MaterialVariant(id++, BomCalculator.UNDER_FASCIA, "25x200 mm trykimp. brædt", "stk", new BigDecimal("30.00"), true, length));
            variants.add(new MaterialVariant(id++, BomCalculator.OVER_FASCIA, "25x125 mm trykimp. brædt", "stk", new BigDecimal("20.00"), true, length));
        }
        return variants;
    }

    // Summerer antallet af stk i én kategori og én længde
    private int count(List<BomLine> lines, String category, int lengthCm) {
        return lines.stream()
                .filter(line -> line.getVariant().getCategory().equals(category))
                .filter(line -> line.getVariant().getLengthCm() == lengthCm)
                .mapToInt(BomLine::getQuantity)
                .sum();
    }

    // US-3 AC-1, AC-3 og AC-5: 600 x 780 giver 8 stolper, 14 spær i 600 cm og remme på 2 x 360 og 2 x 480,
    // samlet over den anden stolpe
    @Test
    void controlValues600x780() throws Exception {
        List<BomLine> lines = calculator.calculate(600, 780, variants());
        assertEquals(8, count(lines, BomCalculator.POST, 300));
        assertEquals(14, count(lines, BomCalculator.RAFTER, 600));
        assertEquals(2, count(lines, BomCalculator.BEAM, 360));
        assertEquals(2, count(lines, BomCalculator.BEAM, 480));
        assertEquals(2, calculator.beamJointPost(780, STANDARD_LENGTHS));
    }

    // US-3 AC-6: 420 x 660 giver 6 stolper, 12 spær i 420, 2 remme i 420 og 2 i 300
    @Test
    void controlValues420x660() throws Exception {
        List<BomLine> lines = calculator.calculate(420, 660, variants());
        assertEquals(6, count(lines, BomCalculator.POST, 300));
        assertEquals(12, count(lines, BomCalculator.RAFTER, 420));
        assertEquals(2, count(lines, BomCalculator.BEAM, 420));
        assertEquals(2, count(lines, BomCalculator.BEAM, 300));
    }

    // US-3 AC-7: 300 x 480 giver 6 stolper, 9 spær i 300 og 2 remme i 480 uden samling
    @Test
    void controlValues300x480() throws Exception {
        List<BomLine> lines = calculator.calculate(300, 480, variants());
        assertEquals(6, count(lines, BomCalculator.POST, 300));
        assertEquals(9, count(lines, BomCalculator.RAFTER, 300));
        assertEquals(2, count(lines, BomCalculator.BEAM, 480));
        assertEquals(0, calculator.beamJointPost(480, STANDARD_LENGTHS));
    }

    // US-9 AC-1 til AC-3: 600 x 780 giver under- og overstern med ét bræt på 600 cm foran
    // og 300 + 480 cm i hver side, så hele bredden og længden er dækket
    @Test
    void fasciaCoversFrontAndBothSides600x780() throws Exception {
        List<BomLine> lines = calculator.calculate(600, 780, variants());
        for (String fascia : List.of(BomCalculator.UNDER_FASCIA, BomCalculator.OVER_FASCIA)) {
            assertEquals(1, count(lines, fascia, 600));
            assertEquals(2, count(lines, fascia, 300));
            assertEquals(2, count(lines, fascia, 480));
        }
        List<Integer> side = calculator.fasciaPieces(780, STANDARD_LENGTHS);
        assertTrue(side.stream().mapToInt(Integer::intValue).sum() >= 780);
    }

    // US-3 AC-10: findes der ikke spær, der er lange nok, kastes en fejl
    @Test
    void missingLongEnoughMaterialThrows() {
        List<MaterialVariant> shortOnly = variants().stream()
                .filter(variant -> variant.getLengthCm() <= 480)
                .toList();
        assertThrows(ValidationException.class, () -> calculator.calculate(600, 780, shortOnly));
    }
}
