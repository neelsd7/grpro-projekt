package elements.animals; 

import itumulator.world.World;

import java.util.Set;

import itumulator.world.Location;

public class Hunter extends Animal {
    protected int energy;

    public Hunter (int max_age, int start_energy, Set<String> food, int nutrition) {
        super(150, 0, food, 15, 15);
    }

    public void hunt(World world) {
        Location here = world.getLocation(this);
        if(world.getTile(here) instanceof Wolf) {
        for (Location l : world.getSurroundingTiles(here, 3)) {
            if (world.getTile(l) instanceof Rabbit) {
                // et skridt mod kaninen: -1, 0 eller 1 i både x og y
                int x = Integer.compare(l.getX(), here.getX());
                int y = Integer.compare(l.getY(), here.getY());
                Location next = new Location(here.getX() + x, here.getY() + y);
                if (world.isTileEmpty(next)) {
                    world.move(this, next);
                    
                    return;
                }
            }
        }
    }
        if (world.getTile(here) instanceof Bear) {
        for (Location l : world.getSurroundingTiles(here, 3)) {
            if (world.getTile(l) instanceof Rabbit || world.getTile(l) instanceof Wolf) {
                // et skridt mod kaninen eller ulven: -1, 0 eller 1 i både x og y
                int x = Integer.compare(l.getX(), here.getX());
                int y = Integer.compare(l.getY(), here.getY());
                Location next = new Location(here.getX() + x, here.getY() + y);
 
                if (world.isTileEmpty(next)) {
                    world.move(this, next);
                    return;
                }
            }
        }
        }  
    }

    // brug kill metode for at få en carcass af korrekt størrelse på byttedyrets plads 
    // smallCarcass skal kun være true for kaniner
    protected void kill(Location prey_location, boolean smallCarcass, int nutrition) {
        world.delete(world.getTile(prey_location)); 
        world.setTile(prey_location, new Carcass(smallCarcass)); 
    }

    public boolean eatAnimals(World world) {
        Location here = world.getLocation(this);
        if (world.getTile(here) instanceof Bear || world.getTile(here) instanceof Wolf) {
        for (Location l : world.getSurroundingTiles(here)) {
            if (world.getTile(l) instanceof Rabbit) {
                world.delete(world.getTile(l));
                energy = energy + 15;
                return true;
                }
            }
        } 
        
        if (world.getTile(here) instanceof Bear) {
            for (Location l : world.getSurroundingTiles(here)) {
            if (world.getTile(l) instanceof Wolf) {
                world.delete(world.getTile(l));
                energy = energy + 30;
                return true;
                }
            }
        }

        return false;
    }

}