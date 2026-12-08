package elements.animals;

import java.util.List;

import elements.Carcass;
import elements.habitats.Beehive;
import elements.vegetation.FlowerBush;

import java.awt.Color;
import java.util.ArrayList;

import itumulator.executable.DisplayInformation;
import itumulator.world.Location;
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
    private boolean made_baby; 
    private int sleep_timer; 

    public Bee() {
        List<Class<?>> food = new ArrayList<>(); food.add(FlowerBush.class);
        super(false, 40, new int[] {10, 15}, food, 10, 20);
        made_baby = false; 
        sleep_timer = 0; 
    }

    @Override 
    protected void die() { // bier bør ikke efterlade et carcass
        world.delete(this); 
        if(habitat != null) habitat.animalDeath(this);
    }


    @Override
    protected void live() { 
        if(objective.equals("deposit")) {
            if(moveToX(beehive)) {
                beehive.enter(this); 
                beehive.addHoney(); 
                objective = "sleep"; // tag pause
            }
        }
        if(objective.equals("sleep")) {
            sleep_timer++; 
            if(sleep_timer < 5) {
                super.sleep(); 
            } else {
                sleep_timer = 0; 
                objective = "wake_up"; 
                return; 
            }
            if(!made_baby) {
                // reproduce i bikuben 
                if(beehive.getBees().size() > 1) {
                    Bee baby = new Bee(); 
                    beehive.addBee(baby); 
                    beehive.setTile(baby); 
                    made_baby = true; 
                }
            }
        }
        super.live(); 
    }

    @Override 
    protected void eatPlant() {
        world.delete(target);         
        target = null; 
        objective = "deposit"; 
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
        return new DisplayInformation(Color.yellow, "bee-small", false);
    }
}
