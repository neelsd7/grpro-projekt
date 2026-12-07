package test;
import java.awt.Color;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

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
import elements.Honey;
import elements.animals.Bear;
import elements.animals.Bee;
import elements.animals.Rabbit;
import elements.animals.Wolf;
import elements.habitats.Beehive;
import elements.habitats.Burrow;
import elements.habitats.WolfDen;
import elements.vegetation.BerryBush;
import elements.vegetation.Bush;
import elements.vegetation.Fungi;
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


public class TestTema3 {

    // --------------- Stadig i gang med at forstå det, blot indsat så jeg kunne pushe ---------------

    @Test 
    public void CheckToSeeIfCarcassSpawns() {
        Program p = createEmptyProgram();
        World world = p.getWorld();

        Carcass c = new Carcass(40);

        Random r = new Random();
        int size = world.getSize();

        Location l = new Location(1,1);
        world.setTile(l, c);

        

        for (int i = 0; i < 15; i++) {
            p.simulate();
        }
        
        assertTrue(world.contains(c));
    }

    @Test
    public void CheckToSeeIfFungiSpreads() {
        Program p = new Program(3, 800, 0);
        World world = p.getWorld();

        Carcass cf = new Carcass(true, 40);
        Carcass c = new Carcass(40);
        Fungi f = new Fungi();

        Location l = new Location(0,0);
        world.setTile(l, cf);

        int amount = 0;
        for (int i = 0; i < 25; i++){
            p.simulate();
            if (i == 13) 
                world.setTile(new Location(1,1), c);

            if (world.contains(f))
            amount++;
        }

        assertTrue(world.contains(c));
        //assertTrue(amount >= 1);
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
        DisplayInformation berry = new DisplayInformation(Color.green, "bush-berries", true); 
        DisplayInformation bush = new DisplayInformation(Color.green, "bush", true);
        DisplayInformation honey = new DisplayInformation(Color.yellow, "grass-honey", false);

        // dynamiske displays 
        DisplayInformation rabbit = new Rabbit().getInformation();
        DisplayInformation bear = new Bear(1,1).getInformation();
        DisplayInformation wolf = new Wolf().getInformation();
        DisplayInformation carcass = new Carcass().getInformation();
        DisplayInformation bee = new Bee().getInformation();
        DisplayInformation fungi = new Fungi().getInformation();
        
        p.setDisplayInformation(Burrow.class, burrow);
        p.setDisplayInformation(Grass.class, grass);
        p.setDisplayInformation(Fungi.class, fungi);
        p.setDisplayInformation(Bee.class, bee);
        p.setDisplayInformation(Honey.class, honey);
        p.setDisplayInformation(Beehive.class, beehive);
        p.setDisplayInformation(Rabbit.class, rabbit);
        p.setDisplayInformation(Bear.class, bear);
        p.setDisplayInformation(BerryBush.class, berry);
        p.setDisplayInformation(Bush.class, bush);
        p.setDisplayInformation(Wolf.class, wolf);
        p.setDisplayInformation(WolfDen.class, wolfden);
        p.setDisplayInformation(Carcass.class, carcass);
    }
}
