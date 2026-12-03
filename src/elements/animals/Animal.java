package elements.animals; 

import itumulator.simulator.Actor;
import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider; 

import itumulator.world.World; 
import itumulator.world.Location;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;

import elements.Eatable;
import elements.vegetation.Berry;
import elements.vegetation.Grass;

/*
    Dyr ældes, spiser, bevæger sig, reproducerer, dør af gammel alder eller sult 
*/

public class Animal implements Actor, DynamicDisplayInformationProvider {
    protected World world; 
    protected Location habitat_location; 
    protected boolean is_sleeping; 

    protected int age; 
    protected final int MAX_AGE; 
    protected int[] age_energy; 
    protected int energy; 

    protected Set<String> food; 
    protected int eat_timer; 
    protected boolean eats_plants; 
    protected int reproduce_timer; 
    protected int radius; 

    public Animal(int max_age, int start_energy, Set<String> food, int eat_timer, int reproduce_timer) {
        age = 0; 
        this.eat_timer = eat_timer; 
        this.reproduce_timer = reproduce_timer; 
        radius = 2; 
        
        MAX_AGE = max_age; 
        energy = start_energy;  

        age_energy = new int[2]; 
        age_energy[0] = 30; 
        age_energy[1] = 50;

        this.food = food;  

        if(food.contains("grass") || food.contains("berry")) {
            eats_plants = true; 
        } else {
            eats_plants = false; 
        }
    }

    @Override
    public void act(World world) {
        this.world = world; 
        age++; 
        
        if(!is_sleeping && world.contains(this)) {
           // Object o = foodWithinRadius(radius); 
            energy(); 
            eat(); 
            reproduce();  

            if(age > MAX_AGE || energy == 0) {
                die();  
            }
        }
    }

    // fjerner dette dyr fra verden og sætter en carcass på pladsen 
    protected void die() {
        Location l; 
        try {
            l = world.getLocation(this); 
        } catch (IllegalArgumentException e) {
            return; 
        }
        world.delete(this); 
        //world.setTile(l, new Carcass(true, nutrition)); 
    }

    protected void eat() {
        if(eats_plants && eatPlant()) {
            energy++; 
        } else {
            hunt(); 
        }
    }

    protected boolean eatPlant() {
        Object o; 
        /*try {
            o = world.getNonBlocking(world.getLocation(this)); 
            if(food.contains("grass") && o instanceof Grass || food.contains("berry") && o instanceof Berry) {
                world.delete(o); 
                return true; 
            }
        } catch (Exception e) {
            o = null; 
        }*/

        Location g = searchSurroundingTiles(Grass.class); 
        Location b = searchSurroundingTiles(Berry.class); 

        o = world.getNonBlocking(world.getLocation(this)); 

        if(food.contains("grass") && g != null) {
            world.move(this, g);
            if (o instanceof Grass) {
                world.delete(world.getNonBlocking(world.getLocation(this)));
                energy = energy + 3;
            }
        
            return true; 
        } else if(food.contains("berry") && b != null){
            //Hvis busken har bær
            //Move til busken
            //energy = energy + 15 ----- samme mængde energy som hvis bjørnen spiser en kanin -----
            //Dette if-statement skal nok rykkes øverst, ellers vil grass altid få første-prioritet
            return true; 
        } else {
            return false; 
        }
    }

    protected void hunt() {
        
    }

    private void energy() {
        if (age > age_energy[1] && age % 6 == 0) {
            move();
        } else if (age > age_energy[0] && age < age_energy[1] && age % 4 == 0){ 
            move();
        } else if (age % 2 == 0) {
            move();     
        }
        energy--; 
    }

    protected void move() {
        moveRandomly(); 
    }

    private void moveRandomly () { 
        try {
            Location l = getRandomEmptySurroundingTile();
            world.move(this, l);
        } catch (IllegalArgumentException e) {
            return; 
        }
    }

    /* reproduce mangler at tage hensyn til det andet dyr: 
        så de ikke begge laver en baby
        så det andet dyrs reproduce_timer også passer
    */
    protected void reproduce() {
        Location l = searchSurroundingTiles(this.getClass()); 
        if(l != null && age > 10 && age < 50 && reproduce_timer > 15) { // reproduce_timer ville være mere intuitiv som cooldown
            reproduce_timer = 0; 
            try {
                l = getRandomEmptySurroundingTile(); 
                world.setTile(l, createBaby());
            } catch (IllegalArgumentException e) {
                return; 
            }
        }
    }

    /* createBaby implementeres i subklasserne. eksempel: 
        return new Rabbit(); 
    */
    protected Object createBaby() {
        return null; 
    }

    protected Location getRandomEmptySurroundingTile() {
        Random r = new Random();
        List<Location> list = new ArrayList<>(world.getEmptySurroundingTiles(world.getLocation(this)));
        if(list.size() == 0) {
            throw new IllegalArgumentException("No empty tiles!"); 
        }
        return list.get(r.nextInt(list.size())); 
    }

    protected Location searchSurroundingTiles(Class<?> type){
        Location l = null; 
        try {
            l = world.getLocation(this);
        } catch (IllegalArgumentException e) {
            return null; 
        }
        Set<Location> surroundingTiles = world.getSurroundingTiles(l);

        for (Location tile : surroundingTiles) {
            if (world.getTile(tile) != null && world.getTile(tile).getClass().equals(type)) {
                return tile; 
            }
        }
        return null; 
    }
    
    public DisplayInformation getInformation() {
        return null; 
    }

    public int getNutrition() {
        return energy; 
    }

    // til test
    public int getMaxAge(){
        return MAX_AGE; 
    }

    public int getAge(){
        return age; 
    }
}
