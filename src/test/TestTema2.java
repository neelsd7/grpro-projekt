package test;
import java.awt.Color;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.ArrayList;

import itumulator.executable.DisplayInformation;
import itumulator.executable.Program;
import itumulator.world.Location;
import itumulator.world.World;
import setup.ElementPlacer;
import setup.Input;
import setup.InputReader;


import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;

import elements.Carcass;
import elements.animals.Bear;
import elements.animals.Bee;
import elements.animals.Rabbit;
import elements.animals.Wolf;
import elements.habitats.Beehive;
import elements.habitats.Burrow;
import elements.habitats.Habitat;
import elements.habitats.WolfDen;
import elements.vegetation.Bush;
import elements.vegetation.Grass;

/*
----------------Ulve----------------
- K2-1a. Ulve kan placeres på kortet når input filerne beskriver dette.
- K2-1b. Ulve kan dø, hvilket resulterer I at de fjernes fra verdenen.
- K2-1c. Ulve jager andre dyr og spiser dem for at opnå energi.
- K2-2a. Ulve er et flokdyr. De søger konstant mod andre ulve i flokken. Når inputfilen
beskriver (på en enkelt linje) at der skal placeres flere ulve, bør disse automatisk være
i samme flok. 
- K2-3a. Ulve og deres flok, tilhører en ulvehule, det er også her de formerer sig. Ulve
’bygger’ selv deres huler. Møder en ulv en ulv fra en anden flok, kæmper de mod
hinanden.

----------------Bjørne----------------
- K2-4a. Bjørne kan placeres på kortet når input filerne beskriver dette.
- K2-4b. Bjørne jager3
ligesom ulve, og spiser også alt.
- K2-5a. Bjørnen er meget territoriel, og har som udgangspunkt ikke et bestemt sted den
’bor’. Den knytter sig derimod til et bestemt område og bevæger sig sjældent ud herfra.
Dette territories centrum bestemmes ud fra bjørnens startplacering på kortet. 
- K2-6a. Dertil spiser bjørne også bær fra buske (såsom blåbær og hindbær) når de gror
i området. Bær er en god ekstra form for næring for bjørnen (om end det ikke giver
samme mængde energi som når de spiser kød), men som det er med buske går der tid
før bær gror tilbage. */


public class TestTema2 {

    @Test 
    public void k2_5a_BearsAreTerritorial() {
        Program p = createEmptyProgram();
        World world = p.getWorld();

        Bear bear = new Bear(1,1);

        Random r = new Random();
        int size = world.getSize();

        Location l = new Location(1,1);
        world.setTile(l, bear);

        

        for (int i = 0; i < bear.getMaxAge(); i++) {
            p.simulate();
            // world.getSurroundingTiles(l, radius) er området bjørnen burde være 
            assertTrue(world.getSurroundingTiles(l, bear.getRadius()).contains(world.getLocation(bear))); 
        }
        
        assertTrue(world.contains(bear));

        

    }

    @Test 
    public void k2_1b_WolvesDie() {
        Program p = createEmptyProgram();
        World world = p.getWorld();
        
        Wolf w1 = new Wolf();
        int max_age = w1.getMaxAge(); 
        world.setTile(new Location(1,1), w1);  

        for(int i = 0; i < max_age + 10; i++) {
            p.simulate(); 
        }
        Map<Object, Location> map = world.getEntities(); 
        int Wolf = count(map.keySet(), Wolf.class); 
        assertTrue(Wolf == 0); 
        assertTrue(w1.getAge() == max_age + 1); 
       
    }

    @Test 
    public void DoseBearsDie(){
        Program p = createEmptyProgram();
        World world = p.getWorld();
        
        Bear b1 = new Bear();
        int max_age = b1.getMaxAge(); 
        world.setTile(new Location(1,1), b1);  

        for(int i = 0; i < max_age + 10; i++) {
            p.simulate(); 
        }
        Map<Object, Location> map = world.getEntities(); 
        int Bear = count(map.keySet(), Bear.class); 
        assertTrue(Bear == 0); 
        assertTrue(b1.getAge() == max_age + 1); 
    }

    @Test 
    public void doesWolfReproduce() {
        Program p = createEmptyProgram();
        World world = p.getWorld();

        Wolf w1= new Wolf();
        Wolf w2 = new Wolf();

        Location l1 = new Location(1,1);
        Location l2 = new Location(2,2);

        world.setTile(l1, w1);
        world.setTile(l2, w2);

        for (int i = 0; i < 200; i++) {
            p.simulate();
        }
        
        Map<Object, Location> map = world.getEntities(); 
        int Wolf = count(map.keySet(), Wolf.class); 
        assertTrue(Wolf > 2); 
    }

