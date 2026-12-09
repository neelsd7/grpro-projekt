package elements.vegetation;

import java.awt.Color;
import itumulator.executable.DisplayInformation;

public class Grass extends Plant {    
    public Grass() {
        super(0); // plant laver en random growspeed når man skriver 0
    }

    @Override
    public DisplayInformation getInformation() {
        return new DisplayInformation(Color.green, "grass", true);
    }
}
