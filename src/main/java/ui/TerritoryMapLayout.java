package ui;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public final class TerritoryMapLayout {

    public static final double MAP_WIDTH = 850;
    public static final double MAP_HEIGHT = 566;

    public static final Map<String, Position> POSITIONS = createPositions();

    private TerritoryMapLayout() {
    }

    private static Map<String, Position> createPositions() {
        Map<String, Position> positions = new LinkedHashMap<>();

        positions.put("Alaska", new Position(52, 98, 23, 67));
        positions.put("Northwest Territory", new Position(106, 78, 120, 60));
        positions.put("Greenland", new Position(282, 66, 254, 36));
        positions.put("Alberta", new Position(116, 138, 84, 108));
        positions.put("Ontario", new Position(175, 130, 143, 138));
        positions.put("Quebec", new Position(233, 130, 203, 140));
        positions.put(
                "Western United States",
                new Position(137, 190, 89, 167));
        positions.put(
                "Eastern United States",
                new Position(155, 224, 173, 192));
        positions.put("Central America", new Position(148, 296, 98, 250));

        positions.put("Venezuela", new Position(176, 334, 164, 307));
        positions.put("Peru", new Position(210, 404, 140, 380));
        positions.put("Brazil", new Position(261, 400, 226, 359));
        positions.put("Argentina", new Position(204, 490, 180, 450));

        positions.put("Iceland", new Position(355, 118, 323, 91));
        positions.put("Scandinavia", new Position(423, 109, 393, 77));
        positions.put("Ukraine", new Position(501, 161, 472, 119));
        positions.put("Great Britain", new Position(354, 184, 301, 166));
        positions.put("Northern Europe", new Position(412, 204, 392, 162));
        positions.put("Western Europe", new Position(354, 277, 324, 233));
        positions.put("Southern Europe", new Position(421, 236, 395, 243));

        positions.put("North Africa", new Position(388, 372, 354, 341));
        positions.put("Egypt", new Position(454, 343, 424, 317));
        positions.put("East Africa", new Position(492, 387, 504, 398));
        positions.put("Congo", new Position(459, 445, 423, 415));
        positions.put("South Africa", new Position(454, 524, 422, 492));
        positions.put("Madagascar", new Position(531, 520, 507, 490));

        positions.put("Ural", new Position(581, 141, 547, 104));
        positions.put("Siberia", new Position(630, 104, 594, 65));
        positions.put("Yakutsk", new Position(686, 78, 664, 47));
        positions.put("Kamchatka", new Position(744, 90, 738, 57));
        positions.put("Irkutsk", new Position(686, 125, 644, 140));
        positions.put("Mongolia", new Position(693, 205, 661, 174));
        positions.put("Japan", new Position(775, 213, 779, 196));
        positions.put("Afghanistan", new Position(569, 225, 537, 193));
        positions.put("China", new Position(667, 241, 649, 254));
        positions.put("Middle East", new Position(515, 290, 485, 312));
        positions.put("India", new Position(622, 328, 586, 288));
        positions.put("Siam", new Position(700, 334, 654, 307));

        positions.put("Indonesia", new Position(702, 409, 672, 420));
        positions.put("New Guinea", new Position(772, 384, 752, 395));
        positions.put("Western Australia", new Position(733, 480, 712, 494));
        positions.put("Eastern Australia", new Position(792, 478, 792, 494));

        return Collections.unmodifiableMap(positions);
    }

    public static final class Position {
        private double buttonX;
        private double buttonY;
        private double labelX;
        private double labelY;

        public Position(double buttonX,
                        double buttonY,
                        double labelX,
                        double labelY) {
            this.buttonX = buttonX;
            this.buttonY = buttonY;
            this.labelX = labelX;
            this.labelY = labelY;
        }

        public double getButtonX() {
            return buttonX;
        }

        public void setButtonX(double buttonX) {
            this.buttonX = buttonX;
        }

        public double getButtonY() {
            return buttonY;
        }

        public void setButtonY(double buttonY) {
            this.buttonY = buttonY;
        }

        public double getLabelX() {
            return labelX;
        }

        public void setLabelX(double labelX) {
            this.labelX = labelX;
        }

        public double getLabelY() {
            return labelY;
        }

        public void setLabelY(double labelY) {
            this.labelY = labelY;
        }
    }
}

