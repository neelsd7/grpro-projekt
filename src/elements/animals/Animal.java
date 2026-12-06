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

import elements.Carcass;
import elements.Honey;
import elements.habitats.Habitat;
import elements.habitats.HabitatFullException;
import elements.vegetation.BerryBush;
import elements.vegetation.Grass;
import elements.vegetation.Plant;

/*
    Dyr ældes, spiser, bevæger sig, reproducerer, dør af gammel alder eller sult 
*/

public class Animal implements Actor, DynamicDisplayInformationProvider {
    protected final int MAX_AGE; 
    protected int age; 
    protected final int[] ENERGY_LEVELS; 
    protected int energy; 
    protected List<Class<?>> food; 
    protected int reproduce_timer; 
    protected int radius; 

    protected World world; 
    protected boolean is_in_habitat; 
    protected boolean is_sleeping; 

    protected Object target; 
    protected Habitat habitat; 
    protected String objective; 
    protected Object mate; 

    protected Map<Class<?>, Integer> food_energy; 

    public Animal(boolean input, int max_age, int[] energy_levels, List<Class<?>> food, int radius, int reproduce_timer) {
        Random r = new Random(); 

        MAX_AGE = max_age; 
        ENERGY_LEVELS = energy_levels; 

        // input er ikke implementeret endnu 
        age = input ? r.nextInt(MAX_AGE/2) : 0; 
        energy = input ? r.nextInt(ENERGY_LEVELS[0]) + ENERGY_LEVELS[0]/2 : ENERGY_LEVELS[1]; 
        
        this.food = food;
        this.radius = radius; 
        this.reproduce_timer = reproduce_timer; 

        food_energy = foodEnergySetup(); 
    }

    // !! subklasser bør ikke override act() !!
    @Override
    public void act(World world) {
        this.world = world; 
        age++; energy --; 

        objective = findObjective(); 
        if(liveStep()) live(); 

        if(age > MAX_AGE || energy == 0) die();  
    }

    private boolean liveStep() {
        return energy < ENERGY_LEVELS[0] && age % 3 == 0 || energy > ENERGY_LEVELS[0] && energy < ENERGY_LEVELS[1] && age % 2 == 0 || energy > ENERGY_LEVELS[1]; 
    }

    protected String findObjective() {
        if(objective != null) return objective; // 1. prioritet: fortsæt med objective 
        if(age % reproduce_timer == 0) return "reproduce"; 
        return "eat"; 
    }

    protected void live() {
                System.out.println(objective + " " + toString());
        switch(objective) {
            case("sleep"): 
                sleep(); 
                System.out.println(objective + "sleep");
            case("wake_up"): 
                wakeUp(); 
                System.out.println(objective + "wake_up");
            case("reproduce"): 
                reproduce(); 
                System.out.println(objective + "reproduce");
            case("eat"): 
                eat(); 
                System.out.println(objective + "eat");
            default: 
                return; 

        }
    }

    protected boolean eat() {
        Object potential_target = foodWithinRadius(); 
        boolean target_alive = false; 
        try {
            world.contains(target);
            target_alive = true; 
        } catch (IllegalArgumentException e) {}
        if(target == null && target_alive) throw new IllegalArgumentException("noget er sket i eat() som ikke burde være muligt"); 

        if(!target_alive && potential_target == null){
            target = null; 
            moveRandomly(); 
            return true; 
        }
        if(target == null || !target_alive && potential_target != null) {
            target = potential_target; 
        }

        // 1. target er gyldigt: hunt eller move eller spis
        if(target instanceof Animal) { // target skal dræbes først  
            objective = "hunt"; 
            return true; 
        } 
        // 1.2 target er en plant (håndteres her) eller Carcass (håndteres i Hunter)
        if(moveToX(target)) {
            if(target instanceof Plant) {
                eatPlant(); 
                return true; 
            }
        }
        return false; // target er Carcass
    }

    private void eatPlant() {
        world.delete(target); 
        energy += food_energy.get(target.getClass());
        
        target = null; 
        resetObjective(); // dyret har spist op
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
            System.out.println("Fejl i die()");   //// <--- SKAL UNDERSØGES
        }
    }

    protected boolean sleep() {
        // hvis dyret har et habitat, er ved habitatet, men ikke er i habitatet --> enter 
        if (habitat != null && moveToX(habitat) && !habitat.isInside(this)) {
            habitat.enter(this);
            return true; 
        }
        return false; 
    }

    protected void wakeUp() {
        habitat.exit(this); 
    }

    // bevæger dyret 1 tile (evt. diagonalt) mod et objekt
    // returnerer true hvis dyret er ved objektet 
    protected boolean moveToX(Object o) {
        Location l = world.getLocation(this); 
        Location lt = world.getLocation(o); 

        if(l.equals(lt) || world.getSurroundingTiles(l).contains(lt)) return true; // dyret er ved o

        int x = (l.getX() == lt.getX()) ? 0 : (l.getX() < lt.getX()) ? 1 : -1; 
        int y = (l.getY() == lt.getY()) ? 0 : (l.getY() < lt.getY()) ? 1 : -1; 
        
        Location l0 = new Location(l.getX() + x, l.getY() + y); 

        try {
            world.move(this, l0);    
            if(l.equals(lt) || world.getSurroundingTiles(l0).contains(lt)) return true; // dyret er ved o
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage() + "    moveToX fejlede"); 
        }
        return false; 
    }

    protected void moveRandomly () { 
        Location l = getRandomEmptySurroundingTile();
        if(l != null) world.move(this, l);
    }

    // finder mad indenfor radius
    protected Object foodWithinRadius() {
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
        Object type_class = type instanceof Class ? type : type.getClass(); // bliver et Class object

        for (Location tile : surroundingTiles) {
            Object o = nb ? world.getNonBlocking(tile) : world.getTile(tile); 
            // hvis der findes et objekt på tile && det svarer til type
            if (o != null && o.getClass().equals(type_class)) {
                return tile; 
            }
        }
        return null; 
    }

    protected Object createBaby() {
        return null; 
    }

    protected void resetObjective() {
        objective = null; 
    }

    public void setObjective(String s) {
        objective = s; 
    }

    private Map<Class<?>, Integer> foodEnergySetup() {
        Map<Class<?>, Integer> map = new HashMap<>(); 
        map.put(Carcass.class, 20); // per bid
        map.put(Grass.class, 5); 
        map.put(BerryBush.class, 15); 
        map.put(Honey.class, 10);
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

    @Override
    public String toString(){
        return this.getClass().getName() + " " + world.getLocation(this).toString();
    }
}
