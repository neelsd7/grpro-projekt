package elements.animals;

import elements.habitats.Beehive;

import java.awt.Color;
import java.util.ArrayList;

import itumulator.executable.DisplayInformation;

    /*
    Biers generelle funktionaliteter
    1. Bier har en beehive, som er et hul i jorden.
    2. Der kan komme honning i beehiven (efter 40 ticks?)
    3. Bærbuske skal have haft en bi på sig, før den kan få nye bær
    4. Bjørne kan spise honningen og muligvis få et sugar-rush? (måske noget med at den tager et 
    step hvert act-cyklus) eller blot få en større mængde energi
    5. Andre dyr som træder på biernes beehive bliver stukket og mister health
    6. 
     */

public class Bee extends Animal{
    public Bee() {
        super(false, 40, new ArrayList<>(), 10, 20);
    }

    @Override 
    protected void die() { // bier bør ikke efterlade et carcass
        world.delete(this); 
        if(habitat != null) habitat.animalDeath(this);
    }

    public void setHabitat(Beehive b) {
        super.habitat = b; 
    }

    @Override 
    public DisplayInformation getInformation() {
        return new DisplayInformation(Color.yellow, "bee-small", false);
    }
}
