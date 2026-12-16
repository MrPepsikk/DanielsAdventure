package hra;

import mapa.Lokace;
import mapa.Sektor;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import postavy.Hrac;
import postavy.NPC;
import postavy.TypNPC;
import predmety.Predmet;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HerniLogikaTest {
    private final PrintStream puvodniVystup = System.out;

    @AfterEach
    void obnovVystup() {
        System.setOut(puvodniVystup);
    }

    @Test
    void pohybMeziSektoryALokacemiFungujeAVytvoriHraniciNaZacatku() {
        Lokace prvni = lokace("První", 2);
        Lokace druha = lokace("Druhá", 2);
        prvni.setDalsiLokace(druha);
        druha.setPredchoziLokace(prvni);

        Hrac hrac = new Hrac("Daniel", 20, 20, new HashMap<>(), prvni, 1);
        HerniLogika hra = new HerniLogika(hrac, new ArrayList<>(List.of(prvni, druha)), new Scanner(""));
        ByteArrayOutputStream vystup = presmerujVystup();

        hra.pohyb(-1);
        assertSame(prvni, hrac.getAcctualLokace());
        assertEquals(1, hrac.getActualSector());
        assertTrue(vystup.toString(StandardCharsets.UTF_8).contains("Tímto směrem už cesta nevede."));

        hra.pohyb(1);
        assertSame(prvni, hrac.getAcctualLokace());
        assertEquals(2, hrac.getActualSector());

        hra.pohyb(1);
        assertSame(druha, hrac.getAcctualLokace());
        assertEquals(1, hrac.getActualSector());

        hra.pohyb(-1);
        assertSame(prvni, hrac.getAcctualLokace());
        assertEquals(2, hrac.getActualSector());
    }

    @Test
    void bezPotravinNelzeVyhratAPoSebraniPotravinHracVyhraje() {
        Lokace start = lokace("Domov", 1);
        Sektor cilovySektor = new Sektor(new HashMap<>(Map.of(Predmet.POTRAVINY, 1)), new ArrayList<>());
        Lokace cil = new Lokace("Konec", new ArrayList<>(List.of(cilovySektor)));
        start.setDalsiLokace(cil);
        cil.setPredchoziLokace(start);

        Hrac hrac = new Hrac("Daniel", 20, 20, new HashMap<>(), cil, 1);
        String vstup = String.join("\n",
                "akce",
                "jit_dal",
                "prozkoumat",
                "jit_dal"
        ) + "\n";
        HerniLogika hra = new HerniLogika(hrac, new ArrayList<>(List.of(start, cil)), new Scanner(vstup));
        ByteArrayOutputStream vystup = presmerujVystup();

        hra.hra();

        String text = vystup.toString(StandardCharsets.UTF_8);
        assertTrue(text.contains("Ještě nemáš potraviny. Cesta domů musí počkat."));
        assertTrue(text.contains("VÍTĚZSTVÍ"));
        assertSame(start, hrac.getAcctualLokace());
        assertEquals(1, hrac.getActualSector());
    }

    @Test
    void prohraVSoubojiUkonciHruZpravouKonecCesty() {
        NPC silnyNepritel = new NPC("Boss", TypNPC.BOSS, 100, 100, 25, 5, 10);
        Sektor sektor = new Sektor(new HashMap<>(), new ArrayList<>(List.of(silnyNepritel)));
        Lokace arena = new Lokace("Aréna", new ArrayList<>(List.of(sektor)));
        Hrac hrac = new Hrac("Daniel", 20, 20, new HashMap<>(), arena, 1);
        HerniLogika hra = new HerniLogika(hrac, new ArrayList<>(List.of(arena)), new Scanner("tah\n"));
        ByteArrayOutputStream vystup = presmerujVystup();

        hra.hra();

        String text = vystup.toString(StandardCharsets.UTF_8);
        assertEquals(0, hrac.getZdravi());
        assertTrue(text.contains("KONEC CESTY"));
        assertFalse(text.contains("SOUBOJ VYHRÁN"));
    }

    @Test
    void prikazKonecAKonecVstupuHruPrerusiNikoliProhraji() {
        Lokace start = lokace("Start", 1);
        Hrac hrac = new Hrac("Daniel", 20, 20, new HashMap<>(), start, 1);
        HerniLogika hra = new HerniLogika(hrac, new ArrayList<>(List.of(start)), new Scanner("status\nkonec\n"));
        ByteArrayOutputStream vystup = presmerujVystup();

        hra.hra(false);

        String text = vystup.toString(StandardCharsets.UTF_8);
        assertTrue(text.contains("POKRAČOVÁNÍ V DOBRODRUŽSTVÍ"));
        assertTrue(text.contains("DOBRODRUŽSTVÍ PŘERUŠENO"));
        assertFalse(text.contains("KONEC CESTY"));

        HerniLogika hraEof = new HerniLogika(hrac, new ArrayList<>(List.of(start)), new Scanner(""));
        ByteArrayOutputStream vystupEof = presmerujVystup();
        hraEof.hra();
        assertTrue(vystupEof.toString(StandardCharsets.UTF_8).contains("DOBRODRUŽSTVÍ PŘERUŠENO"));
    }

    @Test
    void inventarALeceniResiPlneZdraviPivoIChybejiciPivo() {
        Lokace start = lokace("Start", 1);
        Hrac hrac = new Hrac("Daniel", 20, 20, new HashMap<>(Map.of(Predmet.PIVO, 1)), start, 1);
        String vstup = String.join("\n",
                "inventar", "leceni",
                "konec"
        ) + "\n";
        HerniLogika hra = new HerniLogika(hrac, new ArrayList<>(List.of(start)), new Scanner(vstup));
        ByteArrayOutputStream vystup = presmerujVystup();

        hra.hra();
        assertTrue(vystup.toString(StandardCharsets.UTF_8).contains("Jsi v plné síle"));
        assertEquals(1, hrac.pocetPredmetu(Predmet.PIVO));

        hrac.uberZdravi(15);
        String vstupLeceni = String.join("\n",
                "inventar", "leceni",
                "inventar", "leceni",
                "konec"
        ) + "\n";
        HerniLogika hra2 = new HerniLogika(hrac, new ArrayList<>(List.of(start)), new Scanner(vstupLeceni));
        ByteArrayOutputStream vystup2 = presmerujVystup();

        hra2.hra();
        String text2 = vystup2.toString(StandardCharsets.UTF_8);
        assertEquals(15, hrac.getZdravi());
        assertEquals(0, hrac.pocetPredmetu(Predmet.PIVO));
        assertTrue(text2.contains("Napil ses piva."));
        assertTrue(text2.contains("Nemáš žádné pivo"));
    }

    @Test
    void setkaniSZebrakemAObchodnikemOsetriNeplatnouVolbu() {
        NPC zebrak = new NPC("Bezdomovec", TypNPC.ZEBRAK, 40, 40, 3, 10, 5);
        NPC obchodnik = new NPC("Nomád", TypNPC.OBCHODNIK, 40, 40, 3, 15, 5);
        Sektor s1 = new Sektor(new HashMap<>(), new ArrayList<>(List.of(zebrak)));
        Sektor s2 = new Sektor(new HashMap<>(), new ArrayList<>(List.of(obchodnik)));
        Lokace les = new Lokace("Les", new ArrayList<>(List.of(s1, s2)));

        Hrac hrac = new Hrac("Daniel", 20, 20, new HashMap<>(Map.of(Predmet.PIVO, 2)), les, 1);
        String vstup = String.join("\n",
                "spatna", "prijmout",
                "akce", "jit_dal",
                "nesmysl", "prijmout",
                "vratit", "konec"
        ) + "\n";
        HerniLogika hra = new HerniLogika(hrac, new ArrayList<>(List.of(les)), new Scanner(vstup));
        ByteArrayOutputStream vystup = presmerujVystup();

        hra.hra();

        String text = vystup.toString(StandardCharsets.UTF_8);
        assertTrue(text.contains("Tomuto nerozumím. Zadej prijmout nebo odmitnout."));
        assertTrue(text.contains("Tomuto nerozumím. Zadej prijmout, ukrast nebo odejit."));
        assertTrue(text.contains("Daroval jsi bezdomovci pivo."));
        assertTrue(text.contains("Obchod dokončen"));
        assertEquals(0, hrac.pocetPredmetu(Predmet.PIVO));
        assertEquals(1, hrac.pocetPredmetu(Predmet.VRHACI_NUZ));
    }

    @Test
    void kompletniPruchodHrouZMainVytvorHruVedeKVitezstvi() {
        List<String> prikazy = List.of(
                // Danielův pozemek (sektor 1 -> 5)
                "akce",
                "prozkoumat",
                "jit_dal",
                "uderit 0",       // Výběrčí daní (20 HP, vzd 10)
                "jit_dal",
                "prozkoumat",
                "jit_dal",
                "jit_dal",
                // Les (sektor 1 -> 5)
                "jit_dal",
                "prozkoumat",     // 2x pivo, 1x lysohlávka
                "jit_dal",
                "prijmout",       // Bezdomovec (daruje 1 pivo)
                "jit_dal",
                "odejit",         // Nomád
                "prozkoumat",     // 3x vrhací nůž
                "jit_dal",
                "odejit",         // Renegát
                "prozkoumat",     // 2x trubková bomba
                "jit_dal",
                "uderit 0",       // Výběrčí daní (20 HP, vzd 10)
                "prozkoumat",
                // Obchod (sektor 1 -> 5)
                "jit_dal",
                "prozkoumat",
                "jit_dal",
                "uderit 0",       // Ochranka (40 HP, vzd 10 -> 5 HP)
                "vrhnout 0",      // Ochranka poražena
                "prozkoumat",
                "jit_dal",
                "prozkoumat",     // 2x trubková bomba
                "jit_dal",
                "bum",            // Manažer (BOSS 60 HP, vzd 15)
                "jit_dal",
                "prozkoumat",     // POTRAVINY!
                // Vojenský tábor (sektor 1 -> 5)
                "jit_dal",
                "prozkoumat",
                "jit_dal",
                "uderit 0",       // Voják (40 HP, vzd 15)
                "vrhnout 0",
                "jit_dal",
                "prozkoumat",     // 2x trubková bomba
                "jit_dal",
                "bum",            // 2x Voják (oba 40 HP, vzd 15 a 20)
                "jit_dal",
                "prozkoumat",
                // Hustý les (sektor 1 -> 5)
                "jit_dal",
                "prozkoumat",     // 2x pivo, 2x lysohlávka
                "jit_dal",
                "uderit 0",       // Voják (40 HP, vzd 15)
                "vrhnout 0",
                "jit_dal",
                "prozkoumat",     // 3x vrhací nůž, 2x trubková bomba
                "jit_dal",
                "posilit",        // Predátor (BOSS 100 HP, vzd 20) -> AP 23
                "bum",            // 100 -> 20 HP, AP 20
                "vrhnout 0",      // 20 -> 0 HP, Predátor poražen
                "jit_dal",        // Hustý les sektor 5
                "jit_dal"         // Návrat domů -> VÍTĚZSTVÍ
        );

        HerniLogika hra = Main.vytvorHru(new Scanner(String.join("\n", prikazy) + "\n"));
        ByteArrayOutputStream vystup = presmerujVystup();

        hra.hra();

        String text = vystup.toString(StandardCharsets.UTF_8);
        assertTrue(text.contains("PROLOG"));
        assertTrue(text.contains("DANIELŮV POZEMEK"));
        assertTrue(text.contains("LES"));
        assertTrue(text.contains("OBCHOD"));
        assertTrue(text.contains("VOJENSKÝ TÁBOR"));
        assertTrue(text.contains("HUSTÝ LES"));
        assertTrue(text.contains("VÍTĚZSTVÍ"), "Kompletní průchod hrou musí skončit vítězstvím.");
        assertFalse(text.contains("KONEC CESTY"));
    }

    @Test
    void vytvorHruVytvariNezavisleSvety() {
        HerniLogika prvni = Main.vytvorHru(new Scanner("akce\nprozkoumat\nvratit\nkonec\n"));
        HerniLogika druha = Main.vytvorHru(new Scanner("akce\nprozkoumat\nvratit\nkonec\n"));

        ByteArrayOutputStream vystup1 = presmerujVystup();
        prvni.hra();
        assertTrue(vystup1.toString(StandardCharsets.UTF_8).contains("Nalezeno: Pivo"));

        ByteArrayOutputStream vystup2 = presmerujVystup();
        druha.hra();
        assertTrue(vystup2.toString(StandardCharsets.UTF_8).contains("Nalezeno: Pivo"));
    }

    private Lokace lokace(String nazev, int pocetSektoru) {
        ArrayList<Sektor> sektory = new ArrayList<>();
        for (int i = 0; i < pocetSektoru; i++) {
            sektory.add(new Sektor(new HashMap<>(), new ArrayList<>()));
        }
        return new Lokace(nazev, sektory);
    }

    private ByteArrayOutputStream presmerujVystup() {
        ByteArrayOutputStream vystup = new ByteArrayOutputStream();
        System.setOut(new PrintStream(vystup, true, StandardCharsets.UTF_8));
        return vystup;
    }
}
