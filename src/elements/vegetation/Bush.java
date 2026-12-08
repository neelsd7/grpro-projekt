package elements.vegetation;

import itumulator.world.Location;
import itumulator.world.World;

public class Bush extends Plant {
    protected Location location; 
    private int grow_cooldown; 

    protected BerryBush berry_bush; 
    protected FlowerBush flower_bush; 
    protected Bush empty_bush; 
    
    protected Bush current_bush; 

    public Bush() {
        super(10); 
        grow_cooldown = GROW_SPEED; 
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
        if(current_bush.equals(berry_bush) && !world.isOnTile(berry_bush)) { 
            current_bush = empty_bush; 
        } 
    }

    // normal busk --> blomsterbusk --> bærbusk */
    @Override
    protected void grow() {
        if(grow_cooldown == 0) {
            grow_cooldown = GROW_SPEED; 

            // normal busk --> blomsterbusk 
            if(current_bush.equals(this)) {
                current_bush = flower_bush; 
            } else if(current_bush.equals(flower_bush)) { // blomsterbusk --> bærbusk
                current_bush = berry_bush; 
            }
        }
    }
}
