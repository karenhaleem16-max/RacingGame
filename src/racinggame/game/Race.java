package racinggame.game;

import java.util.List;
import racinggame.model.Vehicle;
import racinggame.track.Checkpoint;
import racinggame.track.Track;
import racinggame.track.TrackObject;

public class Race {

    public static final double DT = 0.016;            
    // Wall hitbox: a box the size of the visible car, turned with the car.
    private static final double HALF_LENGTH = 38;
    private static final double HALF_WIDTH = 16;
    private static final double WALL_MARGIN = 8;      // the painted kerb reaches this far onto the road
    private static final double WALL_SCRAPE = 0.985;  // speed kept per frame while sliding along a wall
    private static final double CAR_CONTACT = 60;     

    private Track track;
    private Vehicle[] cars = new Vehicle[2];
    private double[] safeX = new double[2];
    private double[] safeY = new double[2];
    private double[] prevX = new double[2];
    private double[] prevY = new double[2];
    private double[] safeHeading = new double[2];
    private double[] prevHeading = new double[2];

    private int totalLaps;
    private double countdown = 3.0;
    private double raceTime;
    private boolean finished;
    private int winnerIndex = -1;

    public Race(Vehicle car1, Vehicle car2, int totalLaps) {
        this.track = new Track();
        this.cars[0] = car1;
        this.cars[1] = car2;
        this.totalLaps = totalLaps;
        for (int i = 0; i < 2; i++) {
            cars[i].resetForRace(track.getStartX(i), track.getStartY(i), track.getStartHeading());
            safeX[i] = track.getStartX(i);
            safeY[i] = track.getStartY(i);
            prevX[i] = track.getStartX(i);
            prevY[i] = track.getStartY(i);
            safeHeading[i] = track.getStartHeading();
            prevHeading[i] = track.getStartHeading();
        }
    }
      public void update(boolean[] keys1, boolean[] keys2) {
        if (finished) {
            return;
        }
        if (countdown > 0) {
            countdown = countdown - DT;
            if (countdown < 0) {
                countdown = 0;
            }
            return;
        }
        raceTime = raceTime + DT;

        for (int i = 0; i < 2; i++) {
            prevX[i] = cars[i].getX();
            prevY[i] = cars[i].getY();
            prevHeading[i] = cars[i].getHeading();
        }
        drive(cars[0], keys1);
        drive(cars[1], keys2);
        handleCarCollision();
        for (int i = 0; i < 2; i++) {
            handleWalls(i);
            handleObjects(i);
            handleProgress(cars[i]);
            if (cars[i].getLap() >= totalLaps && winnerIndex < 0) {
                winnerIndex = i;
                finished = true;
            }
        }
    }
    private void drive(Vehicle car, boolean[] k) {
        if (car.isControlLocked()) {
            car.slide();
        } else {
            if (k[0]) {
                car.accelerate();
            } else if (k[1]) {
                car.brake();
            } else {
                car.coast();
            }
            if (k[2]) {
                car.steerLeft();
            }
            if (k[3]) {
                car.steerRight();
            }
        }
        car.update();
    }
    private void handleCarCollision() {
        Vehicle a = cars[0];
        Vehicle b = cars[1];
        double dx = b.getX() - a.getX();
        double dy = b.getY() - a.getY();
        double distance = Math.sqrt(dx * dx + dy * dy);

        if (distance < CAR_CONTACT) {
            if (distance < 0.001) {
                dx = 1;
                dy = 0;
                distance = 1;
            }
            double nx = dx / distance;
            double ny = dy / distance;
            double push = (CAR_CONTACT - distance) / 2;
            a.setPosition(a.getX() - nx * push, a.getY() - ny * push);
            b.setPosition(b.getX() + nx * push, b.getY() + ny * push);
            a.scaleSpeed(0.85);
            b.scaleSpeed(0.85);
        }
    }
    private void handleWalls(int i) {
        Vehicle car = cars[i];
        double x = car.getX();
        double y = car.getY();
        double heading = car.getHeading();

        if (!fitsOnRoad(x, y, heading)) {
            // Glancing hit: keep the part of the move that runs along the wall and scrape off a little speed.
            boolean keepX = fitsOnRoad(x, prevY[i], heading);
            boolean keepY = fitsOnRoad(prevX[i], y, heading);
            if (keepX && (!keepY || Math.abs(x - prevX[i]) >= Math.abs(y - prevY[i]))) {
                car.setPosition(x, prevY[i]);
                car.scaleSpeed(WALL_SCRAPE);
            } else if (keepY) {
                car.setPosition(prevX[i], y);
                car.scaleSpeed(WALL_SCRAPE);
            } else if (fitsOnRoad(prevX[i], prevY[i], prevHeading[i])) {
                // Head-on hit: back to where it was, bouncing off the wall.
                car.setPosition(prevX[i], prevY[i]);
                car.setHeading(prevHeading[i]);
                car.setSpeed(-car.getSpeed() * 0.3);
            } else {
                car.setPosition(safeX[i], safeY[i]);
                car.setHeading(safeHeading[i]);
                car.setSpeed(-car.getSpeed() * 0.3);
            }
        }
        safeX[i] = car.getX();
        safeY[i] = car.getY();
        safeHeading[i] = car.getHeading();
    }

