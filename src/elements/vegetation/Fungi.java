package elements.vegetation;

import java.awt.Color;
import java.util.Set;

import elements.Carcass;
import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider;
import itumulator.world.World;
import itumulator.world.Location;

/*
    - K3-2a. Udover at ådsler nedbrydes, så hjælper svampene til. Således kan der opstå
    svampe I et ådsel. Dette kan ikke ses på selve kortet, men svampen lever I selve ådslet.
    Når ådslet er nedbrudt (og forsvinder), kan den ses som en svamp placeret på kortet, der hvor ådslet lå. 
    For at læse inputfilerne skal du sikre dig, at et ådsel kan indlæses med svamp.

    - K3-2b. Svampe kan kun overleve, hvis der er andre ådsler den kan sprede sig til i
    nærheden. Er dette ikke tilfældet, vil svampen også dø efter lidt tid. Desto større ådslet
    er, desto længere vil svampen leve efter ådslet er væk. Da svampen kan udsende
    sporer, kan den række lidt længere end kun de omkringliggende pladser. */

public class Fungi extends Plant implements DynamicDisplayInformationProvider{
    private int mass; 
    private static int radius = 3; 
    private boolean active; 

    public Fungi(int mass) {
        super(1);
        this.mass = mass; 
        active = false; 
    }

    @Override 
    protected void grow() {
        if(active) {
            mass--; 
        }
    }

    public void activate() {
        active = true; 
    }


    public static int radius() {
        return radius; 
    }

    @Override
    public DisplayInformation getInformation() {
        if (mass > 40)
            return new DisplayInformation(Color.red, "fungi", false);
        else
            return new DisplayInformation(Color.red, "fungi-small", false);
    }
}
