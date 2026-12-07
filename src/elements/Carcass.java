package elements;
import java.awt.Color;

import elements.vegetation.Fungi;
import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider;
import itumulator.simulator.Actor;
import itumulator.world.World;
import itumulator.world.Location;

public class Carcass implements Actor, DynamicDisplayInformationProvider {
    private World world; 
    private boolean hasFungi; 
    private int mass; 

    public Carcass (boolean hasFungi, int mass) {
        this.hasFungi = hasFungi; 

        if(mass == 0) {
            this.mass = 40; // default (til ådsler fra inputfiler)
        } else {
            this.mass = mass; 
        }
    }

    public Carcass(int mass) {
        this.mass = mass; 
    }

    public Carcass() {
        
    }

    @Override
    public void act(World world) {
        if(this.world == null) this.world = world; 
        if(!world.isOnTile(this)) return; 
        
        // tjek om der er en svamp i nærheden her
        decompose(); 

        if(mass <= 0) {
            die(); 
        }
    }

    private void decompose() {
        if(hasFungi) {
            mass -= 3; // <--- K3-2a
        } else {
            mass--; 
        }
    }

    private void die() {
        Location l = world.getLocation(this); 
        if(hasFungi) {
<<<<<<< Updated upstream
            if(world.containsNonBlocking(l)) world.delete(world.getNonBlocking(l)); 
=======
            world.delete(this);
>>>>>>> Stashed changes
            world.setTile(l, new Fungi()); 
        } else {
            world.delete(this); 
        }
    }

    public DisplayInformation getInformation() {
        if (mass < 30) {
            return new DisplayInformation(Color.red, "carcass-small", false);
        } else {
            return new DisplayInformation(Color.red, "carcass", false);
        }
    }
}
