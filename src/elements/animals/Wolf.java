package elements.animals;
 
import java.awt.Color;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import elements.Carcass;
import elements.habitats.Habitat;
import elements.habitats.HabitatFullException;
import elements.habitats.WolfDen;
import elements.vegetation.Bush;
import elements.vegetation.Grass;
import itumulator.executable.DisplayInformation;
import itumulator.world.Location;
 
/*
K2-1a. Ulve kan placeres på kortet når input filerne beskriver dette.
K2-1b. Ulve kan dø, hvilket resulterer I at de fjernes fra verdenen.
K2-1c. Ulve jager andre dyr og spiser dem for at opnå energi.
K2-2a. Ulve er et flokdyr. De søger konstant mod andre ulve i flokken. Når inputfilen
beskriver (på en enkelt linje) at der skal placeres flere ulve, bør disse automatisk være
i samme flok.
K2-3a. Ulve og deres flok, tilhører en ulvehule, det er også her de formerer sig. Ulve
’bygger’ selv deres huler. Møder en ulv en ulv fra en anden flok, kæmper de mod
hinanden*/
 
 
public class Wolf extends Hunter {
    private WolfDen den; 
    private Wolf leader; 
    private boolean hunt_ongoing; 

    public Wolf() {
        List<Class<?>> food = new ArrayList<>(); 
        food.add(Wolf.class);food.add(Rabbit.class); food.add(Carcass.class); food.add(Bush.class); food.add(Bear.class); food.add(Grass.class); 
        super(false, 300, food, 3, 20, 25);
    }

    public void hunt() {
        if(!targetAlive()) { // dette skal gøres på en bedre måde
            System.out.println("hunt/wolf : !targetAlive()"); 
            target = null; 
            objective = "eat"; 
            hunt_ongoing = false; 
            return; 
        }

        if(target instanceof Wolf) {
            if(den.getWolves().contains(target)) {
                target = null; 
                resetObjective(); return; 
            }
        }

        // 1. Første ulv, der finder et target, starter en jagt
        if(!hunt_ongoing) {
            hunt_ongoing = true; 
            for(Wolf w : den.getWolves()) {
                w.setObjective("hunt"); 
                w.setTarget(target); 
            }
        }
        
        // 2. Første ulv ved target bliver leder 
        if(leader == null && world.getSurroundingTiles(world.getLocation(target)).contains(world.getLocation(this))) {
            leader = this; 
            for(Wolf w : den.getWolves()) {
                w.setLeader(this); 
            }
        }

        // 3. Lederen styrer target_health (en del kodedupliaktion her desværre)
        if(leader != null && leader.equals(this)) {
            // 0. target_health setup (kun når en ny jagt starter)
            if(target_health == null) target_health = super.animal_health.get(target.getClass()); 
            
            // 1. angriber 
            target_health -= attack_damage * wolvesAtTarget(); 

            // 2. tjekker om target er død
            if(target_health <= 0) {
                kill(); 
                for(Wolf w : den.getWolves()) {
                w.setObjective("eat"); 
                w.setLeader(null); 
            }
            }
        } else {
            moveToX(target); 
        }
    }

    private int wolvesAtTarget() {
        Set<Location> surrounding_tiles = world.getSurroundingTiles(world.getLocation(target)); 
        int amount = 0; 
        if (den.getWolves().size() > 1) {
        for(Wolf wolf : den.getWolves()) {
            if(surrounding_tiles.contains(world.getLocation(wolf))){
                amount++; 
            }
        }
    }
        return amount; 
    }

    @Override
    public void reproduce() {
        // 1. leder efter artsfælle inden for udvidet radius
        if(mate == null) {
            Location l = searchSurroundingTiles(this, radius+2); 
            if(l != null) mate = world.getTile(searchSurroundingTiles(this, radius+2)); 
            if(mate == null || !(den.getWolves().contains(mate))) {
                moveRandomly(); 
                return; 
            }
        }
        // får fat i mate som en Wolf
        Wolf w_mate = null; 
        for(Wolf w : den.getWolves()) {
            if(w.equals(mate)) {
                w_mate = w; 
            }
        } 
        mate = null; 

        // 2. rykker til habitat (bemærk kun et & - det er smart her)
        if(moveToX(den) & w_mate.moveToX(den)) {
            boolean thisEntered = false;
            try {
                den.enter(this);
                thisEntered = true;
                den.enter(w_mate);
            } catch (HabitatFullException e) {
                if(thisEntered) {
                    den.exit(this);
                }
                return;
            }
            Location l = getRandomEmptySurroundingTile(); 
            if(l != null) {
                Wolf baby = new Wolf(); 
                den.addWolf(baby); 
                world.setTile(l, baby);
            }
            hunger += 20; 

            // nedenstående burde være noget i stil med: this.sleep(3); w_mate.sleep(3); 
            // så man kan se, at de går ind og ud af hulen. 
            den.exit(this); den.exit(w_mate); 

            objective = null; // målet er opnået 
        }
    }

    public void setTarget(Object target) {
        super.target = target;
    }

    public void setLeader(Wolf l) {
        leader = l;
    }

    public void setHabitat(WolfDen h) {
        den = h; 
    }

    public Habitat getHabitat() {
        return den; 
    }
 
 
    // K2-1c: går et skridt mod en kanin den kan se (3 felter væk), ellers et tilfældigt sted hen
 
    @Override
    public DisplayInformation getInformation() {
        if (age < 146) {
            return new DisplayInformation(Color.white, "wolf-small", false);
        } else {
            return new DisplayInformation(Color.white, "wolf", false);
        }
    }
}