    @Test 
    public void k2_6a_BearsEatBerries() {
        Program p = createEmptyProgram();
        World world = p.getWorld();

        Bear bear = new Bear(1,1);
        Bush bush = new Bush();

        Random r = new Random();
        int size = world.getSize();

        Location l = new Location(r.nextInt(size-1), r.nextInt(size-1));
        world.setTile(l, bear);
        world.setTile(l, bush);

        for (int i = 0; i < 10; i++) {
            p.simulate();
        }

        assertFalse(world.contains(bush));
    }

    @Test 
    public void k2_2a_WolvesArePackAnimals() {
        Program p = createEmptyProgram();
        World world = p.getWorld();

        Wolf wolf1 = new Wolf();
        Wolf wolf2 = new Wolf();

        List<Wolf> wolves = new ArrayList<>();
        wolves.add(wolf1);
        wolves.add(wolf2);

        WolfDen wd = new WolfDen(wolves);
        wolves = wd.getWolves();

        for (int i = 0; i < 10; i++) {
            p.simulate();
        }

        assertTrue(wolves.size() > 1);



    }

    @Test
    public void k2_3a_WolvesHaveDens() {

        Wolf wolf = new Wolf();
        List<Wolf> pack = new ArrayList<>();
        pack.add(wolf);
        WolfDen den = new WolfDen(pack);

        // ulven hører til hulen
        assertEquals(den, wolf.getHabitat());
        // hulen kender ulven
        assertTrue(den.getWolves().contains(wolf));
    }

    @Test 
    public void k2_1a_WolvesCanBePlacedOnTheMap() {
        Program p = createEmptyProgram();
        World world = p.getWorld();

        Wolf wolf = new Wolf();
        Location l = new Location(1,1);
        world.setTile(l, wolf);

        assertTrue(world.contains(wolf));
       
    }

   @Test 
   public void k2_1c_WolvesHuntAndEatOtherAnimals() {
        Program p = createEmptyProgram();
        World world = p.getWorld();

        Wolf wolf1 = new Wolf();
        Wolf wolf2 = new Wolf();
        Wolf wolf3 = new Wolf();
        Rabbit rabbit = new Rabbit();

       
        List<Wolf> pack = new ArrayList<>();
        pack.add(wolf1); pack.add(wolf2); pack.add(wolf3);
        new WolfDen(pack);

        
        world.setTile(new Location(0,0), rabbit);
        world.setTile(new Location(1,0), wolf1);
        world.setTile(new Location(0,1), wolf2);
        world.setTile(new Location(1,1), wolf3);

        for (int i = 0; i < 200; i++) {
            p.simulate();
        }

        // kaninen er blevet dræbt og fjernet fra verden
        assertFalse(world.contains(rabbit));
    }
    @Test 
   public void k2_1c_BearsHuntAndEatRabbit() {
        Program p = createEmptyProgram();
        World world = p.getWorld();

        Bear bear1 = new Bear();
        Bear bear2 = new Bear();
        Bear bear3= new Bear();
        Rabbit rabbit = new Rabbit();

        world.setTile(new Location(0,0), rabbit);
        world.setTile(new Location(1,0), bear1);
        world.setTile(new Location(0,1), bear2);
        world.setTile(new Location(1,1), bear3);

        for (int i = 0; i < 200; i++) {
            p.simulate();
        }

        // kaninen er blevet dræbt og fjernet fra verden
        assertFalse(world.contains(rabbit));
    }
     @Test 
   public void k2_1c_BearsHuntAndEatWolf() {
        Program p = createEmptyProgram();
        World world = p.getWorld();

        Bear bear1 = new Bear();
        Bear bear2 = new Bear();
        Bear bear3= new Bear();
        Wolf wolf = new Wolf();

        world.setTile(new Location(0,0), wolf);
        world.setTile(new Location(1,0), bear1);
        world.setTile(new Location(0,1), bear2);
        world.setTile(new Location(1,1), bear3);

        for (int i = 0; i < 200; i++) {
            p.simulate();
        }

        // kaninen er blevet dræbt og fjernet fra verden
        assertFalse(world.contains(wolf));
    }

