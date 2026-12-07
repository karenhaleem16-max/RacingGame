package racinggame.track;

import racinggame.model.Vehicle;

public class Boost extends TrackObject {

   
    public static final double DURATION = 2.0;

    public Boost(double x, double y) {
        super(x, y, 110, 60);
    }

    @Override
    public void applyEffect(Vehicle v) {
        v.startBoost(DURATION);
    }

    @Override
    public String getKind() {
        return "BOOST";
    }
}