package elements.animals;
 
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.Random;

import elements.Carcass;
import elements.vegetation.Bush;
import elements.vegetation.Grass;
import itumulator.executable.DisplayInformation;
import itumulator.world.Location;

/*
K2-4a. Bjørne kan placeres på kortet når input filerne beskriver dette.
K2-4b. Bjørne jager3 ligesom ulve, og spiser også alt.
K2-5a. Bjørnen er meget territoriel, og har som udgangspunkt ikke et bestemt sted den
’bor’. Den knytter sig derimod til et bestemt område og bevæger sig sjældent ud herfra.
Dette territories centrum bestemmes ud fra bjørnens startplacering på kortet.
*/
 
public class Bear extends Hunter  {
    private Location start_location;

    public Bear(int x, int y) {
        List<Class<?>> food = new ArrayList<>(); 
        food.add(Carcass.class); food.add(Rabbit.class); food.add(Bush.class); food.add(Grass.class); food.add(Wolf.class); // evt. honning
        
        super(false, 400, food, 5, Integer.MAX_VALUE, 50);

        start_location = new Location(x,y); 
    }

    public Bear() {
        List<Class<?>> food = new ArrayList<>(); 
        food.add(Carcass.class); food.add(Rabbit.class); food.add(Bush.class); food.add(Grass.class); food.add(Wolf.class); // evt. honning
        
        super(false, 400, food, 5, Integer.MAX_VALUE, 50);

    }

    @Override 
    protected String findObjective() {
        Location l = world.getLocation(this); 
        if(!world.getSurroundingTiles(l, radius).contains(l)) {
            return "move_to_territory"; 
        }
        return super.findObjective(); 
    }

    @Override 
    protected void live() {
        if(objective.equals("move_to_territory") && moveToX(start_location)) {
            resetObjective(); 
        }
    }

    public void setLocation(int x, int y) {
        start_location = new Location(x,y); 
    }

    // K2-4a: hvordan bjørnen vises på kortet
    @Override
    public DisplayInformation getInformation() {
        if (age < MAX_AGE/5) {
            return new DisplayInformation(Color.white, "bear-small", false);
        } else {
            return new DisplayInformation(Color.white, "bear", false);
        }
    }
}