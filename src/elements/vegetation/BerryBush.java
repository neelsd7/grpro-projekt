package elements.vegetation;

import itumulator.world.World;


public class BerryBush extends Bush  {
    public void act(World world) {
        if(super.location == null && world.contains(this)) {
            super.location = world.getLocation(this); 
            super.berry_bush = this; 
            super.bush = this; 
        }

        super.act(world); 
    }
}