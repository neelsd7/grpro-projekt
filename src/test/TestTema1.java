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

    @RepeatedTest(3)
    public void test_t1_1a_place_grass(RepetitionInfo repetitionInfo) {
        File file = new File("resources/input/t1-1a.txt"); 
        World world = createWorldFromFile(file); 

        // test size
        int size_in_file = 5; 
        assertEquals(size_in_file, world.getSize()); 

        // test antal græs 
        int grass_in_file = 3; 

        Map<Object, Location> map = world.getEntities(); 

        int grass_counted = count(map.keySet(), Grass.class); 
        assertEquals(grass_in_file, grass_counted); 

        // printer locations for at vise de er forskellige hver gang
        System.out.println(repetitionInfo.getCurrentRepetition()); 
        for(Object o : map.keySet()) {
            if(o instanceof Grass) {
                System.out.println(world.getLocation(o)); 
            }
        }
    }

    @RepeatedTest(2)
    public void k11b_grass_speads() {
        File file = new File("resources/input/t1-1b.txt"); 
        Program p = createProgramFromFile(file); 
        World world = p.getWorld();       

        int grass_amount = 1;         
        for(int i = 0; i < 20; i++) {
            p.simulate(); 
        }

        Map<Object, Location> map = world.getEntities(); 
        int new_grass_amount = count(map.keySet(), Grass.class); 
        assertTrue(grass_amount < new_grass_amount); 
    }

    @Test
    public void k11c_rabbit_on_grass() {
        Program p = createEmptyProgram(); 
        World world = p.getWorld();       

        Rabbit rabbit = new Rabbit(); 
        Grass grass = new Grass();

        Random r = new Random(); 
        int size = world.getSize(); 

        Location l = new Location(r.nextInt(size), r.nextInt(size)); 
        world.setTile(l, rabbit);
        world.setTile(l, grass);
    }


    @RepeatedTest(2)
    public void k12b_rabbits_die() {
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

    @Test
    public void k12c_rabbit_eats_grass() {
        Program p = createEmptyProgram(); 
        World world = p.getWorld();       

        Rabbit rabbit = new Rabbit(); 
        Grass grass = new Grass();
        Grass grass1 = new Grass();

        Random r = new Random(); 
        int size = world.getSize(); 

        Location l = new Location(r.nextInt(size-1), r.nextInt(size-1)); 
        world.setTile(l, rabbit);
        world.setTile(l, grass);
        world.setTile(new Location(l.getX()+2, l.getY()+2), grass1);

        for(int i = 0; i < 5; i++) {
            p.simulate(); 
        }

        assertFalse(world.contains(grass)); 
        assertFalse(world.contains(grass1)); 
    }

    @Test
    public void k12d_rabbit_age_energy() {
        Program p = createEmptyProgram(); 
        World world = p.getWorld();      
        Random r = new Random(); 
        int size = world.getSize(); 

        Rabbit rabbit = new Rabbit(); 
        rabbit.setAge(0);
        Location l = new Location(r.nextInt(size), r.nextInt(size)); 
        world.setTile(l, rabbit); 


        for(int i = 0; i < 8; i++) {
            p.simulate(); 
        System.out.println(world.getLocation(rabbit)); 
            
            if(rabbit.getAge() % 2 == 0) {
                assertFalse(world.getLocation(rabbit).equals(l)); 
                l = world.getLocation(rabbit); 
            }
        }

        System.out.println(world.getLocation(rabbit)); 
        world.setDay();  
        rabbit.setAge(26); 
        for(int i = 0; i < 8; i++) {
            p.simulate(); 
        System.out.println(world.getLocation(rabbit)); 

            assertFalse(world.getLocation(rabbit).equals(l)); 
            l = world.getLocation(rabbit); 
        }
    }

    @Test
    public void k12e_rabbit_reproduce() {
        Program p = createEmptyProgram(); 
        World world = p.getWorld();       

        Rabbit r0 = new Rabbit(); r0.setObjective("reproduce"); 
        Rabbit r1 = new Rabbit(); r1.setObjective("reproduce"); 

        world.setTile(new Location(1,1), r0);
        world.setTile(new Location(1,2), r1);
        
        for (int i = 0; i < 30; i++) {
            p.simulate();
        }

        assertTrue(2 < count(world.getEntities().keySet(), Rabbit.class)); 
    }

    @Test
    public void k12f_RabbitDigsBurrow() {
        Program p = createEmptyProgram(); 
        World world = p.getWorld();      
        
        Rabbit r = new Rabbit();
        
        world.setTile(new Location(1,1), r);

        for (int i = 0; i < 15; i++) {
            p.simulate();
        }

        Map<Object, Location> map = world.getEntities();
        int CountBurrows = count(map.keySet(), Burrow.class);

        assertTrue(CountBurrows == 1);
    }

    @Test
    public void k12g_RabbitSeeksBurrowUponNight() {
        //Det er IKKE et krav, at kaninen når over til hullet før den ligger sig til at sove
        Program p = createEmptyProgram();
        World world = p.getWorld();

        Rabbit r = new Rabbit();
        int amount = 0;
        
        world.setTile(new Location(1,1), r);

        //Testen stopper når det er nat
        for (int i = 0; i < 15; i++) {
            p.simulate();

            while (i == 3) {

                if (world.contains(r));
                amount++;

                break;
            }
        }

        //Testen indeholder en kanin i 3. step
        assertTrue(amount == 1);

        //Testen indeholder en Burrow
        Map<Object, Location> map = world.getEntities();
        int entities = count(map.keySet(), Burrow.class);
        assertTrue(entities >= 1);

        entities = 0;

        //Kaninen er ikke længere i verdenen, da den sover
        Set<Location> locations = world.getSurroundingTiles();
        for (Location l : locations) {
            if (world.getTile(l) instanceof Rabbit) {
                entities++;
            }
        }
        
        assertTrue(entities == 0);

        //Simulationen fortsætter, for at teste om kaninen vågner igen
        for (int i = 0; i < 5; i++) {
            p.simulate();
        }

        locations = world.getSurroundingTiles();
        for (Location l : locations) {
            if (world.getTile(l) instanceof Rabbit) {
                entities++;
            }
        }
        
        assertTrue(entities >= 1);

    }

    /*
- k1-2d. Kaniners alder bestemmer hvor meget energi de har.
- K1-2e. Kaniner kan reproducere.
- k1-2f. Kaniner kan grave huller, eller dele eksisterende huller med andre kaniner.
Kaniner kan kun være knyttet til et hul.
- K1-2g. Kaniner søger mod deres huller2 når det bliver aften, hvor de sover. Det er ikke
et krav at kaniner når hen til deres huller.
 */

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

    public World createWorldFromFile(File file) {
        int size; int display_size = 800; int delay = 1000; 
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

        return world; 
    }
}
