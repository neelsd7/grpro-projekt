package elements.vegetation;
import java.util.Random;

import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider;
import itumulator.simulator.Actor;
import itumulator.world.Location;
import itumulator.world.NonBlocking;
import itumulator.world.World;

public class Plant implements Actor, NonBlocking, DynamicDisplayInformationProvider {
    protected World world; 
    protected final int GROW_SPEED; 
    protected Location location; 
    protected Random r; 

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
        if(location == null) location = world.getLocation(this); 
        if(world.isDay() && world.getCurrentTime() % GROW_SPEED == 0) {
            grow(); 
        }
    }

    protected void grow() {
        for(Location neighbor : world.getSurroundingTiles(world.getLocation(this))) {
            if(!(world.containsNonBlocking(neighbor))) {
                world.setTile(neighbor, new Grass()); 
                break; 
            }
        }
    }

    @Override
    public DisplayInformation getInformation() {
        return null;
    }
}