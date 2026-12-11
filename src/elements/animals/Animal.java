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
import elements.habitats.Habitat;
import elements.vegetation.Bush;
import elements.vegetation.Grass;
import elements.vegetation.Plant;

/*
    Dyr ældes, spiser, bevæger sig, reproducerer, dør af gammel alder eller sult 
*/

public class Animal implements Actor, DynamicDisplayInformationProvider {
    protected final int MAX_AGE; 
    protected int age; 
    protected int hunger; 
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
    protected Location start_location; 

    protected Map<Class<?>, Integer> animal_health; 
    protected Map<Class<?>, Integer> food_energy; 

    public Animal(boolean input, int max_age, List<Class<?>> food, int radius, int reproduce_timer) {
        Random r = new Random(); 

        MAX_AGE = max_age; 

        // input er ikke implementeret endnu 
        age = input ? r.nextInt(MAX_AGE/2) : 0; 
        hunger = age; 
        
        this.food = food;
        this.radius = radius; 
        this.reproduce_timer = reproduce_timer; 

        animal_health = animalHealthSetup(); 
        food_energy = foodEnergySetup(); 
    }

    // !! subklasser bør ikke override act() !!
    @Override
    public void act(World world) {
        this.world = world; 
        if(start_location == null) start_location = world.getLocation(this); 
        age++; hunger --; 
        objective = findObjective(); 

        if(!is_sleeping) hunger++; 

        if(liveStep()) live(); 

        if(age > MAX_AGE || hunger > MAX_AGE/2) die();  
    }

    // unge dyr og gamle dyr er langsommere end voksne dyr 
    private boolean liveStep() {
        boolean young = age < MAX_AGE/0.25; 
        boolean old = age > MAX_AGE/0.75; 
        return (!young && !old) || (young || old) && age % 2 == 0; 
    }

    protected String findObjective() {
        if(objective != null) return objective; // 1. prioritet: fortsæt med objective 
        if(age % reproduce_timer == 0) return "reproduce"; 
        return "eat"; 
    }

    protected void live() {
        switch(objective) {
            case("sleep"): 
                sleep(); 
                break; 
            case("wake_up"): 
                wakeUp(); 
                resetObjective(); 
                break; 
            case("reproduce"): 
                reproduce(); 
                break; 
            case("eat"): 
                eat(); 
                break; 
            default: 
                break; 
        }
    }

    protected boolean eat() {
        Object potential_target = foodWithinRadius(); 
        boolean target_alive = targetAlive(); 

        if(!target_alive && potential_target == null){
            target = null; 
            moveRandomly(); 
            return true; 
        }
        if((target == null || !target_alive) && potential_target != null) {
            target = potential_target; 
        }

        // 1. target er gyldigt: hunt eller move eller spis
        if(target instanceof Animal) { // target skal dræbes først  
            objective = "hunt"; 
            return true; 
        } 
        // 1.2 target er en plant (håndteres her) eller Carcass (håndteres i Hunter)
        if(moveToX(target) && target != null) {
            if(target instanceof Plant) {
                eatPlant(); 
                return true; 
            }
        }
        return false; // target er Carcass
    }

    protected boolean targetAlive() {
        return world.getEntities().get(target) != null; 
    }

    private void eatPlant() {
        if(target instanceof Bush) {
            Bush t = (Bush) target; 
            if(t.hasBerries()) {
                world.remove(target); 
                System.out.println(t); 
            } else {
                
            }
        } else {
            world.delete(target); 
        }
        hunger -= food_energy.get(target.getClass());
        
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
            try {
                mate = world.getTile(searchSurroundingTiles(this, radius+2)); 
            } catch (NullPointerException e) { // ingen mate fundet 
                moveRandomly(); 
                return; 
            }
        // 2. rykker hen til artsfællen 
        } else if(moveToX(mate) && mate != null) { 
            Location l = getRandomEmptySurroundingTile(); 
            if(l != null) world.setTile(l, createBaby());
            resetObjective(); // målet er opnået 
        }
    }

    // fjerner dette dyr fra verden og sætter en carcass på pladsen 
    protected void die() {
        Location l = world.getLocation(this); 
        world.delete(this); 
        world.setTile(l, new Carcass(age/4)); 
        if(habitat != null) habitat.animalDeath(this);
    }

    // returnerer true når dyret sover (til override)
    protected boolean sleep() {
        if(is_sleeping) return true; 
        
        if (habitat != null && !habitat.isInside(this) && moveToX(habitat)) {
            habitat.setWorld(world); 
            habitat.enter(this);
            is_sleeping = true; 
            return true; 
        }

        return false; 
    }

    protected void wakeUp() {
        habitat.exit(this); 
        is_sleeping = false; 
    }

    // bevæger dyret 1 tile (evt. diagonalt) mod et objekt
    // returnerer true hvis dyret er ved objektet 
    protected boolean moveToX(Object o) {
        Location l = world.getLocation(this); 
        Location lt = o instanceof Location ? (Location) o : world.getLocation(o); 

        if(compareLocations(l, lt, false)) return true; // dyret er ved o

        int x = (l.getX() == lt.getX()) ? 0 : (l.getX() < lt.getX()) ? 1 : -1; 
        int y = (l.getY() == lt.getY()) ? 0 : (l.getY() < lt.getY()) ? 1 : -1; 
        l = new Location(l.getX() + x, l.getY() + y); 

        // juster l hvis der ikke er plads (to måder)
        if(!world.isTileEmpty(l)) {
            l = new Location(l.getX() - x, l.getY()); 
            if(!world.isTileEmpty(l)) {
                l = new Location(l.getX() + x, l.getY() - y); 
            }
        }

        if(world.isTileEmpty(l)) {
            world.move(this, l);    
            if(compareLocations(l, lt, false)) return true; // dyret er ved o
        }
        return false; 
    }

    protected boolean compareLocations(Location l1, Location l2, boolean onlySameTile) {
        boolean same_location = l1.equals(l2); 
        if(onlySameTile) return same_location; 
        return same_location || world.getSurroundingTiles(l1).contains(l2); 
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
                if(world.getTile(l) instanceof Bush) {
                    Bush b = (Bush) world.getTile(l); 
                    if(b.hasBerries()) {
                        return world.getTile(l); 
                    }
                } else {
                    return world.getTile(l); 
                }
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
        boolean nb = type instanceof NonBlocking; 
        Object type_class = type instanceof Class ? type : type.getClass(); // type_class er altid et Class object
        Object o = null; 
        
        for(int i = 0; i < radius; i++) { // søger først tætteste tiles
            Set<Location> surrounding_tiles = world.getSurroundingTiles(world.getLocation(this), i);
            
            for (Location tile : surrounding_tiles) {
                try {
                    o = nb ? world.getNonBlocking(tile) : world.getTile(tile);
                } catch (Exception e) {
                    o = null; 
                }

                // hvis der findes et objekt på tile && det svarer til type
                if (o != null && o.getClass().equals(type_class)) {
                    return tile; 
                }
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
        map.put(Bush.class, 5); 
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

    public void setAge(int age) {
        this.age = age; 
    }

    public int getRadius() {
        return radius; 
    }

    @Override
    public String toString(){
        return this.getClass().getName();
    }

    private Map<Class<?>, Integer> animalHealthSetup() {
        Map<Class<?>, Integer> map = new HashMap<>(); 
        map.put(Rabbit.class, 50); 
        map.put(Wolf.class, 150); 
        map.put(Bear.class, 200); 
        map.put(Bee.class, 1); 
        return map; 
    }
}
