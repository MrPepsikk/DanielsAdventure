package mechaniky;

import mapa.Lokace;
import mapa.Sektor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import postavy.Hrac;
import postavy.NPC;
import postavy.TypNPC;
import predmety.Predmet;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SoubojIssuesTest {
    private Hrac hrac;

    @BeforeEach
    void setUp() {
        Lokace lokace = new Lokace("Test",
                new ArrayList<>(List.of(new Sektor(new HashMap<>(), new ArrayList<>()))));
        hrac = new Hrac("Daniel", 20, 20, new HashMap<>(), lokace, 1);
    }

    @Test
    void nepratelskyTahOkamziteSkonciPoSmrtiHrace() {
        hrac.uberZdravi(19);
        NPC prvni = new NPC("První", TypNPC.NEPRATEL, 10, 10, 1, 0, 0);
        NPC druhy = new NPC("Druhý", TypNPC.NEPRATEL, 10, 10, 5, 0, 0);
        Souboj souboj = souboj(prvni, druhy);

        String vystup = souboj.ukonciTah();

        assertEquals(0, hrac.getZdravi());
        assertFalse(vystup.contains("Druhý útočí"));
        assertTrue(souboj.jeSoubojUkoncen());
    }

    @Test
    void lysohlavkyNemohouZvysitAkcniBodyNadTri() {
        hrac.pridejPredmet(Predmet.LYSOHLAVKA, 2);
        Souboj souboj = souboj(new NPC("Protivník", TypNPC.NEPRATEL, 40, 40, 1, 100, 5));

        souboj.posilit();

        assertTrue(souboj.vypsatStav().contains("Akční body: 3"));
        assertEquals(2, hrac.pocetPredmetu(Predmet.LYSOHLAVKA));
    }

    @Test
    void bombaBezZasazitelnehoCileNespotrebujeBombuAniAkcniBody() {
        hrac.pridejPredmet(Predmet.TRUBKOVA_BOMBA, 1);
        NPC nepritel = new NPC("Daleko", TypNPC.NEPRATEL, 40, 40, 1, 100, 5);
        Souboj souboj = souboj(nepritel);

        String vysledek = souboj.bum();

        assertTrue(vysledek.contains("dosahu") || vysledek.contains("cíle"));
        assertEquals(1, hrac.pocetPredmetu(Predmet.TRUBKOVA_BOMBA));
        assertTrue(souboj.vypsatStav().contains("Akční body: 3"));
        assertEquals(40, nepritel.getZdravi());
    }

    @Test
    void utokRozlisiNeplatnyCilOdNedostatkuAkcnichBodu() {
        Souboj souboj = souboj(new NPC("Protivník", TypNPC.NEPRATEL, 40, 40, 1, 10, 5));

        String neplatnyCil = souboj.uderit(-1);
        souboj.uderit(0);
        souboj.uderit(0);
        String maloBodu = souboj.uderit(0);

        assertTrue(neplatnyCil.toLowerCase().contains("cíl"));
        assertTrue(maloBodu.toLowerCase().contains("akční"));
        assertFalse(neplatnyCil.equals(maloBodu));
    }

    @Test
    void nepratelskyTahVypiseZmenuVzdalenosti() {
        NPC nepritel = new NPC("Protivník", TypNPC.NEPRATEL, 40, 40, 1, 10, 5);
        Souboj souboj = souboj(nepritel);

        String vystup = souboj.ukonciTah();

        assertTrue(vystup.contains("vzdálenost: 10 -> 5"));
    }

    private Souboj souboj(NPC... nepratele) {
        return new Souboj(hrac, new ArrayList<>(List.of(nepratele)), 3);
    }
}
