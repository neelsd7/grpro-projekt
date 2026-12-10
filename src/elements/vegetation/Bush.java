package elements.vegetation;

import itumulator.executable.DisplayInformation;
import itumulator.world.World;

import java.awt.Color;


public class Bush extends Plant {
    private boolean has_berries; 

    public Bush() {
        super(1); 
        has_berries = true; 
    }

    @Override
    public void act(World world) {
        super.act(world); 
        if(!world.isOnTile(this)) world.setTile(location, this); 
    }

    @Override
    protected void grow() {
        if(!world.isOnTile(this)){
            world.setTile(location, this); 
            has_berries = has_berries ? false : true; 
        }
    }

    public boolean hasBerries() {
        return has_berries; 
    }

    @Override
    public DisplayInformation getInformation() {
        if (has_berries)
            return new DisplayInformation(Color.red, "bush-berries", false);
        else
            return new DisplayInformation(Color.red, "bush", false);
    }
}
