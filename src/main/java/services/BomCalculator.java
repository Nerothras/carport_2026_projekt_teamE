package services;

import entities.BomLine;
import entities.MaterialVariant;
import exceptions.ValidationException;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

// Beregner styklisten med stolper, remme, spær og stern ud fra bredde og længde.
// Kender ikke til databasen. Materialerne bliver givet med som en liste, så beregningen kan testes uden database
public class BomCalculator {

    public static final String POST = "stolpe";
    public static final String BEAM = "rem";
    public static final String RAFTER = "spær";
    public static final String UNDER_FASCIA = "understern";
    public static final String OVER_FASCIA = "overstern";

    public static final int FRONT_OVERHANG = 100;
    public static final int BACK_OVERHANG = 30;
    public static final int SIDE_OVERHANG = 35;
    public static final int MAX_POST_SPAN = 310;
    public static final int MAX_RAFTER_SPACING = 60;
    public static final int MAX_SINGLE_BEAM = 600;

    // Lille margen, så fx 360,0000001 cm stadig passer i et stykke på 360 cm
    private static final double TOLERANCE = 0.001;

    // Laver hele styklisten. variants er alle materialer med længde, fx hentet fra databasen
    public List<BomLine> calculate(int widthCm, int lengthCm, List<MaterialVariant> variants) throws ValidationException {
        List<BomLine> lines = new ArrayList<>();
        lines.add(postLine(lengthCm, variants));
        lines.addAll(beamLines(lengthCm, variants));
        lines.add(rafterLine(widthCm, lengthCm, variants));
        lines.addAll(fasciaLines(widthCm, lengthCm, variants, UNDER_FASCIA, "Understernbrædder"));
        lines.addAll(fasciaLines(widthCm, lengthCm, variants, OVER_FASCIA, "Oversternbrædder"));
        return lines;
    }

    // Antal stolper i hver side: ceil((længde - 130) / 310) + 1, dog mindst 2
    public int postsPerSide(int lengthCm) {
        int span = lengthCm - FRONT_OVERHANG - BACK_OVERHANG;
        int posts = (int) Math.ceil((double) span / MAX_POST_SPAN) + 1;
        return Math.max(2, posts);
    }

    // Stolpernes placering målt fra forenden. Den forreste står 100 cm fra forenden, den bageste 30 cm fra bagenden,
    // og resten fordeles med lige stor afstand imellem
    public List<Double> postPositions(int lengthCm) {
        int posts = postsPerSide(lengthCm);
        double spacing = (double) (lengthCm - FRONT_OVERHANG - BACK_OVERHANG) / (posts - 1);
        List<Double> positions = new ArrayList<>();
        for (int i = 0; i < posts; i++) {
            positions.add(FRONT_OVERHANG + i * spacing);
        }
        return positions;
    }

    // Antal spær: ceil(længde / 60) + 1, så der højst er 60 cm mellem to spær
    public int rafterCount(int lengthCm) {
        return (int) Math.ceil((double) lengthCm / MAX_RAFTER_SPACING) + 1;
    }

    // Længderne på remmens stykker i én side, forreste stykke først
    public List<Integer> beamPieces(int lengthCm, List<Integer> standardLengths) throws ValidationException {
        return splitBeam(lengthCm, standardLengths).pieces();
    }

    // Nummeret på den stolpe, remmen samles over, talt fra forenden. 0 betyder, at remmen ikke samles
    public int beamJointPost(int lengthCm, List<Integer> standardLengths) throws ValidationException {
        return splitBeam(lengthCm, standardLengths).jointPost();
    }

    // Resultatet af at dele remmen: hvilken stolpe den samles over, og stykkernes længder
    private record BeamSplit(int jointPost, List<Integer> pieces) {
    }

