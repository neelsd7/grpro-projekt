package elements.habitats;

import java.util.*;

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
    private int honey_amount;

    public Beehive(List<Bee> bees) {
        super();
        this.bees = bees;

        for (Bee bee : bees) {
            bee.setHabitat(this);
        }
    }


    public void addHoney() {
        honey_amount ++; 
    }

    public List<Bee> getBees() {
        return bees;
    }

    public void addBee(Bee bee) {
        bees.add(bee);
    }

    public void setTile(Bee bee) {
        world.setTile(world.getLocation(this), bee);
    }

    public boolean removeBee(Bee bee) {
        if (!this.bees.contains(bee)) {
            return false;
        }
        this.bees.remove(bee);
        return true;
    }
    
}
