package elements.animals;
import java.awt.Color;

import itumulator.executable.DisplayInformation;
import itumulator.simulator.Actor;
import itumulator.world.World;

public class Carcass implements Actor {
    private boolean isSmall; 
    private boolean hasFungus; 
    private int age; 
    private int mass; 
    private final int MAX_AGE; 

    public Carcass (boolean isSmall) {
        this.isSmall = isSmall; 
        hasFungus = false; 
        age = 0; 

        if(isSmall) {
            MAX_AGE = 30; 
            mass = 30; 
        } else {
            MAX_AGE = 50; 
            mass = 50; 
        }
    }

    @Override
    public void act(World world) {
        age++; 
        decompose(); 
    }

    // andre dyr kan kalde denne metode når de spiser ådslet
    public void eatCarcass() {
        mass -= 5; 
    }

    private void decompose() {
        if(hasFungus) {
            mass -= 3; 
        } else {
            mass--; 
        }
    }

    public DisplayInformation getInformation() {
        if (isSmall) {
            return new DisplayInformation(Color.red, "carcass-small", false);
        } else {
            return new DisplayInformation(Color.red, "carcass", false);
        }
    }
}
