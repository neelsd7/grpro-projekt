package elements.habitats;

import java.util.*;

import elements.Honey;
import elements.animals.Bee;
import elements.animals.Wolf;
import itumulator.world.Location;
import itumulator.world.World;

/*
    Beehive generelle funktionaliteter
    1. Bierne skal komme hertil for at få pollen
    2. Bierne formerer sig herinde

    ---- Der skal tilføjes Honey som mad til bjørnen ----
     */

public class Beehive extends Habitat {
    private List<Bee> bees;
    private int amount;

    public Beehive(List<Bee> bees) {
        super();
        this.bees = bees;

        for (Bee bee : bees) {
            bee.setHabitat(this);
        }
    }

    //Placerer honning hvis størrelsen på bikuben er over 2
    public void PlaceHoney(World world) {
        Set<Location> locations = world.getEmptySurroundingTiles(world.getLocation(this));
        if (AmountOfPollen(world) > 3) {
            for (Location location : locations) {

                if (world.isTileEmpty(location)) {
                    world.setTile(location, new Honey());
                    break;
                }
            }
        }
    }

    protected int AmountOfPollen(World world) {
        int amount = 0;
        for (Bee bee : bees) {
            if (bee.HasBeenOnFlowerBush(world) == true) {
                amount++;
            }
        }
        return amount;
    }


    public List<Bee> getBees() {
        return bees;
    }

    public void addBee(Bee bee) {
        bees.add(bee);
    }

    public boolean removeBee(Bee bee) {
        if (!this.bees.contains(bee)) {
            return false;
        }
        this.bees.remove(bee);
        return true;
    }
    
}
