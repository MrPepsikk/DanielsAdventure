import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class Main {
    // ahoj :3
    public static void main(String[] args) {
        List<String> facts = new ArrayList<>();
        facts.add("Chobotnice mají tři srdce.");
        facts.add("Den na Venuši trvá déle než celý její rok.");
        facts.add("Žraloci jsou na Zemi déle než stromy.");
        facts.add("Banán je z botanického hlediska bobule.");
        facts.add("Eiffelova věž se v létě kvůli teplu trochu zvětší.");
        facts.add("Medúzy tu byly už před dinosaury.");
        Collections.shuffle(facts, new Random());

        System.out.println("  /\\_/\\\\");
        System.out.println(" ( o.o )   DANIELOVO DOBRODRUŽSTVÍ");
        System.out.println("  > ^ <    malý výlet do světa velkých zajímavostí");
        System.out.println();
        System.out.println("  ================================================");
        System.out.println("  NAZDÁR, DOBRODRUHU!");
        System.out.println("  Rozhlédni se, usměj se a objev něco nového.");
        System.out.println();
        System.out.println("  ✦ VĚDĚLI JSTE, ŽE...? ✦");
        for (int i = 0; i < 3; i++) {
            System.out.printf("  %d. %s%n", i + 1, facts.get(i));
        }

        System.out.println("  ================================================");
        System.out.println("  Díky, že jste se zastavili. Hezký den! :)");
    }
}