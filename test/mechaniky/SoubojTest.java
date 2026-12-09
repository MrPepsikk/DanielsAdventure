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

class SoubojTest {
    private Hrac hrac;

    @BeforeEach
    void setUp() {
        Lokace lokace = new Lokace("Testovací lokace",
                new ArrayList<>(List.of(new Sektor(new HashMap<>(), new ArrayList<>()))));
        hrac = new Hrac("Daniel", 20, 20, new HashMap<>(), lokace, 1);
    }

    @Test
    void utokKukriPoskodiNepriteleASpotrebujeAkcniBody() {
        NPC nepritel = nepritelSeZdravim(40, 10);
        Souboj souboj = soubojS(nepritel);

        String vysledek = souboj.uderit(0);

        assertTrue(vysledek.contains("40 -> 5"));
        assertTrue(souboj.vypsatStav().contains("Akční body: 1"));
        assertFalse(souboj.jeSoubojUkoncen());
    }

    @Test
    void vrhnutiNozePoskodiNepriteleASpotrebujeNuz() {
        hrac.pridejPredmet(Predmet.VRHACI_NUZ, 1);
        NPC nepritel = nepritelSeZdravim(40, 20);
        Souboj souboj = soubojS(nepritel);

        String vysledek = souboj.vrhnout(0);

        assertTrue(vysledek.contains("40 -> 15"));
        assertEquals(0, hrac.pocetPredmetu(Predmet.VRHACI_NUZ));
        assertTrue(souboj.vypsatStav().contains("Akční body: 2"));
    }

    @Test
    void kukriMimoDosahNeubereAkcniBody() {
        Souboj souboj = soubojS(nepritelSeZdravim(40, 16));

        assertTrue(souboj.uderit(0).contains("mimo dosah kukri"));
        assertTrue(souboj.vypsatStav().contains("Akční body: 3"));
    }

    @Test
    void porazeniPoslednihoNepriteleUkonciSouboj() {
        Souboj souboj = soubojS(nepritelSeZdravim(20, 10));

        souboj.uderit(0);

        assertTrue(souboj.jeSoubojUkoncen());
    }

    private Souboj soubojS(NPC... nepratele) {
        return new Souboj(hrac, new ArrayList<>(List.of(nepratele)), 3);
    }

    private NPC nepritelSeZdravim(int zdravi, int vzdalenost) {
        return new NPC("Protivník", TypNPC.NEPRATEL, zdravi, zdravi, 2, vzdalenost, 5);
    }
}
