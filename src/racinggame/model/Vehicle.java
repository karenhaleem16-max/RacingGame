package racinggame.model;

public abstract class Vehicle {

    public static final double BOOST_FACTOR = 1.7;

    private static final double DT = 0.016;
    private static final double OIL_SAFE_TIME = 0.4;
    private static final double WHEEL_BASE = 60;
    private static final double BUMP_SLOW_TIME = 1.5;
    private static final double BUMP_DECEL = 0.045;
    private static final double BUMP_RECOVER = 0.006;
    private static final double SLIDE_SPIN = 0.9;

    private String name;
    private double x;
    private double y;
    private double speed;
    private double heading;
    private double maxSpeed;
    private double acceleration;
    private double handling;

    private double steerInput;
    private double steerAngle;

    private int lap;
    private int checkpointIndex;
    private double boostTime;
    private double noControlTime;
    private double slideTime;
    private int slideSide = 1;
    private double oilSafeTime;
    private double hitTime;
    private double slowTime;
    private double slowFactor = 1;

    private double colorHue;
    private double colorSaturation;
    private double colorBrightness;

    public Vehicle(String name, double maxSpeed, double acceleration, double handling) {
        this.name = name;
        this.maxSpeed = maxSpeed;
        this.acceleration = acceleration;
        this.handling = handling;
    }

    public void accelerate() {
        double top = getTopSpeed();
        double power = acceleration;
        if (boostTime > 0) {
            power = acceleration * 3;
        }
        if (speed < top) {
            speed = Math.min(speed + power, top);
        }
    }

    public void brake() {
        speed = Math.max(speed - acceleration * 2, -maxSpeed / 2);
    }

    public void coast() {
        speed = speed * 0.98;
    }

    public void slide() {
        speed = speed * 0.99;
        heading = heading + slideSide * SLIDE_SPIN;
    }

    public void steerLeft() {
        if (noControlTime <= 0) {
            steerInput = -1;
        }
    }

    public void steerRight() {
        if (noControlTime <= 0) {
            steerInput = 1;
        }
    }

    public void update() {
        double maxAngle = handling * 10 * (1 - 0.4 * Math.min(1, Math.abs(speed) / maxSpeed));
        double target = steerInput * maxAngle;
        steerAngle = steerAngle + (target - steerAngle) * 0.2;
        steerInput = 0;

        double delta = Math.toRadians(steerAngle);
        double beta = Math.atan(0.5 * Math.tan(delta));
        double direction = Math.toRadians(heading) + beta;

        x = x + Math.cos(direction) * speed;
        y = y + Math.sin(direction) * speed;
        heading = heading + Math.toDegrees(speed / WHEEL_BASE * Math.cos(beta) * Math.tan(delta));

        if (boostTime > 0) {
            boostTime = Math.max(0, boostTime - DT);
        } else if (speed > getTopSpeed()) {
            double drop = 0.2;
            if (slowFactor < 1) {
                drop = BUMP_DECEL;
            }
            speed = Math.max(getTopSpeed(), speed - drop);
        }
        if (slowTime > 0) {
            slowTime = Math.max(0, slowTime - DT);
        } else if (slowFactor < 1) {
            slowFactor = Math.min(1, slowFactor + BUMP_RECOVER);
        }
        if (noControlTime > 0) {
            noControlTime = Math.max(0, noControlTime - DT);
        }
        if (oilSafeTime > 0) {
            oilSafeTime = Math.max(0, oilSafeTime - DT);
        }
        if (hitTime > 0) {
            hitTime = Math.max(0, hitTime - DT);
        }
    }

    public void startBoost(double seconds) {
        if (boostTime <= 0 && speed > 0) {
            speed = Math.min(speed + maxSpeed * 0.4, maxSpeed * BOOST_FACTOR);
        }
        boostTime = seconds;
    }

    public void loseControl(double seconds) {
        if (seconds > noControlTime) {
            if (noControlTime <= 0) {
                if (steerAngle > 0.5) {
                    slideSide = 1;
                } else if (steerAngle < -0.5) {
                    slideSide = -1;
                } else {
                    slideSide = -slideSide;
                }
            }
            noControlTime = seconds;
            slideTime = seconds;
        }
    }

    public void slipOnOil(double seconds) {
        if (noControlTime > 0 || oilSafeTime > 0) {
            return;
        }
        loseControl(seconds);
        oilSafeTime = seconds + OIL_SAFE_TIME;
        speed = speed * 0.8;
    }

    public void registerHit() {
        hitTime = 0.8;
    }

    public void onBump() {
        registerHit();
        slowFactor = getBumpFactor();
        slowTime = BUMP_SLOW_TIME;
    }

    public void scaleSpeed(double factor) {
        speed = speed * factor;
    }

    public boolean isControlLocked() {
        return noControlTime > 0;
    }

    public boolean isBoosting() {
        return boostTime > 0;
    }

    public boolean isHit() {
        return hitTime > 0;
    }

    public boolean isSlowed() {
        return slowTime > 0;
    }

    public abstract void onCollision();

    public abstract double getBumpFactor();

    public abstract String getSpecialEffect();

    public abstract String getImageName();

    public void advanceCheckpoint() {
        checkpointIndex = checkpointIndex + 1;
    }

    public void completeLap() {
        lap = lap + 1;
        checkpointIndex = 0;
    }

    public void resetForRace(double startX, double startY, double startHeading) {
        x = startX;
        y = startY;
        heading = startHeading;
        speed = 0;
        steerInput = 0;
        steerAngle = 0;
        lap = 0;
        checkpointIndex = 0;
        boostTime = 0;
        noControlTime = 0;
        slideTime = 0;
        oilSafeTime = 0;
        hitTime = 0;
        slowTime = 0;
        slowFactor = 1;
    }

    public void setColor(double hue, double saturation, double brightness) {
        this.colorHue = hue;
        this.colorSaturation = saturation;
        this.colorBrightness = brightness;
    }

    public double getColorHue() { return colorHue; }
    public double getColorSaturation() { return colorSaturation; }
    public double getColorBrightness() { return colorBrightness; }

    public String getName() { return name; }
    public double getX() { return x; }
    public double getY() { return y; }
    public double getSpeed() { return speed; }
    public double getHeading() { return heading; }
    public double getMaxSpeed() { return maxSpeed; }
    public double getAcceleration() { return acceleration; }
    public double getHandling() { return handling; }
    public int getLap() { return lap; }
    public int getCheckpointIndex() { return checkpointIndex; }

    public double getVisualAngle() {
        if (noControlTime > 0 && slideTime > 0) {
            double progress = 1 - noControlTime / slideTime;
            return heading + slideSide * 22 * Math.sin(progress * Math.PI);
        }
        return heading;
    }

    public double getTopSpeed() {
        if (boostTime > 0) {
            return maxSpeed * BOOST_FACTOR;
        }
        if (slowFactor < 1) {
            return maxSpeed * slowFactor;
        }
        return maxSpeed;
    }

    public void setPosition(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public void setHeading(double heading) {
        this.heading = heading;
    }

    public void setSpeed(double speed) {
        this.speed = speed;
    }
}