    @Test 
   public void k2_1c_BearsHuntAndEatBush() {
        Program p = createEmptyProgram();
        World world = p.getWorld();

        Bear bear1 = new Bear();
        Bear bear2 = new Bear();
        Bear bear3= new Bear();
        Bush bush = new Bush();

        world.setTile(new Location(0,0), bush);
        world.setTile(new Location(1,0), bear1);
        world.setTile(new Location(0,1), bear2);
        world.setTile(new Location(1,1), bear3);

        for (int i = 0; i < 200; i++) {
            p.simulate();
        }

        // kaninen er blevet dræbt og fjernet fra verden
        assertFalse(world.contains(bush));
    }
 @Test 
   public void k2_1c_BearsHuntAndEatGrass() {
        Program p = createEmptyProgram();
        World world = p.getWorld();

        Bear bear1 = new Bear();
        Bear bear2 = new Bear();
        Bear bear3= new Bear();
        Grass grass = new Grass();

        world.setTile(new Location(0,0), grass);
        world.setTile(new Location(1,0), bear1);
        world.setTile(new Location(0,1), bear2);
        world.setTile(new Location(1,1), bear3);

        for (int i = 0; i < 200; i++) {
            p.simulate();
        }

        // kaninen er blevet dræbt og fjernet fra verden
        assertFalse(world.contains(grass));
    }

     @Test 
   public void k2_1c_BearsHuntAndEatCarcass() {
        Program p = createEmptyProgram();
        World world = p.getWorld();

        Bear bear1 = new Bear();
        Bear bear2 = new Bear();
        Bear bear3= new Bear();
        Carcass carcass = new Carcass();

        world.setTile(new Location(0,0), carcass);
        world.setTile(new Location(1,0), bear1);
        world.setTile(new Location(0,1), bear2);
        world.setTile(new Location(1,1), bear3);

        for (int i = 0; i < 200; i++) {
            p.simulate();
        }

        // kaninen er blevet dræbt og fjernet fra verden
        assertFalse(world.contains(carcass));
    }
    
    @Test 
    public void k2_4a_BearsCanBePlacedOnTheMap() {
        Program p = createEmptyProgram();
        World world = p.getWorld();

        Bear bear = new Bear(1,1);
        Location l = new Location(1,1);
        world.setTile(l, bear);

        assertTrue(world.contains(bear));
      
    }


    /* hjælpemetoder */
    public int count(Set<Object> keys, Class<?> cl) {
        int counted = 0; 
        for(Object o : keys) {
            if(o.getClass().equals(cl)) {
                counted ++; 
            }
        }
        return counted; 
    }

    public Program createEmptyProgram() {
        Program p = new Program(10, 800, 0);
        displayInformationSetup(p); 
        return p; 
    }

    public Program createProgramFromFile(File file) {
        int size; int display_size = 800; int delay = 0; 
        List<Input> input; InputReader ir; 
        try {
            ir = new InputReader(file); 
            size = ir.getSize(); 
            input = ir.getInput(); 
        } catch (FileNotFoundException e) {
            size = 0; input = null; 
            System.out.println("Fejl i file i Main.java. Lukker program. " + e.getMessage()); 
            System.exit(0); 
        }
        Program p = new Program(size, display_size, delay);
        World world = p.getWorld();       
        new ElementPlacer(world, input); // <--- vigtig for testen
        
        displayInformationSetup(p); 

        return p; 
    }

    private static void displayInformationSetup(Program p) {
        // statiske displays
        DisplayInformation burrow = new DisplayInformation(Color.black, "hole-small", true); 
        DisplayInformation grass = new DisplayInformation(Color.green, "grass", true); 
        DisplayInformation wolfden = new DisplayInformation(Color.green, "hole", true);
        DisplayInformation beehive = new DisplayInformation(Color.yellow, "ground-hive", false);
        DisplayInformation bush = new DisplayInformation(Color.green, "bush", true);

        // dynamiske displays 
        DisplayInformation rabbit = new Rabbit().getInformation();
        DisplayInformation bear = new Bear(1,1).getInformation();
        DisplayInformation wolf = new Wolf().getInformation();
        DisplayInformation carcass = new Carcass().getInformation();
        DisplayInformation bee = new Bee().getInformation();
        
        p.setDisplayInformation(Burrow.class, burrow);
        p.setDisplayInformation(Grass.class, grass);
        p.setDisplayInformation(Bee.class, bee);
        p.setDisplayInformation(Beehive.class, beehive);
        p.setDisplayInformation(Rabbit.class, rabbit);
        p.setDisplayInformation(Bear.class, bear);
        p.setDisplayInformation(Bush.class, bush);
        p.setDisplayInformation(Wolf.class, wolf);
        p.setDisplayInformation(WolfDen.class, wolfden);
        p.setDisplayInformation(Carcass.class, carcass);
    }
    
}