    // Højst 600 cm: ét stykke i den korteste standardlængde, der er lang nok.
    // Længere: remmen samles over en af de midterste stolper, og der vælges den stolpe, der giver mindst træ i alt.
    // Giver to stolper lige meget træ, vælges den forreste
    private BeamSplit splitBeam(int lengthCm, List<Integer> standardLengths) throws ValidationException {
        if (lengthCm <= MAX_SINGLE_BEAM) {
            return new BeamSplit(0, List.of(shortestFitting(lengthCm, standardLengths, BEAM)));
        }

        List<Double> positions = postPositions(lengthCm);
        BeamSplit best = null;
        int bestTotal = Integer.MAX_VALUE;
        // Den første og den sidste stolpe springes over, så samlingen altid ligger over en midterste stolpe
        for (int i = 1; i < positions.size() - 1; i++) {
            double joint = positions.get(i);
            try {
                int front = shortestFitting(joint, standardLengths, BEAM);
                int back = shortestFitting(lengthCm - joint, standardLengths, BEAM);
                // Kun en mindre total vinder, så den forreste stolpe beholdes ved lighed
                if (front + back < bestTotal) {
                    bestTotal = front + back;
                    best = new BeamSplit(i + 1, List.of(front, back));
                }
            } catch (ValidationException e) {
                // Samlingen over denne stolpe kræver et stykke, der ikke findes. Prøv den næste stolpe
            }
        }
        if (best == null) {
            throw new ValidationException("bom", "Der findes ikke rem i databasen, der er lang nok til en carport på " + lengthCm + " cm");
        }
        return best;
    }

    // Spærenes længde: den korteste standardlængde, der er mindst lige så lang som bredden
    public int rafterLength(int widthCm, List<Integer> standardLengths) throws ValidationException {
        return shortestFitting(widthCm, standardLengths, RAFTER);
    }

    // Linjen med stolper. Alle stolper er lige lange, så den korteste stolpe i databasen bruges
    private BomLine postLine(int lengthCm, List<MaterialVariant> variants) throws ValidationException {
        List<MaterialVariant> posts = byCategory(variants, POST);
        if (posts.isEmpty()) {
            throw new ValidationException("bom", "Der findes ingen stolper i databasen");
        }
        int perSide = postsPerSide(lengthCm);
        String instruction = "Stolper, " + perSide + " i hver side. Forreste står " + FRONT_OVERHANG
                + " cm fra forenden, bageste " + BACK_OVERHANG + " cm fra bagenden";
        return new BomLine(posts.get(0), perSide * 2, instruction);
    }

    // Linjerne med remme. Samles remmen, bliver der én linje for de forreste og én for de bageste stykker
    private List<BomLine> beamLines(int lengthCm, List<MaterialVariant> variants) throws ValidationException {
        List<MaterialVariant> beams = byCategory(variants, BEAM);
        BeamSplit split = splitBeam(lengthCm, lengthsOf(beams));

        List<BomLine> lines = new ArrayList<>();
        if (split.pieces().size() == 1) {
            lines.add(new BomLine(variantWithLength(beams, split.pieces().get(0)), 2,
                    "Remme i begge sider, lægges oven på stolperne"));
            return lines;
        }

        // Hvert stykke bruges i begge sider. To stykker af samme længde lægges sammen til én linje med 4 stk
        Map<Integer, Integer> countByLength = new TreeMap<>();
        for (int piece : split.pieces()) {
            countByLength.merge(piece, 2, Integer::sum);
        }
        for (Map.Entry<Integer, Integer> entry : countByLength.entrySet()) {
            lines.add(new BomLine(variantWithLength(beams, entry.getKey()), entry.getValue(),
                    "Remme i begge sider, samles over stolpe " + split.jointPost() + " fra forenden"));
        }
        return lines;
    }

