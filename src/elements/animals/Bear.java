package elements.animals;
 
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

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
    public Bear(int x, int y) {
        List<Class<?>> food = new ArrayList<>(); 
        food.add(Carcass.class); food.add(Rabbit.class); food.add(Bush.class); food.add(Grass.class); food.add(Wolf.class); // evt. honning
        
        super(false, 400, food, 5, Integer.MAX_VALUE, 50);
    }

    public Bear() { // til test 
        List<Class<?>> food = new ArrayList<>(); 
        food.add(Carcass.class); food.add(Rabbit.class); food.add(Bush.class); food.add(Grass.class); food.add(Wolf.class); // evt. honning
        
        super(false, 400, food, 5, Integer.MAX_VALUE, 50);

    }

    @Override 
    protected String findObjective() {
        Location l = world.getLocation(this); 
        if(!l.equals(start_location) && !world.getSurroundingTiles(l, radius).contains(start_location)) {
            return "move_to_territory"; 
        }
        return super.findObjective(); 
    }

    @Override 
    protected void live() {
        System.out.println(objective); 
        if(objective.equals("move_to_territory") && moveToX(start_location)) {
            resetObjective(); 
        }
        super.live(); 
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