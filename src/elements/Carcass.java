package elements;
import java.awt.Color;
import java.util.Random;
import java.util.Set;

import elements.vegetation.Fungi;
import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider;
import itumulator.simulator.Actor;
import itumulator.world.World;
import itumulator.world.Location;

public class Carcass implements Actor, DynamicDisplayInformationProvider {
    private World world; 
    private Fungi fungi; 
    private int mass; 
    private boolean fungi_setup; 

    public Carcass (boolean hasFungi, int mass) {
        Random r = new Random(); 
        if(mass == 0) {
            this.mass = r.nextInt(60); // (til ådsler fra inputfiler)
        } else {
            this.mass = mass; 
        }
        fungi = new Fungi(mass); 
        fungi_setup = false; 
    }

    public Carcass(int mass) {
        this.mass = mass; 
    }

    public Carcass() {
        
    }

    @Override
    public void act(World world) {
        if(this.world == null) this.world = world; 
        if(!world.isOnTile(this)) {
            System.out.println("carcass findes ikke i world??"); 
            return; 
        }

        // fungi setup (kun til input-filer)
        if(fungi != null && !fungi_setup) {
            placeFungi(); 
            fungi_setup = true; 
        }

        if(fungi == null && hasFungiSpore()) {
            fungi = new Fungi(mass); 
            placeFungi(); 
        }
        
        decompose(); 
        if(mass <= 0) {
            die(); 
        }
    }

    private void placeFungi() {
        Location l = world.getLocation(this); 
        if(world.containsNonBlocking(l)) {
            world.delete(world.getNonBlocking(l));
        } 
        world.setTile(l, fungi); 
    }

    // Lokaliserer en nærliggende fungi
    private boolean hasFungiSpore() {
        Set<Location> locations = world.getSurroundingTiles(world.getLocation(this), Fungi.radius());
        for (Location location : locations) {
            if (world.getTile(location) instanceof Fungi) {
                return true;
            }
        }
        return false;
    }

    private void decompose() {
        if(fungi != null) {
            mass -= 3; // <--- K3-2a
        } else {
            mass--; 
        }
    }

    private void die() {
        if(fungi != null) fungi.activate(); 
        world.delete(this); 
    }

    public DisplayInformation getInformation() {
        if (mass < 30) {
            return new DisplayInformation(Color.red, "carcass-small", false);
        } else {
            return new DisplayInformation(Color.red, "carcass", false);
        }
    }
}
