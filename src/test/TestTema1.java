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

import elements.animals.Bear;
import elements.animals.Rabbit;
import elements.animals.Wolf;
import elements.habitats.Burrow;
import elements.habitats.WolfDen;
import elements.vegetation.Berry;
import elements.vegetation.Grass;

/*
Græs
- K1-1a. Græs kan blive plantet når input filerne beskriver dette. Græs skal blot tilfældigt
placeres.
- K1-1b. Græs kan sprede sig.
- k1-1c. Dyr kan stå på græs uden der sker noget med græsset (Her kan interfacet
NonBlocking udnyttes).

Kaniner
- K1-2a. Kaniner kan placeres på kortet når input filerne beskriver dette. Kaniner skal
blot tilfældigt placeres.
- k1-2b. Kaniner kan dø, hvilket resulterer I at de fjernes fra verdenen.
- K1-2c. Kaniner lever af græs som de spiser i løbet af dagen, uden mad dør en kanin.
- k1-2d. Kaniners alder bestemmer hvor meget energi de har.
- K1-2e. Kaniner kan reproducere.
- k1-2f. Kaniner kan grave huller, eller dele eksisterende huller med andre kaniner.
Kaniner kan kun være knyttet til et hul.
- K1-2g. Kaniner søger mod deres huller2 når det bliver aften, hvor de sover. Det er ikke
et krav at kaniner når hen til deres huller.
Kaninhuller
- K1-3a. Huller kan enten blive indsat når input filerne beskriver dette, eller graves af
kaniner. Huller bliver tilfældigt placeret når de indgår i en input fil.
- K1-3b. Dyr kan stå på et kaninhul uden der sker noget.
*/
public class TestTema1 {

    /*
    
- K1-1b. Græs kan sprede sig.
- k1-1c. Dyr kan stå på græs uden der sker noget med græsset (Her kan interfacet
NonBlocking udnyttes).
    */

    @RepeatedTest(2)
    public void t11b_grass_speads() {
        File file = new File("resources/input/t1-1b.txt"); 
        Program p = createProgramFromFile(file); 
        World world = p.getWorld();       
        Map<Object, Location> map = world.getEntities(); 

        int grass_amount = 0; 
        for(Object o : map.keySet()) {
            if(o instanceof Grass) {
                grass_amount++; 
            }
        }
        
        for(int i = 0; i < 20; i++) {
            p.simulate(); 
        }
        map = world.getEntities(); 
        int new_grass_amount = count(map.keySet(), Grass.class); 
        System.out.println(grass_amount + " " + new_grass_amount); 
        assertTrue(grass_amount < new_grass_amount); 
    }


    @Test
    public void t11c_rabbit_on_grass() {
        File file = new File("resources/input/t1-1b.txt"); 
        Program p = createProgramFromFile(file); 
        World world = p.getWorld();       
        Map<Object, Location> map = world.getEntities(); 

        Rabbit rabbit = new Rabbit(); 
        Grass grass = new Grass();

        Random r = new Random(); 
        int size = world.getSize(); 
        Location l = new Location(r.nextInt(size), r.nextInt(size)); 
        world.setTile(l, rabbit);
        world.setTile(l, grass);
    }

    /*
    Kaniner
- K1-2a. Kaniner kan placeres på kortet når input filerne beskriver dette. Kaniner skal
blot tilfældigt placeres.
- k1-2b. Kaniner kan dø, hvilket resulterer I at de fjernes fra verdenen.
- K1-2c. Kaniner lever af græs som de spiser i løbet af dagen, uden mad dør en kanin.
- k1-2d. Kaniners alder bestemmer hvor meget energi de har.
- K1-2e. Kaniner kan reproducere.
- k1-2f. Kaniner kan grave huller, eller dele eksisterende huller med andre kaniner.
Kaniner kan kun være knyttet til et hul.
- K1-2g. Kaniner søger mod deres huller2 når det bliver aften, hvor de sover. Det er ikke
et krav at kaniner når hen til deres huller.
 */

    @RepeatedTest(2)
    public void t12b_rabbits_die() {
        Program p = createEmptyProgram();
        World world = p.getWorld();

        Rabbit r1 = new Rabbit();
        int max_age = r1.getMaxAge(); 
        world.setTile(new Location(1,1), r1);  

        for(int i = 0; i < max_age + 10; i++) {
            p.simulate(); 
        }

        Map<Object, Location> map = world.getEntities(); 
        int rabbits = count(map.keySet(), Rabbit.class); 
        assertTrue(rabbits == 0); 
        assertTrue(r1.getAge() == max_age + 1); 
    }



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

    private void displayInformationSetup(Program p) {
        //Statiske displays
        DisplayInformation burrow = new DisplayInformation(Color.black, "hole-small", true); 
        DisplayInformation grass = new DisplayInformation(Color.green, "grass", true); 

        //Dynamiske displays 
        DisplayInformation rabbit = new Rabbit().getInformation();


        p.setDisplayInformation(Burrow.class, burrow);
        p.setDisplayInformation(Grass.class, grass);
        p.setDisplayInformation(Rabbit.class, rabbit);
    }
}
