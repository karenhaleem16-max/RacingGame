package racinggame.track;

import racinggame.model.Vehicle;

public class OilSpill extends TrackObject {

    public OilSpill(double x, double y) {
        super(x, y, 100, 100);
    }

    @Override
    public void applyEffect(Vehicle v) {
        v.slipOnOil(2.0);  
    }
    @Override
    public double getReach() {
        return 35;
    }
    @Override
    public String getKind() {
        return "OIL";
    }
}