package hra;

import mapa.Lokace;
import mapa.Sektor;
import org.junit.jupiter.api.Test;
import postavy.Hrac;
import postavy.NPC;
import postavy.TypNPC;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

class HerniLogikaInterakceTest {

    @Test
    void neplatnaVolbaUZebrakaZobraziMoznosti() {
        NPC zebrak = new NPC(
                "Bezdomovec", TypNPC.ZEBRAK,
                50, 50, 5, 0, 0
        );

        String vystup = spustInterakci(zebrak, "spatne\nprijmout\n");

        assertTrue(vystup.contains("Neplatná volba"));
        assertTrue(vystup.contains("prijmout nebo odmitnout"));
        assertTrue(vystup.contains("Nemáš žádné pivo"));
    }

    @Test
    void neplatnaVolbaUObchodnikaZobraziMoznosti() {
        NPC obchodnik = new NPC(
                "Nomád", TypNPC.OBCHODNIK,
                50, 50, 5, 0, 0
        );

        String vystup = spustInterakci(obchodnik, "spatne\nodejit\n");

        assertTrue(vystup.contains("Neplatná volba"));
        assertTrue(vystup.contains("prijmout, ukrast nebo odejit"));
        assertTrue(vystup.contains("Rozhodl ses odejít"));
    }

    private String spustInterakci(NPC npc, String vstup) {
        Sektor sektor = new Sektor(
                new HashMap<>(),
                new ArrayList<>(java.util.List.of(npc))
        );

        Lokace lokace = new Lokace(
                "Testovací lokace",
                new ArrayList<>(java.util.List.of(sektor))
        );

        Hrac hrac = new Hrac(
                null, 100, 100,
                new HashMap<>(),
                lokace, 1
        );

        HerniLogika hra = new HerniLogika(
                hrac,
                new ArrayList<>(java.util.List.of(lokace)),
                new Scanner(vstup)
        );

        ByteArrayOutputStream vystup = new ByteArrayOutputStream();
        PrintStream puvodniVystup = System.out;

        try {
            System.setOut(new PrintStream(vystup));
            hra.setkani();
        } finally {
            System.setOut(puvodniVystup);
        }

        return vystup.toString();
    }
}
