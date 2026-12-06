package elements.animals;

import java.util.List;
import java.util.ArrayList;

import itumulator.world.World;

    /*
    Biers generelle funktionaliteter
    1. Bier har en beehive, som er et hul i jorden.
    2. Der kan komme honning i beehiven (efter 40 ticks?)
    3. Bærbuske skal have haft en bi på sig, før den kan få nye bær
    4. Bjørne kan spise honningen og muligvis få et sugar-rush? (måske noget med at den tager et 
    step hvert act-cyklus) eller blot få en større mængde energi
    5. Andre dyr som træder på biernes beehive bliver stukket og mister health
    6. 
     */

public class Bee extends Animal{
    public Bee() {
        List<Class<?>> food = new ArrayList<>();
        super(false, 40, new int[] {10, 15}, food, 10, 20);
    }

    @Override
    public void act(World world) {
        super.act(world);
    }
    
}
