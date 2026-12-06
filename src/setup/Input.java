package setup;

import elements.*;
import elements.animals.Bear;
import elements.animals.Bee;
import elements.animals.Rabbit;
import elements.animals.Wolf;
import elements.habitats.Burrow;
import elements.vegetation.BerryBush;
import elements.vegetation.Grass;

import java.util.Random; 

/* Repræsenterer en linje i en input fil (alle andre linjer end size linjen) */
public class Input {
    private String type; 
    private int amount; 
    private boolean hasCoordinates; 
    private int[] coordinates;  
    private boolean isWolf; 
    private boolean hasFungi; 

    // eksempel: grass 10
    public Input(String type, boolean hasFungi, int amount) {
        this.type = type.toLowerCase(); 
        this.amount = amount; 
        this.hasFungi = hasFungi; 

        typeIsWolf(); 
    }

    // eksempel: grass 10-15
    public Input(String type, boolean hasFungi, int min, int max) {
        this.type = type.toLowerCase(); 
        this.hasFungi = hasFungi; 

        Random r = new Random(); 
        amount =  min + r.nextInt(max - min); 
        
        typeIsWolf(); 
    }

    // eksempel: Bear 1 (3,5)
    public Input(String type, boolean hasFungi, int[] coordinates) {
        this.type = type.toLowerCase(); 
        this.hasFungi = hasFungi; 
        amount = 1; 

        this.coordinates = coordinates; 
        typeIsWolf(); 
    }

    private void typeIsWolf()  {
        if(type.equals("wolf")) {
            isWolf = true; 
        } else {
            isWolf = false; 
        }
    }

    public Object createObject() {
        switch(type) {
            case "grass": 
                return new Grass(); 
            case "rabbit": 
                return new Rabbit(); 
            case "burrow": 
                return new Burrow(); 
            case "wolf": 
                return new Wolf(); 
            case "bear": 
                if(coordinates != null) return new Bear(coordinates[0], coordinates[1]); 
                return new Bear(); 
            case "berry": 
                return new BerryBush(); 
            case "carcass": 
                return new Carcass(hasFungi, 0); 
            case "bee":
                return new Bee();
            default:
                return null; 
        }
    }

    // Getter metoder: 
    public boolean randomPlacement() {
        switch(type) {
            case "wolf": 
                return false; 
            case "bear": 
                return false;  
            default: 
                return true; 
        }
    }

    public int getAmount() {
        return amount; 
    }

    public String getType() {
        return type; 
    }

    public boolean hasCoordinates() { 
        return coordinates != null; 
    }

    public int[] getCoordinates() {
        return coordinates; 
    }

    public boolean isWolf() {
        return isWolf; 
    }

    // til fejlfinding
    public String toString() {
        return "type: " + type + " amount: " + amount + ". "; 
    }

}
