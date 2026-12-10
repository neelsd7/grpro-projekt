package setup;

import elements.animals.Bee;
import elements.animals.Wolf;
import elements.habitats.Beehive;
import elements.habitats.WolfDen;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Random;

import itumulator.world.Location;
import itumulator.world.NonBlocking;
import itumulator.world.World;



public class ElementPlacer {
    private World world; 
    private int size; 
    private Random r; 

    public ElementPlacer (World world, List<Input> elements) {
        this.world = world; 
        size = world.getSize(); 
        r = new Random(); 

        elements = priority(elements); 

        // placerer alle elementerne beskrevet i input-filen i verden 
        for(Input element : elements) {
            if(element.getType().equals("wolf")) {
                placeWolves(element); 
            } else if (element.getType().equals("bee")) {
                placeBees(element); 
            } else if (element.hasCoordinates() || element.getType().equals("bear")) {
                placeAtCoordinates(element); 
            } else {
                placeRandomly(element); 
            }
        }
    }

    // placerer en række elementer på tilfældige pladser 
    private void placeRandomly(Input element) {
        int amount = element.getAmount();
        r = new Random(); 

        for(int i = 0; i < amount; i++) {
            Object object = element.createObject();                
            Location l = new Location(r.nextInt(size), r.nextInt(size)); 

            // finder gyldig tile
            while(object instanceof NonBlocking && world.containsNonBlocking(l) || !(object instanceof NonBlocking) && !(world.isTileEmpty(l))) {
                l = new Location(r.nextInt(size), r.nextInt(size)); 
            }
            world.setTile(l, object); 
        }
    }

    // placerer et enkelt element på en bestemt plads (bjørn)
    private void placeAtCoordinates(Input element) {
        Object object = element.createObject(); 
        Location l = element.getCoordinates() == null ? new Location(r.nextInt(size), r.nextInt(size)) : new Location (element.getCoordinates()[0], element.getCoordinates()[1]); 
        world.setTile(l, object); 
    }

    // placerer en flok ulve 
    private void placeWolves(Input element) {
        int amount = element.getAmount();

        // opretter alle wolf objekter i flokken og samler i en list
        List<Wolf> pack = new ArrayList<>(); 
        for(int i = 0; i < amount; i++) {
            pack.add(new Wolf()); 
        }

        // 1. placer WolfDen -- tilfældigt men med betingelser
        WolfDen wd = new WolfDen(pack); // skal være WolfDen(pack)
        r = new Random(); 
        Location l = new Location(r.nextInt(size), r.nextInt(size)); 
        world.setCurrentLocation(l);

        // pladsen er optager || ikke nok frie pladser til alle ulve || anden flok for tæt på
        while(!(world.isTileEmpty(l)) || amount > world.getEmptySurroundingTiles().size() || packNearby() ) {
            l = new Location(r.nextInt(size), r.nextInt(size));  
            world.setCurrentLocation(l);
        }
        world.setTile(l, wd); 

        // 2. placer alle ulve i flokken i nabotiles til deres WolfDen
        List<Location> neighbors = new LinkedList<>(world.getEmptySurroundingTiles()); 
        for(Wolf wolf : pack) {
            world.setTile(neighbors.removeFirst(), wolf); 
        }
    }
    
    private void placeBees(Input element) {
        int amount = element.getAmount();

        // opretter alle wolf objekter i flokken og samler i en list
        List<Bee> bees = new ArrayList<>(); 
        for(int i = 0; i < amount; i++) {
            bees.add(new Bee()); 
        }

        // 1. placer WolfDen -- tilfældigt men med betingelser
        Beehive bh = new Beehive(bees); // skal være WolfDen(pack)
        r = new Random(); 
        Location l = new Location(r.nextInt(size), r.nextInt(size)); 
        world.setCurrentLocation(l);

        // pladsen er optager || ikke nok frie pladser til alle ulve || anden flok for tæt på
        while(!(world.isTileEmpty(l)) || amount > world.getEmptySurroundingTiles().size() || packNearby() ) {
            l = new Location(r.nextInt(size), r.nextInt(size));  
            world.setCurrentLocation(l);
        }
        world.setTile(l, bh); 

        // 2. placer alle ulve i flokken i nabotiles til deres WolfDen
        List<Location> neighbors = new LinkedList<>(world.getEmptySurroundingTiles()); 
        for(Bee bee : bees) {
            world.setTile(neighbors.removeFirst(), bee); 
        }
    }

    private boolean packNearby() {
        // der må ikke være en ulveflok i nærheden (radius 2)
        for(Location l : world.getSurroundingTiles(2)) {
            if(world.getTile(l) instanceof Wolf) {
                return true; 
            }
        }
        return false; 
    }

    /*
    ElementPlacer skal tage prioritere visse elementer for at undgå IllegalArgumentException fra World: 
        1. elementer med bestemte koordinater
        2. pladskrævende elementer (ulve, da de skal have en den)
        3. sæt til sidst de tilfældige elementer

    brug public boolean randomPlacement() fra Input
    */
    private List<Input> priority(List<Input> elements) {
        List<Input> p1 = new ArrayList<>(); 
        List<Input> p2 = new ArrayList<>(); 
        List<Input> p3 = new ArrayList<>(); 

        for(Input element : elements) {
            if(element.hasCoordinates() || element.getType().equals("bear")) {
                p1.add(element); 
            } else if (element.isWolf() || element.getType().equals("bee")) {
                p2.add(element); 
            } else {
                p3.add(element); 
            }
        }

        elements = new ArrayList<>(); 
        for(Input p : p1) {
            elements.add(p); 
        }
        for(Input p : p2) {
            elements.add(p); 
        }
        for(Input p : p3) {
            elements.add(p); 
        }
        return elements; 
    }
}
