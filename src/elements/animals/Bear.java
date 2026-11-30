package elements.animals;
 
import java.awt.Color;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.Random;

import elements.habitats.Burrow;
import elements.vegetation.Berry;
import elements.vegetation.Grass;
import itumulator.executable.DisplayInformation;
import itumulator.world.World;
import itumulator.world.Location;
 
/*
K2-4a. Bjørne kan placeres på kortet når input filerne beskriver dette.
K2-4b. Bjørne jager3 ligesom ulve, og spiser også alt.
K2-5a. Bjørnen er meget territoriel, og har som udgangspunkt ikke et bestemt sted den
’bor’. Den knytter sig derimod til et bestemt område og bevæger sig sjældent ud herfra.
Dette territories centrum bestemmes ud fra bjørnens startplacering på kortet.
*/
 
public class Bear extends Hunter  {

    public Bear() {
        Set<String> food = new HashSet<>(); 
        food.add("grass"); food.add("berry"); food.add("rabbit"); food.add("wolf"); food.add("carcass"); 
        super(400, 60, food, 100); 
    }

    @Override    
    public void act(World world) {
        super.act(world); 
//        if (energy <= 0 || age >= maxAge) { die()

        /*while (tick == 1) {
            Loc = world.getLocation(this);
            break;
        }

        if (!eatAnimals(world)) {
            hunt(world);
            Territory(world);
            //Energy(world);
        }*/
    }

    //Hvis bjørne spiser græs får de 5 energy & hvis de spiser bær, så får de 15 energy
    protected void eat(World world) {
        Location currenLocation = world.getLocation(this);
        Object object = world.getNonBlocking(currenLocation);
        if (isTileEatable(world) && world.getNonBlocking(currenLocation) instanceof Grass) {
                world.delete(object);
                energy = energy + 5;
            } else if (isTileEatable(world)) {
                world.delete(object);
                energy = energy + 15;
            }

        }


    //Vurderer hvorvidt bjørnen står på vegetation der kan spises
    private boolean isTileEatable(World world) {
        Location currentLocation = world.getLocation(this);
        Set<Location> surroundingTiles = world.getSurroundingTiles(currentLocation);
            if((world.getNonBlocking(currentLocation) instanceof Grass || world.getNonBlocking(currentLocation) instanceof Berry) && !(world.getNonBlocking(currentLocation) instanceof Burrow )){ 
                return true;
            } else return false;
    }

    private void Territory(World world) {
        Set<Location> locations = world.getSurroundingTiles(world.getLocation(this), 2);
        List<Location> list = new ArrayList<>(locations);
        Random r = new Random();
        int rnd_number = r.nextInt(list.size());
        Location l = list.get(rnd_number);
        world.move(this,l);
    }


    // K2-4a: hvordan bjørnen vises på kortet
    @Override
    public DisplayInformation getInformation() {
        if (age < 292) {
            return new DisplayInformation(Color.white, "bear-small", false);
        } else {
            return new DisplayInformation(Color.white, "bear", false);
        }
    }
}