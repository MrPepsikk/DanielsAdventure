package hra;

import mapa.Lokace;
import mapa.Sektor;
import postavy.Hrac;
import postavy.NPC;
import postavy.TypNPC;
import predmety.Predmet;
import ui.Menu;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        // Scanner vlastní Main, menu a hra jej pouze sdílejí.
        try (Scanner scanner = new Scanner(System.in)) {
            new Menu(scanner).spust();
        }
    }

    /** Vytvoří vždy nový, nezávislý herní svět. */
    public static HerniLogika vytvorHru(Scanner scanner) {
        Lokace pozemek = lokace("Danielův pozemek",
                sektor(Map.of(Predmet.PIVO, 2, Predmet.VRHACI_NUZ, 2)),
                sektor(Map.of(), new NPC("Výběrčí daní", TypNPC.NEPRATEL, 20, 20, 2, 10, 5)),
                sektor(Map.of(Predmet.PIVO, 1)),
                sektor(Map.of()),
                sektor(Map.of()));

        Lokace les = lokace("Les",
                sektor(Map.of(Predmet.PIVO, 2, Predmet.LYSOHLAVKA, 1)),
                sektor(Map.of(), new NPC("Bezdomovec", TypNPC.ZEBRAK, 40, 40, 3, 10, 5)),
                sektor(Map.of(Predmet.VRHACI_NUZ, 3), new NPC("Nomád", TypNPC.OBCHODNIK, 40, 40, 3, 15, 5)),
                sektor(Map.of(Predmet.TRUBKOVA_BOMBA, 2), new NPC("Renegát", TypNPC.OBCHODNIK, 60, 60, 4, 20, 15)),
                sektor(Map.of(Predmet.PIVO, 1), new NPC("Výběrčí daní", TypNPC.NEPRATEL, 20, 20, 2, 10, 5)));

        Lokace obchod = lokace("Obchod",
                sektor(Map.of(Predmet.PIVO, 2)),
                sektor(Map.of(Predmet.VRHACI_NUZ, 3), new NPC("Ochranka", TypNPC.NEPRATEL, 40, 40, 3, 10, 5)),
                sektor(Map.of(Predmet.TRUBKOVA_BOMBA, 2)),
                sektor(Map.of(), new NPC("Manažer", TypNPC.BOSS, 60, 60, 4, 15, 5)),
                sektor(Map.of(Predmet.POTRAVINY, 1, Predmet.PIVO, 2)));

        Lokace tabor = lokace("Vojenský tábor",
                sektor(Map.of(Predmet.PIVO, 2, Predmet.VRHACI_NUZ, 3)),
                sektor(Map.of(), new NPC("Voják", TypNPC.NEPRATEL, 40, 40, 4, 15, 15)),
                sektor(Map.of(Predmet.TRUBKOVA_BOMBA, 2)),
                sektor(Map.of(),
                        new NPC("Voják", TypNPC.NEPRATEL, 40, 40, 4, 15, 15),
                        new NPC("Voják", TypNPC.NEPRATEL, 40, 40, 4, 20, 15)),
                sektor(Map.of(Predmet.PIVO, 2)));

        Lokace hustyLes = lokace("Hustý les",
                sektor(Map.of(Predmet.PIVO, 2, Predmet.LYSOHLAVKA, 2)),
                sektor(Map.of(), new NPC("Voják", TypNPC.NEPRATEL, 40, 40, 4, 15, 15)),
                sektor(Map.of(Predmet.VRHACI_NUZ, 3, Predmet.TRUBKOVA_BOMBA, 2)),
                sektor(Map.of(), new NPC("Predátor", TypNPC.BOSS, 100, 100, 5, 20, 15)),
                sektor(Map.of()));

        pozemek.setDalsiLokace(les);

        les.setPredchoziLokace(pozemek);
        les.setDalsiLokace(obchod);

        obchod.setDalsiLokace(tabor);

        tabor.setPredchoziLokace(obchod);
        tabor.setDalsiLokace(hustyLes);

        hustyLes.setPredchoziLokace(tabor);

        ArrayList<Lokace> lokace = new ArrayList<>(
                List.of(pozemek, les, obchod, tabor, hustyLes));

        Hrac hrac = new Hrac("Daniel", 20, 20,
                new HashMap<>(Map.of(Predmet.KUKRI, 1)), pozemek, 1);

        return new HerniLogika(hrac, lokace, scanner);
    }

    static Sektor sektor(Map<Predmet, Integer> predmety, NPC... npcs) {
        return new Sektor(new HashMap<>(predmety), new ArrayList<>(List.of(npcs)));
    }

    static Lokace lokace(String nazev, Sektor... sektory) {
        return new Lokace(nazev, new ArrayList<>(List.of(sektory)));
    }


}
