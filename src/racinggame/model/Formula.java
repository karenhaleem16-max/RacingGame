/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package racinggame.model;

/**
 *
 * @author Karen Haleem
 */
public class Formula extends Vehicle {

    public Formula() {
        super("Formula", 8.0, 0.13, 2.8);
    }

    @Override
    public void onCollision() {
        scaleSpeed(0.65);
        loseControl(0.3);
    }

    @Override
    public double getBumpFactor() {
        return 0.65;
    }

    @Override
    public String getSpecialEffect() {
        return "Very fast, but a hit costs speed and a little control";
    }

    @Override
    public String getImageName() {
        return "formula.png";
    }
}