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

    protected int nutrition; // hvor meget energi deres ådsel giver 

    public Animal(int max_age, int start_energy, Set<String> food, int nutrition) {
        age = 0; eat_timer = 0; reproduce_timer = 0; 
        this.nutrition = nutrition; 
        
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

        nutrition = 10; 
    }

    @Override
    public void act(World world) {
        this.world = world; 
        age++; 
        eat_timer++; reproduce_timer ++; 
        
        if(!is_sleeping) {
            energy(); 
            eat(); 
            reproduce();  

            if(age > MAX_AGE || eat_timer != 0 && age % eat_timer == 0) {
                die();  
            }
        }
    }

    // fjerner dette dyr fra verden og sætter en carcass på pladsen 
    protected void die() {
        world.delete(this); 
        world.setTile(world.getLocation(this), new Carcass(true, nutrition)); 
    }

    

    protected void eat() {
        if(eats_plants && eatPlant()) {
            eat_timer = 0; 
        } else {
            hunt(); 
            eat_timer = 0; 
        }
    }

    protected boolean eatPlant() {
        Location l; 
        if(food.contains("grass") && searchSurroundingTiles(Grass.class) != null) {
            l = searchSurroundingTiles(Grass.class); 
            world.move(this, l); 
            world.delete(world.getTile(l)); 
            return true; 
        } else if(food.contains("berry") && searchSurroundingTiles(Berry.class) != null){
            l = searchSurroundingTiles(Berry.class); 
            // skal lige tænkes igennem ..... 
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
    }

    protected void move() {
        moveRandomly(); 
    }

    private void moveRandomly () {
        world.move(this, getRandomEmptySurroundingTile());
    }

    /* reproduce mangler at tage hensyn til det andet dyr: 
        så de ikke begge laver en baby
        så det andet dyrs reproduce_timer også passer
    */
    protected void reproduce() {
        Location l = searchSurroundingTiles(this.getClass()); 
        if(l != null && age > 10 && age < 50 && reproduce_timer > 15) { // reproduce_timer ville være mere intuitiv som cooldown
            reproduce_timer = 0; 
            world.setTile(getRandomEmptySurroundingTile(), createBaby());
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
        if(list.size() < 0) {
            return null; 
        }
        return list.get(r.nextInt(list.size())); 
    }

    protected Location searchSurroundingTiles(Class<?> type){
        Location currentLocation = world.getLocation(this);
        Set<Location> surroundingTiles = world.getSurroundingTiles(currentLocation);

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
        return nutrition; 
    }

    // til test
    public int getMaxAge(){
        return MAX_AGE; 
    }

    public int getAge(){
        return age; 
    }
}
