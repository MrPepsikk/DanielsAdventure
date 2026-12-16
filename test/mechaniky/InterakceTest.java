package mechaniky;

import mapa.Lokace;
import mapa.Sektor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import postavy.Hrac;
import postavy.TypNPC;
import predmety.Predmet;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InterakceTest {
    private Hrac hrac;

    @BeforeEach
    void setUp() {
        Lokace lokace = new Lokace("Les",
                new ArrayList<>(List.of(new Sektor(new HashMap<>(), new ArrayList<>()))));
        hrac = new Hrac("Daniel", 20, 20, new HashMap<>(), lokace, 1);
    }

    @Test
    void konstruktorOdmitaNeplatneTypyNpc() {
        assertThrows(IllegalArgumentException.class, () -> new Interakce(hrac, TypNPC.NEPRATEL));
        assertThrows(IllegalArgumentException.class, () -> new Interakce(hrac, TypNPC.BOSS));
        assertThrows(IllegalArgumentException.class, () -> new Interakce(hrac, null));
    }

    @Test
    void volaniMetodProSpatnyTypVyhodiVyjimku() {
        Interakce obchodnik = new Interakce(hrac, TypNPC.OBCHODNIK);
        Interakce zebrak = new Interakce(hrac, TypNPC.ZEBRAK);

        assertTrue(obchodnik.jeObchodnik());
        assertFalse(zebrak.jeObchodnik());

        assertThrows(IllegalStateException.class, obchodnik::prijmoutZebrani);
        assertThrows(IllegalStateException.class, obchodnik::odmitnoutZebrani);

        assertThrows(IllegalStateException.class, zebrak::prijmoutObchod);
        assertThrows(IllegalStateException.class, zebrak::pokusOKradez);
        assertThrows(IllegalStateException.class, zebrak::odejit);
    }

    @Test
    void prijmoutObchodVymeniPivoZaVrhaciNuz() {
        hrac.pridejPredmet(Predmet.PIVO, 2);
        Interakce obchodnik = new Interakce(hrac, TypNPC.OBCHODNIK);

        String vysledek = obchodnik.prijmoutObchod();

        assertTrue(vysledek.contains("Obchod dokončen"));
        assertEquals(1, hrac.pocetPredmetu(Predmet.PIVO));
        assertEquals(1, hrac.pocetPredmetu(Predmet.VRHACI_NUZ));
    }

    @Test
    void prijmoutObchodBezPivaNezmeniInventar() {
        Interakce obchodnik = new Interakce(hrac, TypNPC.OBCHODNIK);

        String vysledek = obchodnik.prijmoutObchod();

        assertTrue(vysledek.contains("Nemáš žádné pivo"));
        assertEquals(0, hrac.pocetPredmetu(Predmet.VRHACI_NUZ));
    }

    @Test
    void odejitOdObchodnikaVraciZpravu() {
        Interakce obchodnik = new Interakce(hrac, TypNPC.OBCHODNIK);

        assertEquals("Rozhodl ses odejít bez obchodu.", obchodnik.odejit());
    }

    @Test
    void pokusOKradezPridaNuzPravePriUspechu() {
        Interakce obchodnik = new Interakce(hrac, TypNPC.OBCHODNIK);
        int pocetUspechu = 0;

        for (int i = 0; i < 30; i++) {
            int pred = hrac.pocetPredmetu(Predmet.VRHACI_NUZ);
            boolean uspech = obchodnik.pokusOKradez();
            int po = hrac.pocetPredmetu(Predmet.VRHACI_NUZ);
            if (uspech) {
                pocetUspechu++;
                assertEquals(pred + 1, po);
            } else {
                assertEquals(pred, po);
            }
        }
        assertEquals(pocetUspechu, hrac.pocetPredmetu(Predmet.VRHACI_NUZ));
    }

    @Test
    void prijmoutZebraniSpotrebujePivoNeboOdmitneBezPiva() {
        Interakce zebrak = new Interakce(hrac, TypNPC.ZEBRAK);

        assertTrue(zebrak.prijmoutZebrani().contains("Nemáš žádné pivo"));

        hrac.pridejPredmet(Predmet.PIVO, 1);
        assertEquals("Daroval jsi bezdomovci pivo.", zebrak.prijmoutZebrani());
        assertEquals(0, hrac.pocetPredmetu(Predmet.PIVO));
    }

    @Test
    void odmitnoutZebraniNemeniInventar() {
        hrac.pridejPredmet(Predmet.PIVO, 1);
        Interakce zebrak = new Interakce(hrac, TypNPC.ZEBRAK);

        zebrak.odmitnoutZebrani();

        assertEquals(1, hrac.pocetPredmetu(Predmet.PIVO));
    }
}
