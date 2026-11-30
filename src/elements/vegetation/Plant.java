package elements.vegetation;

import elements.Eatable; 

import java.util.Random;

import itumulator.simulator.Actor;
import itumulator.world.Location;
import itumulator.world.NonBlocking;
import itumulator.world.World;

public class Plant implements Actor, Eatable, NonBlocking {
    protected World world; 
    protected final int GROW_SPEED; 
    protected Random r; 

    int nutrition; 

    public Plant(int grow_speed) {
        if(grow_speed == 0) {
            r = new Random(); 
            GROW_SPEED = r.nextInt(10)+5; 
        } else {
            GROW_SPEED = grow_speed; 
        }
    }

    @Override
    public void act(World world) {
        this.world = world; 

        if(world.isDay() && world.getCurrentTime() % GROW_SPEED == 0) {
            grow(); 
        }
    }

    protected void grow() {
        for(Location neighbor : world.getSurroundingTiles(world.getLocation(this))) {
            if(!(world.containsNonBlocking(neighbor))) {
                world.setTile(neighbor, new Grass()); 
            }
        }
    }

    public void eatPlant() {
    }

    @Override
    public int getNutrition() {
        return nutrition; 
    }
}