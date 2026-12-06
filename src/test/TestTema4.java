package test;
import java.awt.Color;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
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
import elements.vegetation.Grass;

/*
- K4-1. Vælg et valgfrit ”dyr” og implementer dets karakteristika og adfærd i
økosystemet. Dyret skal have mindst et unikt adfærd. Et dyr kan også være et fiktivt dyr (så længe du beskriver dette).
---^ Vi har valgt at implementere en bi ^---

- K4-2. Dyret skal kunne interagere med eksisterende elementer i økosystemet, herunder ådsler, planter og andre dyr.
---^ Bien kommer til at have indflydelse på buske, bjørne og alle andre dyr som træder på bien bikube ^---

- K4-3. Simuler dyrets livscyklus, herunder fødsel, vækst, reproduktion og død.
- K4-4. Implementer dyrets fødekæde og prædator-bytte forhold.
- K4-5. Dyrets tilstedeværelse og adfærd skal kunne påvirke økosystemets balance og dynamik. */


public class TestTema4 {

    List<Bee> bees;

    @Test 
    public void CheckToSeeIfBeeSpawns() {
        Program p = createEmptyProgram();
        World world = p.getWorld();

        Bee b = new Bee();

        Random r = new Random();
        int size = world.getSize();

        Location l = new Location(1,1);
        world.setTile(l, b);

        

        for (int i = 0; i < 2; i++) {
            p.simulate();
        }
        
        assertTrue(world.contains(b));
    }

    @Test public void CheckToSeeIfBeehiveSpawns() {
        Program p = createEmptyProgram();
        World world = p.getWorld();

        Bee b = new Bee();
        bees = new ArrayList<>();
        bees.add(b);
        Beehive bh = new Beehive(bees);

        Random r = new Random();
        int size = world.getSize();
        Location l = new Location(r.nextInt(size-1), r.nextInt(size-1));

        world.setTile(l, bh);
        world.setTile(l, b);

        

        for (int i = 0; i < 50; i++) {
            p.simulate();
        }
        
        assertTrue(world.contains(bh));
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
        
        p.setDisplayInformation(Burrow.class, burrow);
        p.setDisplayInformation(Grass.class, grass);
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
