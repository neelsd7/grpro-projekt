package elements.animals; 

import java.util.List;

import elements.Carcass;
import itumulator.world.Location;

public class Hunter extends Animal {
    protected int attack_damage; 
    protected Integer target_health; 
    protected Integer carcass_health;  
    protected Object killed_target; 

    public Hunter (boolean input, int max_age, List<Class<?>> food, int radius, int reproduce_timer, int attack_damage) {
        super(false, max_age, food, radius, reproduce_timer);
        this.attack_damage = attack_damage; 
    }

    protected void live() {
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
         if(!targetAlive()) { // dette skal gøres på en bedre måde
            System.out.println("hunt/bear : !targetAlive()"); 
            target = null; 
            objective = "eat"; 
            return; 
        }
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
        }
         
        // 1. tag en bid af carcass og få energi
        carcass_health -= food_energy.get(Carcass.class); 
        hunger += 0.5 * food_energy.get(Carcass.class);
        
        // 2. tjekker om carcass har mere mass, hvis ikke fjernes den
        if(carcass_health <= 0) {
            world.delete(target); 
            target = null;
            carcass_health = null; 
            resetObjective(); 
        }
    }
}