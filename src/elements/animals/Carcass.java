package elements.animals;
import java.awt.Color;

import elements.Eatable;
import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider;
import itumulator.simulator.Actor;
import itumulator.world.World;

public class Carcass implements Actor, Eatable, DynamicDisplayInformationProvider {
    private boolean isSmall; 
    private boolean hasFungi; 
    private int mass; 
    private final int START_MASS; 

    protected int nutrition; 

    public Carcass (boolean hasFungi, int nutrition) {
        this.hasFungi = hasFungi; 

        if(nutrition == 0) {
            nutrition = 40; // default (til ådsler fra inputfiler)
        } else {
            this.nutrition = nutrition; 
        }

        START_MASS = nutrition; 
        mass = START_MASS; 
        isSmall(); 
    }

    public Carcass() {
        START_MASS = 0; 
    }

    // denne konstruktør udgår
    public Carcass (boolean isSmall) {
        this.isSmall = isSmall; 
        hasFungi = false; 

        if(isSmall) {
            START_MASS = 30; 
        } else {
            START_MASS = 50; 
        }

        mass = START_MASS; 
    }

    @Override
    public void act(World world) {
        decompose(); 
        if(START_MASS - mass <= 0) {
            world.delete(this); 
        }
    }

    // andre dyr kan kalde denne metode når de spiser ådslet <--- virker nok ikke alligevel
    public void eatCarcass() {
        mass -= 5; 
    }

    private void decompose() {
        if(hasFungi) {
            mass -= 3; 
        } else {
            mass--; 
        }
    }

    private void isSmall() {
        if(nutrition > 30) {
            isSmall = true; 
        } else {
            isSmall = false; 
        }
    }

    public int getNutrition() {
        return nutrition; 
    }

    public DisplayInformation getInformation() {
        if (isSmall) {
            return new DisplayInformation(Color.red, "carcass-small", false);
        } else {
            return new DisplayInformation(Color.red, "carcass", false);
        }
    }
}
