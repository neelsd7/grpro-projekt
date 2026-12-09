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
        removeBerries(); 
        grow_cooldown--; 

        if(world.getNonBlocking(location) == null) {
            world.setTile(location, current_bush); 
        }
    }

    // tjekker om bær er blevet spist
    private void removeBerries() {
            current_bush = empty_bush; 
    }

    // normal busk --> blomsterbusk --> bærbusk */
    @Override
    protected void grow() {
        if(grow_cooldown == 0) {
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
