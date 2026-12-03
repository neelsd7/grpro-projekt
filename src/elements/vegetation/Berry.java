package elements.vegetation;

import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider;
import itumulator.world.World;

import java.awt.Color;

import elements.animals.Bear;


public class Berry extends Plant implements DynamicDisplayInformationProvider {
    private boolean has_berries;
    private int grow_cooldown; 

    public Berry() {
        super(10); 
        has_berries = true; 
        grow_cooldown = GROW_SPEED; 
    }

    @Override
    public void act(World world) {
        super.act(world);
        BearAteThePlant(); 
        grow_cooldown--; 
    }

    @Override
    public void eatPlant() {
        has_berries = false; 
        grow_cooldown = 0; 
    }

    @Override
    protected void grow() {
        // cooldown sørger for at bær ikke nogle gange vokser tilbage med det samme
        if(grow_cooldown == 0) {
            grow_cooldown = GROW_SPEED; 
            has_berries = true; 
        }
    }

    protected void BearAteThePlant() {
        if (world.getTile(world.getLocation(this)) instanceof Bear) {
            has_berries = false;
        }
    }

    public boolean has_Berries() {
        return has_berries;
    }

    @Override
    public DisplayInformation getInformation() {
        if (has_berries) {
            return new DisplayInformation(Color.green, "bush-berries", true);
        } else {
            return new DisplayInformation(Color.green, "bush", true);
        }
    }
}