package elements.vegetation;

import java.awt.Color;
import java.util.Set;

import elements.Carcass;
import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider;
import itumulator.world.World;
import itumulator.world.Location;

public class Fungi extends Plant implements DynamicDisplayInformationProvider{
    private int grow_speed;
    private Location CarcassLocation;

    /*
    - K3-2a. Udover at ådsler nedbrydes, så hjælper svampene til. Således kan der opstå
    svampe I et ådsel. Dette kan ikke ses på selve kortet, men svampen lever I selve ådslet.
    Når ådslet er nedbrudt (og forsvinder), kan den ses som en svamp placeret på kortet, der hvor ådslet lå. 
    For at læse inputfilerne skal du sikre dig, at et ådsel kan indlæses med svamp.

    - K3-2b. Svampe kan kun overleve, hvis der er andre ådsler den kan sprede sig til i
    nærheden. Er dette ikke tilfældet, vil svampen også dø efter lidt tid. Desto større ådslet
    er, desto længere vil svampen leve efter ådslet er væk. Da svampen kan udsende
    sporer, kan den række lidt længere end kun de omkringliggende pladser. */


    public Fungi() {
        super(0);
        grow_speed = super.GROW_SPEED;
    }

    @Override 
    public void act(World world) {
        super.act(world);
        grow_speed++;

        LocateCarcass();
        if (CarcassLocatedSucessfully())
        PlaceFungi();
    }

    //Lokaliserer et nærliggende Carcass
    protected Location LocateCarcass() {
        System.out.println("Pre-loc");
        Location l = world.getLocation(this);
        System.out.println("After-loc");
        Set<Location> locations = world.getSurroundingTiles(l,3);
        for (Location location : locations) {
            if (world.getTile(location) instanceof Carcass) {
                CarcassLocation = location;
            }
        }
        return CarcassLocation;
    }


    //Placerer en ny fungi på lokationen af en carcass
    protected void PlaceFungi() {
        Location l = world.getLocation(this);
        Location CarcassLocation = LocateCarcass();

        if (world.isTileEmpty(CarcassLocation) && !world.containsNonBlocking(CarcassLocation)) {
             world.setTile(CarcassLocation, new Fungi());
        } else if (world.getNonBlocking(CarcassLocation) instanceof Grass) {
            world.delete(world.getNonBlocking(CarcassLocation));
            world.setTile(CarcassLocation, new Fungi());
        }
    }

    private boolean CarcassLocatedSucessfully() {
        Location l = LocateCarcass();
        if (l != null) {
            return true;
        } else {
            return false;
        }
    }

    @Override
    public DisplayInformation getInformation() {
        if (grow_speed >= 40)
            return new DisplayInformation(Color.red, "fungi", false);
        else
            return new DisplayInformation(Color.red, "fungi-small", false);
    }


    }
