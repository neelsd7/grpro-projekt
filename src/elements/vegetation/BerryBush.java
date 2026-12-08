package elements.vegetation;

import itumulator.world.World;


public class BerryBush extends Bush  {
    public void act(World world) {
        if(super.location == null && world.isOnTile(this)) {
            super.location = world.getLocation(this); 
            super.berry_bush = this; 
            super.flower_bush = new FlowerBush(); 
            super.empty_bush = new Bush(); 
            super.current_bush = this; 
        }

        super.act(world); 
    }
}