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

    protected List<Object> food; 
    protected int eat_timer; 
    protected boolean eats_plants; 
    protected int reproduce_timer; 
    protected int radius; 
    protected Object target; 

    public Animal(int max_age, boolean random_age, int start_energy, List<Object> food, int eat_timer, int reproduce_timer) {
        age = 0; // hvis random_age --> random 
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
        age++; energy --; 
        
        if(!is_sleeping && world.contains(this)) {
            if(energy < age_energy[0] && age % 3 == 0) { // sløv 
                move(); 
            } else if (energy > age_energy[0] && energy < age_energy[1] && age % 2 == 0) { // mellemfrisk
                move(); 
            } else { // meget frisk 
                move(); 
            }
        }
        reproduce();  

        if(age > MAX_AGE || energy == 0) {
            die();  
        }
    }

    // finder mad indenfor radius
    protected Object foodWithinRadius(int radius) {
        Object o; 
        for(Object f : food) {
            o = searchSurroundingTiles(f.getClass(), radius); 
            if(o != null) {
                return o; 
            }
        }
        return null; 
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


    // bestemmer om dyret skal bevæge mod target eller tilfældigt
    protected void move() {
        Object o = foodWithinRadius(radius); 
        if(target indenfor rækkevidde) {
            eat(); 
        }
        if(target != null) {
            moveToTarget(); 
        } else if(o != null) {
            target = o; 
            moveToTarget(); 
        } else {
            moveRandomly(); 
        }
    }


    /* 
        1. tjekker om dyret er ved sit target: ---> kalder eat() <----
        2. ellers: bevæger dyret mod target */ 
    protected void moveToTarget() {
        // 1. tjek om dyret er ved target: 
        // hvis target er blocking: stå på surrounding tile
        // hvis target er nonblocking: stå på samme tile
            eat(); 

        // 2. ryk: 
        // afhængigt af energy: hvor mange skridt mod target den kan rykke sig
    }

    // spiser plante 
    protected void eat() {
        // hvis target er en plante
        // spis plante kode her 
    }

    protected boolean eatPlant() {
        Object o; 

        Location g = searchSurroundingTiles(Grass.class,1); 
        Location b = searchSurroundingTiles(Berry.class,1); 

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


    protected void moveRandomly () { 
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
        Location l = searchSurroundingTiles(this.getClass(), 1); 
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

    protected Location searchSurroundingTiles(Class<?> type, int radius){
        Location l = null; 
        try {
            l = world.getLocation(this);
        } catch (IllegalArgumentException e) {
            return null; 
        }
        Set<Location> surroundingTiles = world.getSurroundingTiles(l, radius);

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

    // til test
    public int getMaxAge(){
        return MAX_AGE; 
    }

    public int getAge(){
        return age; 
    }
}
