package mapa;

import org.junit.jupiter.api.Test;
import postavy.Hrac;
import postavy.NPC;
import postavy.TypNPC;
import predmety.Predmet;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MapaTest {

    @Test
    void lokaceVraciNazevSektoryANavazujiciLokace() {
        Sektor s1 = new Sektor(new HashMap<>(), new ArrayList<>());
        Sektor s2 = new Sektor(new HashMap<>(), new ArrayList<>());
        Lokace predchozi = new Lokace("Pozemek", new ArrayList<>(List.of(s1)));
        Lokace aktualni = new Lokace("Les", new ArrayList<>(List.of(s1, s2)));
        Lokace dalsi = new Lokace("Obchod", new ArrayList<>(List.of(s2)));

        aktualni.setPredchoziLokace(predchozi);
        aktualni.setDalsiLokace(dalsi);

        assertEquals("Les", aktualni.toString());
        assertEquals(2, aktualni.getPocetSektoru());
        assertSame(s1, aktualni.getSektor(0));
        assertSame(s2, aktualni.getSektor(1));
        assertSame(predchozi, aktualni.getPredchoziLokace());
        assertSame(dalsi, aktualni.getDalsiLokace());
        assertNull(predchozi.getPredchoziLokace());
        assertNull(dalsi.getDalsiLokace());
    }

    @Test
    void sektorSeberePredmetyPridaJeHraciAPodruheJePrazdny() {
        HashMap<Predmet, Integer> predmety = new HashMap<>(Map.of(
                Predmet.PIVO, 2,
                Predmet.VRHACI_NUZ, 3
        ));
        Sektor sektor = new Sektor(predmety, new ArrayList<>());
        Lokace lokace = new Lokace("Test", new ArrayList<>(List.of(sektor)));
        Hrac hrac = new Hrac("Daniel", 20, 20, new HashMap<>(), lokace, 1);

        String prvniVysledek = sektor.sebratPredmety(hrac);

        assertTrue(prvniVysledek.contains("Pivo × 2"));
        assertTrue(prvniVysledek.contains("Vrhací nůž × 3"));
        assertEquals(2, hrac.pocetPredmetu(Predmet.PIVO));
        assertEquals(3, hrac.pocetPredmetu(Predmet.VRHACI_NUZ));

        String druhyVysledek = sektor.sebratPredmety(hrac);
        assertEquals("V tomto sektoru už nic dalšího nenajdeš.", druhyVysledek);
        assertEquals(2, hrac.pocetPredmetu(Predmet.PIVO));
    }

    @Test
    void sektorVraciPouzeZivaNpc() {
        NPC zivy = new NPC("Voják", TypNPC.NEPRATEL, 40, 40, 4, 15, 15);
        NPC mrtvy = new NPC("Poražený", TypNPC.NEPRATEL, 0, 40, 4, 15, 15);
        Sektor sektor = new Sektor(new HashMap<>(), new ArrayList<>(List.of(zivy, mrtvy)));

        ArrayList<NPC> vysledek = new ArrayList<>();
        sektor.getNpcs(vysledek);

        assertEquals(1, vysledek.size());
        assertSame(zivy, vysledek.get(0));
    }
}
