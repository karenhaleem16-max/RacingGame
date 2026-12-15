/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package racinggame.model;

/**
 *
 * @author Karen Haleem
 */

public class Bike extends Vehicle {

    public Bike() {
        super("Bike", 6.5, 0.20, 4.0);
    }

    @Override
    public void onCollision() {
        scaleSpeed(0.45);
    }

    @Override
    public double getBumpFactor() {
        return 0.5;
    }

    @Override
    public String getSpecialEffect() {
        return "Hitting an obstacle costs more speed";
    }

    @Override
    public String getImageName() {
        return "bike.png";
    }
}