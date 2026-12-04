package elements.animals;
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
            mass = 40; // default (til ådsler fra inputfiler)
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
        this.world = world; 
        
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
        world.delete(this); 
        if(hasFungi) {
            world.delete(world.getNonBlocking(l));
            world.setTile(l, new Fungi()); 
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
