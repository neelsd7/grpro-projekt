package elements.habitats;

import java.util.Set;

import elements.animals.Animal;
import elements.animals.Wolf;
import java.util.List;

import itumulator.world.World;


public class WolfDen extends Habitat{
    private List<Wolf> wolves;
    private Wolf leader; 
    private int radius = 3; // radius for hvor langt ulvene kan ses fra deres den, bruges i testen
    

    // måske en liste til at holde styr på hulerne?

    public WolfDen(List<Wolf> wolves) {
        super(); // opretter sleepingAnimals osv. i Holes (enter, exit og isInside arves derfra)
        this.wolves = wolves;
        
        
        for(Wolf wolf : wolves) {
            wolf.setHabitat(this); 
        }
    }
    
    public Wolf getLeader() {
        return leader;
    }


    public void animalDeath(Animal animal) {
        wolves.remove(animal); 
    }

    public List<Wolf> getWolves() {
        return wolves;
    }

    public void addWolf(Wolf wolf) {
        wolves.add(wolf);
    }
    public int getRadius(){
        return radius; 
    }

    public boolean removeWolf(Wolf wolf) {
        if (!this.wolves.contains(wolf)) {
            return false;
        }
        this.wolves.remove(wolf);
        return true;
    }
// mangler reprduce metode, som skal tage hensyn til at ulve kun kan reproducere i deres den
}
