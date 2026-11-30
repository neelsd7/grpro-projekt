package setup;
import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/*
    læser fra fil:  
        - og laver en liste af Input
        - læser size (verdens størrelse)
*/

public class InputReader {
    private int size;
    private List<Input> input; 

    private List<String> fileInput;
    private int[] interval; 
    private int amount; 
    
    public InputReader(File file) throws FileNotFoundException {
        // åbner scanner til læsning af file
        Scanner s = new Scanner(file); 
        // læser size 
        size = s.nextInt(); 
        // læser hver linje som Strings
        fileInput = fileToList(s); 
        s.close(); 

        // omdanner String info til Input objekter
        input = new ArrayList<>(); 
        for(String line : fileInput) {
            if(!line.equals("") && line.contains(" ")){ // forhindrer eventuelle fejl fra Scanner.nextLine()
                input.add(stringToInput(line));  
            }
        }
    }

    public int getSize() {
        return size; 
    }

    public List<Input> getInput() {
        return input; 
    }

    // fortolker filen som en liste af Strings
    private ArrayList<String> fileToList(Scanner s){
        s.nextLine(); 
        ArrayList<String> list = new ArrayList<>();
        while(s.hasNextLine()) {
            list.add(s.nextLine()); 
        }
        return list; 
    }
    
// carcass fungi 5-10
    // omdanner Strings til Input objekter
    private Input stringToInput(String s) {
        String[] data = s.split(" "); // data[0] = type, data[1] = antal
        boolean hasFungi = containsX(data, ("fungi")); 

        if(hasFungi) {
            data = new String[] {data[0], data[2]}; 
        }

        if(containsX(data, "(")) { 
            return newCoordinatesInput(data, hasFungi); 
        } else if (containsX(data, ("-"))) {
            return newIntervalInput(data, hasFungi);     
        } else { 
            return newBasicInput(data, hasFungi); 
        }
    }

    /* input-opretter metoder */
    private Input newBasicInput(String[] data, boolean hasFungi) {
        return new Input(data[0], hasFungi, Integer.valueOf(data[1])); 
    }

    private Input newIntervalInput(String[] data, boolean hasFungi) {
        String[] data2 = data[1].split("-"); 
        return new Input(data[0], hasFungi, Integer.valueOf(data2[0]), Integer.valueOf(data2[1])); 
    }

    // data: [0]: bear    [1]: 1      [2]: (3,5)
    private Input newCoordinatesInput(String[] data, boolean hasFungi) {
        String[] data2 = data[2].split(","); 
        String x = data2[0].replace("(", "");
        String y = data2[1].replace(")", "");
        return new Input(data[0], hasFungi, Integer.valueOf(x), Integer.valueOf(y), true); 
    }

    private boolean containsX(String[] data, String s) {
        for(String d : data) {
            if(d.contains(s)) {
                return true; 
            }
        }
        return false; 
    }
}
