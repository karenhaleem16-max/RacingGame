package racinggame.track;

import racinggame.model.Vehicle;

public class OilSpill extends TrackObject {

    public static final double DURATION = 1.0;

    public OilSpill(double x, double y) {
        super(x, y, 80, 80);
    }

    @Override
    public void applyEffect(Vehicle v) {
        v.slipOnOil(DURATION);
    }

    @Override
    public String getKind() {
        return "OIL";
    }
}