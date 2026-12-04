package elements.animals;
 
import java.awt.Color;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import elements.habitats.Habitat;
import elements.habitats.WolfDen;
import itumulator.executable.DisplayInformation;
import itumulator.world.Location;
import itumulator.world.World;
 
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
    WolfDen den; 
    Wolf leader; 
    boolean isLeader; 

    public Wolf() {
        List<Object> food = new ArrayList<>(); 
        food.add("grass"); food.add("berry"); food.add("rabbit"); food.add("wolf"); food.add("carcass"); 
        super(false, 400, new int[] {50, 70}, food, 3, 20, 20);
    }


    // første ulv til at finde mad indenfor sin radius bliver leder 
    @Override
    protected void moveToFood() {
        Object o = super.foodWithinRadius(radius); 

        // hvis flokken har en leder (og dermed et target)
        if(leader != null) {
            super.moveToX(leader.target); 
        } else if(o != null && leader == null) { // bliver leder
            for(Wolf wolf : den.getWolves()) { // fortæller alle ulve hvem der er leder
                wolf.setLeader(this); 
                isLeader = true; 
                wolf.setTarget(o); 
            }
        } else { // hvis den ikke finder et target
            super.moveRandomly(); 
        }
    }

    public void attack() {
        if(isLeader) {
            int wolf_amount = 0; 
            for(Wolf wolf : den.getWolves()) { // fortæller alle ulve hvem der er leder
                // + hvis de er ved location af target
                wolf_amount++; 
            }
            attack_damage *= wolf_amount; 
            
            super.attack(); 
        } 
    }

    @Override 
    protected void reproduce() {
        // 1. leder efter artsfælle inden for udvidet radius
        if(mate == null) {
            mate = world.getTile(searchSurroundingTiles(this, radius+2)); 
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
            den.enter(this); den.enter(w_mate); 
            Location l = getRandomEmptySurroundingTile(); 
            if(l != null) {
                Wolf baby = new Wolf(); 
                den.addWolf(baby); 
                world.setTile(l, baby);
            }
            energy += 20; 

            // nedenstående burde være noget i stil med: this.sleep(3); w_mate.sleep(3); 
            // så man kan se, at de går ind og ud af hulen. 
            den.exit(this); den.exit(w_mate); 

            objective = null; // målet er opnået 
        }
    }

    public void setTarget(Object t) {
        super.target = t;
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