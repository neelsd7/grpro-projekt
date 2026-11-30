package elements.animals;

import java.awt.Color;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import elements.habitats.Burrow;
import elements.vegetation.Grass;

import java.util.Random;

import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider;
import itumulator.simulator.Actor;
import itumulator.world.World; 
import itumulator.world.Location;
import itumulator.world.NonBlocking;

/*
    - k1-2b. Kaniner kan dø, hvilket resulterer I at de fjernes fra verdenen.
    - K1-2c. Kaniner lever af græs som de spiser i løbet af dagen, uden mad dør en kanin.
    - k1-2d. Kaniners alder bestemmer hvor meget energi de har.
    - K1-2e. Kaniner kan reproducere.
    - k1-2f. Kaniner kan grave huller, eller dele eksisterende huller med andre kaniner.
    Kaniner kan kun være knyttet til et hul.
    - K1-2g. Kaniner søger mod deres huller2 når det bliver aften, hvor de sover. Det er ikke
    et krav at kaniner når hen til deres huller.
*/

public class Rabbit extends Animal {
    private Burrow burrow;

    public Rabbit() {
        Set<String> food = new HashSet<>(); food.add("grass"); 
        super(100, 0, food, 20);
    }

    @Override
    public void act(World world) {
        super.act(world); 
        if (burrow != null && burrow.isInside(this)) {
            wakeUp(world);
            return;
        }
        // søger mod sit hul eller graver et hul når det bliver nat
        if(world.isNight()) {
            if(burrow != null) {
                sleep(world); 
            } else { 
                dig(world); 
                sleep(world); 
            }
        }

    }

    @Override
    public void die() {
        super.die(); 
        world.setTile(world.getLocation(this), new Carcass(true)); 
    }
    

    protected Object createBaby() {
        return new Rabbit(); 
    }

    //Kaninernes grave-funktion
    private void dig(World world) {
        Location rabbitLocation = world.getLocation(this);
        Burrow newBurrow = new Burrow(world);
        if (!world.containsNonBlocking(rabbitLocation)) {
            burrow = newBurrow;
            world.setTile(rabbitLocation, burrow);
            return;
        }
 
       /* for (Location neighbor : world.getSurroundingTiles(rabbitLocation)) {
            if (!world.containsNonBlocking(neighbor)) {
                burrow = newBurrow;
                world.setTile(neighbor, burrow);
                return;
            }
        }*/
        burrow = null;
    }

    //Tjekker om en tile er græs - bruges til eat()-funktion
    private boolean isTileGrass(World world) {
        Location currenLocation = world.getLocation(this);
        Set<Location> surroundingTiles = world.getSurroundingTiles(currenLocation);
            if(world.getNonBlocking(currenLocation) instanceof Grass && !(world.getNonBlocking(currenLocation) instanceof Burrow)){ 
                return true;
            } else return false;
    }

    //Kaninen lægger sig til at sove vha. Burrow-klassens enter()-funktion
    private void sleep(World world) {
        if (world.isNight() && burrow != null) {
            // try catch - hvis hullets kapacitet er fuld
            burrow.enter(this);
            is_sleeping = true; 
        }
    }
    
    //Kaninen våger vha. Burrow-klassens exit()-funktion
    private void wakeUp(World world) {
        if (burrow != null && burrow.isInside(this)) {
            if (world.isDay()) {
                burrow.exit(this);
                is_sleeping = false; 
            }
        }
    }

    //Information til DynamicDisplayInformationProvider
    public DisplayInformation getInformation() {
        DisplayInformation DI;
        if (age < 73) {
            return DI = new DisplayInformation(Color.white, "rabbit-small", false);
        } else {
            return DI = new DisplayInformation(Color.white, "rabbit-large", false);
        }
    }
}

