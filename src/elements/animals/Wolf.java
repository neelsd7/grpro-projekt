package elements.animals;
 
import java.awt.Color;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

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
    public Wolf() {
        Set<String> food = new HashSet<>(); 
        food.add("grass"); food.add("berry"); food.add("rabbit"); food.add("wolf"); food.add("carcass"); 
        super(400, 60, food, 70); 
    }
 
    @Override
    public void act(World world) {
        super.act(world); 

        // K2-1c: står der en kanin ved siden af, spiser ulven den. Ellers går den videre
        if (!eatAnimals(world)) {
            hunt(world);
        }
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