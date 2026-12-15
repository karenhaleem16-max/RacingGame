/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package racinggame.model;

/**
 *
 * @author Karen Haleem
 */
public class Truck extends Vehicle {

    public Truck() {
        super("Truck", 5.5, 0.10, 2.4);
    }

    @Override
    public void onCollision() {
        scaleSpeed(0.92);
    }

    @Override
    public double getBumpFactor() {
        return 0.85;
    }

    @Override
    public String getSpecialEffect() {
        return "Obstacles slow it down much less";
    }

    @Override
    public String getImageName() {
        return "truck.png";
    }
}
