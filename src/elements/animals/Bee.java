package elements.animals;

import java.util.List;

import elements.habitats.Beehive;
import elements.habitats.WolfDen;
import elements.vegetation.FlowerBush;

import java.awt.Color;
import java.util.ArrayList;

import itumulator.executable.DisplayInformation;
import itumulator.world.World;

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
    private Beehive beehive;

    public Bee() {
<<<<<<< Updated upstream
        List<Class<?>> food = new ArrayList<>();
=======
        List<Class<?>> food = new ArrayList<>(); food.add(FlowerBush.class);
>>>>>>> Stashed changes
        super(false, 40, new int[] {10, 15}, food, 10, 20);
    }

    public void setHabitat(Beehive b) {
        beehive = b; 
    }

    public boolean HasBeenOnFlowerBush(World world) {
        if (world.getNonBlocking(world.getLocation(this)) instanceof FlowerBush) {
            return true;
        } else {
            return false;
        }
    }

    @Override 
    public DisplayInformation getInformation() {
        if (age > 10) {
            return new DisplayInformation(Color.yellow, "bee-small", false);
        } else {
            return new DisplayInformation(Color.yellow, "bee", false);
        }
    }

    
}
