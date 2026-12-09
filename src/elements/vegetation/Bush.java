package elements.vegetation;

import itumulator.executable.DisplayInformation;
import itumulator.world.Location;
import itumulator.world.World;
import java.awt.Color;


public class Bush extends Plant {
    protected Location location; 
    private int grow_cooldown; 
    private boolean has_berries; 

    protected Bush empty_bush; 
    
    protected Bush current_bush; 

    public Bush() {
        super(10); 
        grow_cooldown = GROW_SPEED; 
        has_berries = true; 
    }

    @Override
    public void act(World world) {
        super.act(world);
        if(location == null) location = world.getLocation(this); 
        grow_cooldown--; 

        if(world.getNonBlocking(location) == null) {
            world.setTile(location, current_bush); 
        }
    }

    // normal busk --> blomsterbusk --> bærbusk */
    @Override
    protected void grow() {
        if(!world.isOnTile(this) && grow_cooldown == 0) {
            world.setTile(location, this); 
            grow_cooldown = GROW_SPEED; 
        }
    }

    @Override
    public DisplayInformation getInformation() {
        if (has_berries)
            return new DisplayInformation(Color.red, "bush-berries", false);
        else
            return new DisplayInformation(Color.red, "bush", false);
    }
}
