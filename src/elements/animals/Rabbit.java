package elements.animals;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import elements.habitats.Burrow;
import elements.vegetation.Grass;

import itumulator.executable.DisplayInformation;
import itumulator.world.World; 
import itumulator.world.Location;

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
        List<Object> food = new ArrayList<>(); food.add(new Grass());         
        super(false, 100, new int[] {30, 50}, food, 3, 15);
    }

    public Rabbit(boolean input) {
        List<Object> food = new ArrayList<>(); food.add(new Grass());         
        super(true, 100, new int[] {30, 50}, food, 3, 15);
    }

    @Override
    public void act(World world) {
        super.act(world); 

        if(!world.contains(this)) return; // hvis den døde til sidst i super.act() 
        if(world.isNight()) sleep(); 
        if (world.isDay() && burrow != null && burrow.isInside(this)) wakeUp();

    }

    protected String findObjective() { 
        if(world.isNight()) return "sleep"; 
        if(is_sleeping && world.isDay()) return "wake_up"; 
        return super.findObjective(); 
    }

    // Kaninen lægger sig til at sove vha. Burrow-klassens enter()-funktion
    @Override
    protected void sleep() {
        if (burrow != null && moveToX(burrow)) {
            burrow.enter(this);
            is_in_habitat = true; 
        } else {
            dig(); 
            sleep(); 
        }
    }

    // graver et kaninhul --- eller find en med kapacitet? 
    private void dig() {
        Location l = world.getLocation(this);
        burrow = new Burrow(world);

        if (!world.containsNonBlocking(l)) {
            world.setTile(l, burrow);
        } else {
            for(Location l0 : world.getEmptySurroundingTiles(l)) {
                if(world.containsNonBlocking(l0)) {
                    world.setTile(l0, burrow);
                    return; 
                }
            }
            burrow = null; 
        }
    }
    
    //Kaninen våger vha. Burrow-klassens exit()-funktion
    protected void wakeUp() {
        burrow.exit(this);
        is_sleeping = false; 
    }

    protected Object createBaby() {
        return new Rabbit(); 
    }

    // Information til DynamicDisplayInformationProvider
    public DisplayInformation getInformation() {
        if (age < super.MAX_AGE/5) {
            return new DisplayInformation(Color.white, "rabbit-small", false);
        } else {
            return new DisplayInformation(Color.white, "rabbit-large", false);
        }
    }
}