    // Sternbrædderne til én side, så de tilsammen dækker hele længden med mindst muligt træ.
    // Er siden højst lige så lang som det længste bræt, bruges ét bræt. Ellers to, og ved lige meget træ vælges det korteste første bræt
    public List<Integer> fasciaPieces(int lengthCm, List<Integer> standardLengths) throws ValidationException {
        int longest = standardLengths.stream().max(Integer::compare).orElse(0);
        if (lengthCm <= longest) {
            return List.of(shortestFitting(lengthCm, standardLengths, "stern"));
        }

        List<Integer> best = null;
        for (int first : standardLengths.stream().sorted().toList()) {
            try {
                int second = shortestFitting(lengthCm - first, standardLengths, "stern");
                if (best == null || first + second < best.get(0) + best.get(1)) {
                    best = List.of(first, second);
                }
            } catch (ValidationException e) {
                // Det første bræt er for kort til, at et andet bræt kan dække resten. Prøv det næste
            }
        }
        if (best == null) {
            throw new ValidationException("bom", "Der findes ikke stern i databasen, der er lang nok til en carport på " + lengthCm + " cm");
        }
        return best;
    }

    // Linjerne med stern af én slags: ét bræt over hele bredden foran og brædder over hele længden i begge sider.
    // category er understern eller overstern, og name står forrest i brugsanvisningen
    private List<BomLine> fasciaLines(int widthCm, int lengthCm, List<MaterialVariant> variants,
                                      String category, String name) throws ValidationException {
        List<MaterialVariant> boards = byCategory(variants, category);
        List<Integer> lengths = lengthsOf(boards);

        List<BomLine> lines = new ArrayList<>();
        lines.add(new BomLine(variantWithLength(boards, shortestFitting(widthCm, lengths, category)), 1,
                name + " til forenden"));

        // Hvert stykke bruges i begge sider. To stykker af samme længde lægges sammen til én linje
        Map<Integer, Integer> countByLength = new TreeMap<>();
        for (int piece : fasciaPieces(lengthCm, lengths)) {
            countByLength.merge(piece, 2, Integer::sum);
        }
        for (Map.Entry<Integer, Integer> entry : countByLength.entrySet()) {
            lines.add(new BomLine(variantWithLength(boards, entry.getKey()), entry.getValue(),
                    name + " til begge sider"));
        }
        return lines;
    }

    // Linjen med spær, som går i ét stykke over hele bredden
    private BomLine rafterLine(int widthCm, int lengthCm, List<MaterialVariant> variants) throws ValidationException {
        List<MaterialVariant> rafters = byCategory(variants, RAFTER);
        int length = rafterLength(widthCm, lengthsOf(rafters));
        return new BomLine(variantWithLength(rafters, length), rafterCount(lengthCm),
                "Spær, lægges på remmene med højst " + MAX_RAFTER_SPACING + " cm afstand");
    }

    // Finder den korteste længde, der er mindst needed cm. Kaster en fejl, hvis ingen er lang nok
    private int shortestFitting(double needed, List<Integer> standardLengths, String category) throws ValidationException {
        return standardLengths.stream()
                .filter(length -> length + TOLERANCE >= needed)
                .min(Integer::compare)
                .orElseThrow(() -> new ValidationException("bom",
                        "Der findes ikke " + category + " i databasen, der er lang nok (" + Math.round(Math.ceil(needed)) + " cm)"));
    }

    // Alle varianter i én kategori sorteret efter længde, korteste først
    private List<MaterialVariant> byCategory(List<MaterialVariant> variants, String category) {
        return variants.stream()
                .filter(variant -> category.equals(variant.getCategory()))
                .sorted(Comparator.comparingInt(MaterialVariant::getLengthCm))
                .toList();
    }

    // Længderne af en liste varianter
    private List<Integer> lengthsOf(List<MaterialVariant> variants) {
        return variants.stream().map(MaterialVariant::getLengthCm).toList();
    }

    // Finder varianten med præcis den længde. Længden kommer fra listen selv, så den findes altid
    private MaterialVariant variantWithLength(List<MaterialVariant> variants, int lengthCm) {
        return variants.stream()
                .filter(variant -> variant.getLengthCm() == lengthCm)
                .findFirst()
                .orElseThrow();
    }
}
