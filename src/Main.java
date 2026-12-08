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
import elements.vegetation.FlowerBush;
import elements.vegetation.Fungi;
import elements.vegetation.Grass;
import setup.*; 
import itumulator.executable.DisplayInformation;
import itumulator.executable.Program;
import itumulator.world.World;

import java.awt.Color;
import java.io.File;
import java.io.FileNotFoundException;
import java.util.List;


/*
 2. bjørne skal have territorie */

public class Main {

    public static void main(String[] args) { 
        // indstillinger til verden og simulationen
        int size; 
        int display_size = 800; 
        int delay = 1700; 

        // henter info fra input-fil gennem InputReader objekt
        File file = new File("resources/input/t3-1a.txt");
        List<Input> input; 
        InputReader ir; 
        try {
            ir = new InputReader(file); 
            size = ir.getSize(); 
            input = ir.getInput(); 
        } catch (FileNotFoundException e) {
            size = 0; input = null; 
            System.out.println("Fejl i file i Main.java. Lukker program. " + e.getMessage()); 
            System.exit(0); 
        }

        // opretter program og henter verden 
        Program p = new Program(size, display_size, delay);
        World world = p.getWorld(); 

        displayInformationSetup(p); 
        
        // placerer elementerne fra input-filen i verden
        new ElementPlacer(world, input); 

        // viser simulationen 
        p.show(); 
        for(int i = 0; i < 2000; i++) {
            p.simulate(); 
        }
    }

    private static void displayInformationSetup(Program p) {
        // statiske displays
        DisplayInformation burrow = new DisplayInformation(Color.black, "hole-small", true); 
        DisplayInformation grass = new DisplayInformation(Color.green, "grass", true); 
        DisplayInformation wolfden = new DisplayInformation(Color.green, "hole", true);
        DisplayInformation beehive = new DisplayInformation(Color.yellow, "ground-hive", false);
        DisplayInformation berry = new DisplayInformation(Color.green, "bush-berries", false); 
        DisplayInformation bush = new DisplayInformation(Color.green, "bush", false);
        DisplayInformation flower = new DisplayInformation(Color.green, "bush", false);
        DisplayInformation honey = new DisplayInformation(Color.yellow, "grass-honey", false);

        // dynamiske displays 
        DisplayInformation rabbit = new Rabbit().getInformation();
        DisplayInformation bear = new Bear(1,1).getInformation();
        DisplayInformation wolf = new Wolf().getInformation();
        DisplayInformation carcass = new Carcass().getInformation();
        DisplayInformation bee = new Bee().getInformation();
        DisplayInformation fungi = new Fungi(0).getInformation();
        
        p.setDisplayInformation(Burrow.class, burrow);
        p.setDisplayInformation(Grass.class, grass);
        p.setDisplayInformation(Fungi.class, fungi);
        p.setDisplayInformation(Bee.class, bee);
        p.setDisplayInformation(Honey.class, honey);
        p.setDisplayInformation(Beehive.class, beehive);
        p.setDisplayInformation(Rabbit.class, rabbit);
        p.setDisplayInformation(Bear.class, bear);
        p.setDisplayInformation(FlowerBush.class, flower);
        p.setDisplayInformation(BerryBush.class, berry);
        p.setDisplayInformation(Bush.class, bush);
        p.setDisplayInformation(Wolf.class, wolf);
        p.setDisplayInformation(WolfDen.class, wolfden);
        p.setDisplayInformation(Carcass.class, carcass);
    }
}