    // True when the car's corners and the middle of its sides all stay clear of the walls.
    private boolean fitsOnRoad(double x, double y, double heading) {
        double angle = Math.toRadians(heading);
        double fx = Math.cos(angle);
        double fy = Math.sin(angle);
        double sx = -fy;
        double sy = fx;
        double[][] points = {
            {HALF_LENGTH, HALF_WIDTH}, {HALF_LENGTH, -HALF_WIDTH},
            {-HALF_LENGTH, HALF_WIDTH}, {-HALF_LENGTH, -HALF_WIDTH},
            {0, HALF_WIDTH}, {0, -HALF_WIDTH}
        };
        for (double[] p : points) {
            double px = x + fx * p[0] + sx * p[1];
            double py = y + fy * p[0] + sy * p[1];
            if (!track.isOnRoad(px, py, WALL_MARGIN)) {
                return false;
            }
        }
        return true;
    }

    private void handleObjects(int i) {
        Vehicle car = cars[i];
        for (TrackObject object : track.getObjects()) {
            if (object.touches(car)) {
                object.applyEffect(car);
                if (object.isSolid()) {
                    car.setPosition(prevX[i], prevY[i]);
                    car.scaleSpeed(0.5);
                }
            }
        }
    }
    private void handleProgress(Vehicle car) {
        List<Checkpoint> list = track.getCheckpoints();
        int index = car.getCheckpointIndex();
        if (index < list.size()) {
            if (list.get(index).contains(car.getX(), car.getY())) {
                car.advanceCheckpoint();
            }
        } else if (track.getFinishLine().contains(car.getX(), car.getY())) {
            car.completeLap();
        }
    }
    // How far a car has got: laps, then checkpoints, then closeness to its next checkpoint.
    private double getProgress(int index) {
        Vehicle car = cars[index];
        List<Checkpoint> list = track.getCheckpoints();
        int next = car.getCheckpointIndex();
        Checkpoint target = next < list.size() ? list.get(next) : track.getFinishLine();
        double dx = target.getX() + target.getWidth() / 2 - car.getX();
        double dy = target.getY() + target.getHeight() / 2 - car.getY();
        double distance = Math.sqrt(dx * dx + dy * dy);
        return car.getLap() * (list.size() + 1) + next - distance / 10000.0;
    }

    // 1 if this player is currently leading, 2 otherwise.
    public int getPosition(int index) {
        if (finished) {
            return index == winnerIndex ? 1 : 2;
        }
        double mine = getProgress(index);
        double other = getProgress(1 - index);
        boolean leading = index == 0 ? mine >= other : mine > other;
        return leading ? 1 : 2;
    }

    public Track getTrack() {
        return track;
    }
    public Vehicle getCar(int index) {
        return cars[index]; 
    }
    public int getTotalLaps() { 
        return totalLaps;
    }
    public double getCountdown() { 
        return countdown; }
    public double getRaceTime() { 
        return raceTime; 
    }
    public boolean isFinished() { 
        return finished; 
    }
    public int getWinnerIndex() { 
        return winnerIndex; 
    }
}