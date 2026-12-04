package elements.animals; 

import itumulator.world.World;

import java.util.ArrayList;
import java.util.List;

import itumulator.world.Location;

public class Hunter extends Animal {
    protected int attack_damage; 
    protected int target_health; 
    protected List<Object> prey; 

    // protected Map<Object, Integer> prey_health;

    public Hunter (boolean input, int max_age, int[] energy_levels, List<Object> food, int radius, int reproduce_timer, int attack_damage) {
        super(false, max_age, new int[] {50, 70}, food, 2, 15);
        
        this.attack_damage = attack_damage; 
        
        // skal lige gennemtænkes
        prey = new ArrayList<>(); 
        prey.add(new Rabbit()); 

    }

    protected void eat() {
        super.eat(); // der sker kun noget hvis target er en plante

        if(super.target instanceof Carcass) {
            eatCarcass(); 
        } else if (super.target instanceof Animal) {
            attack(); 
        }
    }


    public void attack() {   
        // hvis ikke punkt 1 og 2 er lavet, så lav dem: 
            // 1. tjek target type: instanceof ...
            // 2. target_health = (afhænger af target type)
            // 2.1: mass = target_health; 
        // 3. attack: target_health -= attack_damage; 
        // 4. hvis target_health <= 0 --> sæt new Carcass(mass); 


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
    protected void kill(Location prey_location, int energy) {
        world.delete(world.getTile(prey_location)); 
        world.setTile(prey_location, new Carcass(energy)); 
    }

    // måske 
    protected int attackDamage() {
        // beregner tilfældig attack_damage (indenfor interval)
        return attack_damage; 
    }

    public boolean eatCarcass() {
        Object o = super.target; // carcass

        Location here = world.getLocation(this);
        for (Location l : world.getSurroundingTiles(here)) {
            if (world.getTile(l) instanceof Rabbit) {
                world.delete(world.getTile(l));
                energy = energy + 15;
                return true;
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