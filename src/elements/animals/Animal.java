package elements.animals; 

import itumulator.simulator.Actor;
import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider; 

import itumulator.world.World; 
import itumulator.world.Location;
import itumulator.world.NonBlocking;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import elements.vegetation.BerryBush;
import elements.vegetation.Grass;

/*
    Dyr ældes, spiser, bevæger sig, reproducerer, dør af gammel alder eller sult 
*/

    /*
    metode rækkefølge: 
        act() --> move()                        (move() bruger foodWithinRadius(radius))
            move() --> moveToTarget() 
                moveToTarget() --> eat()
                    eat() --> spiser plante     (husk eat override i Hunter)
            move() --> moveRandomly() 
    */

public class Animal implements Actor, DynamicDisplayInformationProvider {
    protected final int MAX_AGE; 
    protected int age; 
    protected final int[] ENERGY_LEVELS; 
    protected int energy; 
    protected List<Object> food; 
    protected int reproduce_timer; 
    protected int radius; 

    protected World world; 
    protected boolean is_in_habitat; 
    protected boolean is_sleeping; 

    protected Object target; 
    protected Object habitat; 
    protected String objective; 
    protected Object mate; 

    protected Map<Class<?>, Integer> food_energy; 

    public Animal(boolean input, int max_age, int[] energy_levels, List<Object> food, int radius, int reproduce_timer) {
        Random r = new Random(); 

        MAX_AGE = max_age; 
        ENERGY_LEVELS = energy_levels; 

        age = input ? r.nextInt(MAX_AGE/2) : 0; 
        energy = input ? r.nextInt(ENERGY_LEVELS[0]) + ENERGY_LEVELS[0]/2 : ENERGY_LEVELS[1]; 
        
        this.food = food;
        this.radius = radius; 
        this.reproduce_timer = reproduce_timer; 

        food_energy = foodEnergySetup(); 
    }

    @Override
    public void act(World world) {
        this.world = world; 
        age++; energy --; 

        objective = findObjective(); 

        if (energy < ENERGY_LEVELS[0] && age % 3 == 0 || energy > ENERGY_LEVELS[0] && energy < ENERGY_LEVELS[1] && age % 2 == 0 || energy > ENERGY_LEVELS[1]) {
            live(); 
        } 
        
        if(age > MAX_AGE || energy == 0) die();  
    }

    protected String findObjective() {
        // 0. sleep (kun for Rabbit) ...

        // 1. fortsæt med objective
        if(objective != null) return objective; 

        // 2. reproduce 
        if(age % reproduce_timer == 0) return "reproduce"; 

        // 3. eat 
        return "eat"; 
    }

    protected void live() {
        switch(objective) {
            case("sleep"): 
                sleep(); 
            case("wake_up"): 
                wakeUp(); 
            case("reproduce"): 
                reproduce(); 
            case("eat"): 
                moveToFood(); 
            default: 
                moveRandomly(); 
        }
    }

    // bevæger dyr til target (mad), kalder derefter eat()
    protected void moveToFood() {
        // har allerede et target, bevæger sig mod target. hvis den er ved target: spis det
        if(target != null && moveToX(target)) { 
            eat(); 
            return; 
        }

        // finder (måske) et target
        Object o = foodWithinRadius(radius); 
        if(o != null) {
            target = o;
            moveToFood(); 
        } else {
            moveRandomly(); 
        }
    }

    // bevæger sig 1 tile (evt. diagonalt) mod o (et target (men ikke nødvendigvis selve target))
    protected boolean moveToX(Object o) {
        Location l = world.getLocation(this); 
        Location lt = world.getLocation(o); 

        if(l.equals(lt) || world.getSurroundingTiles(l).contains(lt)) return true; // dyret er ved o

        int x = (l.equals(lt)) ? 0 : (l.getX() < lt.getX()) ? 1 : -1; 
        int y = (l.equals(lt)) ? 0 : (l.getY() < lt.getY()) ? 1 : -1; 
        
        Location l0 = new Location(l.getX() + x, l.getY() + y); 

        try {
            world.move(this, l0);    
            if(l.equals(lt) || world.getSurroundingTiles(l0).contains(lt)) return true; // dyret er ved o
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage()); 

        }

        return false; 
    }

    protected void moveRandomly () { 
        Location l = getRandomEmptySurroundingTile();
        if(l != null) world.move(this, l);
    }

    protected void sleep() {}
    protected void wakeUp() {}

    // spiser plante 
    protected void eat() {
        if(target instanceof Grass) {
            world.delete(target); 
            energy += food_energy.get(Grass.class); 
        } else if (target instanceof BerryBush) {
            world.delete(target); 
            energy += food_energy.get(Grass.class); 
        }

        objective = null; 
        target = null; 
    }


    /* reproduce mangler at tage hensyn til det andet dyr: 
        så de ikke begge laver en baby
        så det andet dyr er af en passende alder ... 
    */
    protected void reproduce() {
        // 1. leder efter artsfælle inden for udvidet radius
        if(mate == null) {
            mate = world.getTile(searchSurroundingTiles(this, radius+2)); 
            if(mate == null) {
                moveRandomly(); 
                return; 
            }
        }

        // 2. rykker hen til artsfællen 
        if(moveToX(mate)) {
            Location l = getRandomEmptySurroundingTile(); 
            if(l != null) world.setTile(l, createBaby());

            objective = null; // målet er opnået 
        }
    }

    // fjerner dette dyr fra verden og sætter en carcass på pladsen 
    protected void die() {
        Location l; 
        try {
            l = world.getLocation(this); 
            world.delete(this); 
            world.setTile(l, new Carcass(true, energy)); 
        } catch (IllegalArgumentException e) {
            System.out.println("Fejl i die()"); 
        }
    }

    // finder mad indenfor radius
    protected Object foodWithinRadius(int radius) {
        Location l; 
        for(Object f : food) {
            l = searchSurroundingTiles(f, radius); 
            if(l != null) {
                return world.getTile(l); 
            }
        }
        return null; 
    }

    // returnerer null hvis den ikke finder noget
    protected Location getRandomEmptySurroundingTile() {
        Random r = new Random();
        List<Location> list = new ArrayList<>(world.getEmptySurroundingTiles(world.getLocation(this)));
        if(list.size() == 0) {
            return null; 
        }
        return list.get(r.nextInt(list.size())); 
    }

    // returnerer null hvis den ikke finder noget
    protected Location searchSurroundingTiles(Object type, int radius){
        Set<Location> surroundingTiles = null; 
        try {
        surroundingTiles = world.getSurroundingTiles(world.getLocation(this), radius);

        } catch (IllegalArgumentException e) {
            return null; 
        }
        boolean nb = type instanceof NonBlocking; 

        for (Location tile : surroundingTiles) {
            Object o = nb ? world.getNonBlocking(tile) : world.getTile(tile); 
            // hvis der findes et objekt på tile && det svarer til type
            if (o != null && o.getClass().equals(type.getClass())) {
                return tile; 
            }
        }
        return null; 
    }

    protected Object createBaby() {
        return null; 
    }

    private Map<Class<?>, Integer> foodEnergySetup() {
        Map<Class<?>, Integer> map = new HashMap<>(); 
        map.put(Carcass.class, 20); // per bid
        map.put(Grass.class, 5); 
        map.put(BerryBush.class, 15); 
        return map; 
    }

    public DisplayInformation getInformation() {
        return null; 
    }

    // til test
    public int getMaxAge(){
        return MAX_AGE; 
    }

    public int getAge(){
        return age; 
    }

    public int getRadius() {
        return radius; 
    }
}
