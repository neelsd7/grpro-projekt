package elements.animals; 

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import elements.Carcass;
import itumulator.world.Location;

public class Hunter extends Animal {
    protected int attack_damage; 
    protected Integer target_health; 
    protected Integer carcass_health;  
    protected Map<Class<?>, Integer> animal_health; 
    protected Object killed_target; 

    public Hunter (boolean input, int max_age, int[] energy_levels, List<Class<?>> food, int radius, int reproduce_timer, int attack_damage) {
        super(false, max_age, new int[] {50, 70}, food, radius, reproduce_timer);
        this.attack_damage = attack_damage; 
        animal_health = animalHealthSetup(); 
    }

    protected void live() {
                System.out.println(objective + " " + toString());
        if(objective.equals("hunt")) hunt(); 
        super.live(); 
    }

    protected boolean eat() {
        if(!super.eat()) {
            eatCarcass(); 
        }
        return true; 
    }

    public void hunt() {
        // 0. target_health setup (kun når en ny jagt starter)
        if(target_health == null) {
            target_health = animal_health.get(target.getClass()); 
        }
        
        // 1. bevæger sig mod target / hvis ved target: angriber 
        if(moveToX(target)) {
            target_health -= attack_damage; 
        }

        // 2. tjekker om target er død
        if(target_health <= 0) {
            kill(); 
        }
    }

    protected void kill() {
        Location l = world.getLocation(target); 
        world.delete(target); 

        Carcass c = new Carcass(animal_health.get(target.getClass())); 
        world.setTile(l, c); 

        // resetter !!meget vigtige!! ting 
        target_health = null; 
        killed_target = target; // ??? 
        target = c; 
        objective = "eat"; 
    }

    // denne metode virker meget urealistisk på nuværende tidspunkt 
    public void eatCarcass() {
        // 0. carcass_health setup 
        if(carcass_health == null) {
            carcass_health = killed_target == null ? 75 : animal_health.get(killed_target.getClass()); 
            killed_target = null; // skal se om den giver fejl - så er noget lavet forkert 
        }
         
        // 1. tag en bid af carcass og få energi
        carcass_health -= food_energy.get(Carcass.class); 
        energy += 0.5 * food_energy.get(Carcass.class);
        
        // 2. tjekker om carcass har mere mass, hvis ikke fjernes den
        if(carcass_health <= 0) {
            world.delete(target); 
            target = null;
            carcass_health = null; 
            resetObjective(); 
        }
    }

    private Map<Class<?>, Integer> animalHealthSetup() {
        Map<Class<?>, Integer> map = new HashMap<>(); 
        map.put(Rabbit.class, 50); 
        map.put(Wolf.class, 150); 
        map.put(Bear.class, 200); 
        map.put(Bee.class, 1); 
        return map; 
    }
}