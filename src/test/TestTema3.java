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
----------- Ådsler -----------
- K3-1a. Opret ådsler, som placeres på kortet når input filerne beskriver dette.
- K3-1b. Når dyr dør nu, skal de efterlade et ådsel. Ådsler kan spises ligesom dyr kunne tidligere, dog afhænger mængden af ’kød’ af hvor stort dyret der døde er.
Således spises dyr ikke direkte længere når det slås ihjel, i stedet spises ådslet.
Alle dyr som er kødædende spiser ådsler.

- K3-1c. Ådsler bliver dårligere med tiden og nedbrydes helt – selvom det ikke er spist op (altså forsvinder det)! 
Det forsvinder naturligvis også hvis det hele er spist.

----------- Svampe -----------
- K3-2a. Udover at ådsler nedbrydes, så hjælper svampene til. 
Således kan der opstå svampe I et ådsel. Dette kan ikke ses på selve kortet, men svampen lever I selve ådslet.
Når ådslet er nedbrudt (og forsvinder), kan den ses som en svamp placeret på kortet, der hvor ådslet lå.
For at læse inputfilerne skal du sikre dig, at et ådsel kan indlæses med svamp.

- K3-2b. Svampe kan kun overleve, hvis der er andre ådsler den kan sprede sig til i nærheden. 
Er dette ikke tilfældet, vil svampen også dø efter lidt tid. 
Desto større ådslet er, desto længere vil svampen leve efter ådslet er væk. 
Da svampen kan udsende sporer, kan den række lidt længere end kun de omkringliggende pladser.
*/

public class TestTema3 {

    @Test 
    public void CheckToSeeIfCarcassSpawnsFromInputFiles() { //K3-1a
        File file = new File("resources/input/t3-1a.txt");
        Program p = createProgramFromFile(file);
        World world = p.getWorld();


        for (int i = 0; i < 10; i++) {
            p.simulate();
        }

        Map<Object, Location> map = world.getEntities();
        int NewCarcassAmount = count(map.keySet(), Carcass.class);

        assertTrue(NewCarcassAmount >= 2 && NewCarcassAmount <= 5);
    }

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
    public void CheckToSeeIfAnimalsDropsACarcassUponDeath() { //K3-1b
        Program p = createEmptyProgram();
        World world = p.getWorld();

        Wolf w = new Wolf();

        Random r = new Random();
        int size = world.getSize();
        Location l = new Location(1,1);
        world.setTile(l, w);

        //Testen kører til ulven har nået sin MaxAge
        for (int i = 0; i < 305; i++) {
            p.simulate();
        }
        
        Map<Object, Location> map = world.getEntities();
        int NewCarcass = count(map.keySet(), Carcass.class);

        assertTrue(NewCarcass == 1);
    }

    @Test 
    public void CheckToSeeIfCarcassDecomposes() { //K3-1c
        Program p = createEmptyProgram();
        World world = p.getWorld();

        Carcass c = new Carcass(40);

        Random r = new Random();
        int size = world.getSize();

        Location l = new Location(1,1);
        world.setTile(l, c);

        int amount = 0;

        for (int i = 0; i < 50; i++) {
            p.simulate();

            if (world.contains(c)) {
            amount++;
            }
        }
        
        Map<Object, Location> map = world.getEntities();
        int NewCarcass = count(map.keySet(), Carcass.class);

        assertTrue(amount > NewCarcass);

    }

    @Test
    public void CheckToSeeIfFungiSpreads() { // K3-2b
        Program p = new Program(3, 800, 0);
        World world = p.getWorld();

        Carcass cf = new Carcass(true, 40);
        Carcass c = new Carcass(40);

        Location l = new Location(0,0);
        world.setTile(l, cf);

        int amount = 0;
        for (int i = 0; i < 30; i++){
            p.simulate();
            if (i == 5) 
                world.setTile(new Location(1,1), c);
        }
        /*Tjekker lokationen uden carcass med fungi, hvorvidt der står en svamp på dens plads,
         efter det er rådnet væk */
        assertTrue(world.getNonBlocking(new Location(1,1)) instanceof Fungi);
    }

    @Test 
    public void CheckToSeeIfCarcassWithFungiDecomposesFaster() { //K3-2a
        Program p = new Program(3, 800, 0);
        World world = p.getWorld();

        Carcass cf = new Carcass(true, 40);
        Carcass c = new Carcass(40);

        Location l = new Location(0,0);
        Location lo = new Location(1, 1);

        world.setTile(l, cf);
        world.setTile(lo, c);

        for (int i = 0; i < 20; i++){
            p.simulate();
        }

        Map<Object, Location> map = world.getEntities();
        int AmountOfCarcass = count(map.keySet(), Carcass.class);

        assertTrue(AmountOfCarcass == 1);


    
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
        DisplayInformation fungi = new Fungi(1).getInformation();
        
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
