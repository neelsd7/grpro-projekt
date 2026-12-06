package elements.vegetation;

import itumulator.world.Location;
import itumulator.world.World;

public class Bush extends Plant {
    protected Location location; 
    private int grow_cooldown; 

    protected BerryBush berry_bush; 
    protected FlowerBush flower_bush; 
    
    protected Bush bush; 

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
            world.setTile(location, bush); 
        }
    }

    // tjekker om bær er blevet spist
    private void removeBerries() {
        if(bush.equals(berry_bush) && !world.contains(berry_bush)) { 
            bush = this; 
        } 
    }

    // normal busk --> blomsterbusk --> bærbusk */
    @Override
    protected void grow() {
        if(grow_cooldown == 0) {
            grow_cooldown = GROW_SPEED; 

            // normal busk --> blomsterbusk 
            if(bush.equals(this)) {
                bush = flower_bush; 
            } else if(bush.equals(flower_bush)) { // blomsterbusk --> bærbusk
                bush = berry_bush; 
            }
        }
    }
}
