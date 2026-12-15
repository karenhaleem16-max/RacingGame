/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package racinggame.model;

/**
 *
 * @author Karen Haleem
 */
public class SportsCar extends Vehicle {

    public SportsCar() {
        super("Sports Car", 7.0, 0.15, 3.2);
    }

    @Override
    public void onCollision() {
        scaleSpeed(0.7);
        loseControl(0.6);
    }

    @Override
    public double getBumpFactor() {
        return 0.7;
    }

    @Override
    public String getSpecialEffect() {
        return "Loses more control after hitting an obstacle";
    }

    @Override
    public String getImageName() {
        return "sportscar.png";
    }
}