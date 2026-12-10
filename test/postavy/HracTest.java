package postavy;

import mapa.Lokace;
import mapa.Sektor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import predmety.Predmet;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class HracTest {

    private Hrac hrac;

    @BeforeEach
    void setUp() {
        Lokace lokace = new Lokace("Testovací lokace",
                new ArrayList<>(List.of(new Sektor(
                        new HashMap<>(), new ArrayList<>()))));

        hrac = new Hrac("Daniel", 15, 20,
                new HashMap<>(), lokace, 1);
    }

    // Původní testy

    @Test
    void pridaniAOdebraniPredmetuAktualizujeInventar() {
        hrac.pridejPredmet(Predmet.VRHACI_NUZ, 2);
        hrac.odeberPredmet(Predmet.VRHACI_NUZ, 1);
        assertEquals(1, hrac.pocetPredmetu(Predmet.VRHACI_NUZ));

        hrac.odeberPredmet(Predmet.VRHACI_NUZ, 1);
        assertEquals(0, hrac.pocetPredmetu(Predmet.VRHACI_NUZ));
    }

    @Test
    void pitiPivaObnoviZdraviAspotrebujePredmet() {
        hrac.pridejPredmet(Predmet.PIVO, 2);
        hrac.vypijPivo();

        assertEquals(20, hrac.getZdravi());
        assertEquals(1, hrac.pocetPredmetu(Predmet.PIVO));
    }

    @Test
    void vypisInventarePouzivaNazevPredmetu() {
        hrac.pridejPredmet(Predmet.KUKRI, 1);
        assertTrue(hrac.vypisInventar().contains("Kukri"));
    }

    // Issue 23

    @Test
    void pridaniNeplatnehoPoctuVyhodiVyjimku() {
        assertThrows(IllegalArgumentException.class,
                () -> hrac.pridejPredmet(Predmet.PIVO, -1));

        assertThrows(IllegalArgumentException.class,
                () -> hrac.pridejPredmet(Predmet.PIVO, 0));

        assertEquals(0, hrac.pocetPredmetu(Predmet.PIVO));
    }

    @Test
    void odebraniNeplatnehoPoctuVyhodiVyjimku() {
        hrac.pridejPredmet(Predmet.PIVO, 2);

        assertThrows(IllegalArgumentException.class,
                () -> hrac.odeberPredmet(Predmet.PIVO, -1));

        assertThrows(IllegalArgumentException.class,
                () -> hrac.odeberPredmet(Predmet.PIVO, 0));

        assertEquals(2, hrac.pocetPredmetu(Predmet.PIVO));
    }

    @Test
    void pridaniZapornehoPoctuNezmeniInventar() {
        hrac.pridejPredmet(Predmet.PIVO, 5);

        assertThrows(IllegalArgumentException.class,
                () -> hrac.pridejPredmet(Predmet.PIVO, -3));

        assertEquals(5, hrac.pocetPredmetu(Predmet.PIVO));
    }

    @Test
    void pridaniNulovehoPoctuNevytvoriPolozku() {
        assertThrows(IllegalArgumentException.class,
                () -> hrac.pridejPredmet(Predmet.PIVO, 0));

        assertFalse(hrac.getInventar().containsKey(Predmet.PIVO));
    }

    @Test
    void opakovanePridaniSectePocty() {
        hrac.pridejPredmet(Predmet.PIVO, 2);
        hrac.pridejPredmet(Predmet.PIVO, 3);

        assertEquals(5, hrac.pocetPredmetu(Predmet.PIVO));
    }

    // Issue 24

    @Test
    void odebraniVicePredmetuNezJeDostupnychNezmeniInventar() {
        hrac.pridejPredmet(Predmet.PIVO, 2);
        hrac.odeberPredmet(Predmet.PIVO, 3);

        assertEquals(2, hrac.pocetPredmetu(Predmet.PIVO));
    }

    @Test
    void odebraniViceDostupnychPredmetuSniziPocet() {
        hrac.pridejPredmet(Predmet.PIVO, 5);
        hrac.odeberPredmet(Predmet.PIVO, 3);

        assertEquals(2, hrac.pocetPredmetu(Predmet.PIVO));
    }

    @Test
    void odebraniVsechKusuOdstraniPolozku() {
        hrac.pridejPredmet(Predmet.PIVO, 3);
        hrac.odeberPredmet(Predmet.PIVO, 3);

        assertFalse(hrac.getInventar().containsKey(Predmet.PIVO));
    }

    @Test
    void odebraniNeexistujicihoPredmetuNezmeniInventar() {
        hrac.pridejPredmet(Predmet.KUKRI, 1);
        Map<Predmet, Integer> puvodni = hrac.getInventar();

        hrac.odeberPredmet(Predmet.PIVO, 1);

        assertEquals(puvodni, hrac.getInventar());
    }

    @Test
    void odebraniExtremnihoMnozstviNezmeniInventar() {
        hrac.pridejPredmet(Predmet.PIVO, 2);
        hrac.odeberPredmet(Predmet.PIVO, Integer.MAX_VALUE);

        assertEquals(2, hrac.pocetPredmetu(Predmet.PIVO));
    }

    // Issue 25

    @Test
    void konstruktorKopirujeInventar() {
        HashMap<Predmet, Integer> inventar = new HashMap<>();
        inventar.put(Predmet.PIVO, 2);

        Hrac novyHrac = new Hrac("Daniel", 15, 20,
                inventar, hrac.getAktualniLokace(), 1);

        inventar.put(Predmet.PIVO, 9);

        assertEquals(2, novyHrac.pocetPredmetu(Predmet.PIVO));
    }

    @Test
    void setInventarKopirujeInventar() {
        HashMap<Predmet, Integer> inventar = new HashMap<>();
        inventar.put(Predmet.PIVO, 2);

        hrac.setInventar(inventar);
        hrac.pridejPredmet(Predmet.PIVO, 1);

        assertEquals(2, inventar.get(Predmet.PIVO).intValue());
    }

    @Test
    void zmenaMapySetteruNezmeniInventarHrace() {
        HashMap<Predmet, Integer> inventar = new HashMap<>();
        inventar.put(Predmet.PIVO, 2);

        hrac.setInventar(inventar);
        inventar.clear();

        assertEquals(2, hrac.pocetPredmetu(Predmet.PIVO));
    }

    @Test
    void getterVraciKopiiInventare() {
        hrac.pridejPredmet(Predmet.PIVO, 3);
        hrac.getInventar().clear();

        assertEquals(3, hrac.pocetPredmetu(Predmet.PIVO));
    }

    @Test
    void konstruktorPrijmeNullInventar() {
        Hrac novyHrac = new Hrac("Daniel", 15, 20,
                null, hrac.getAktualniLokace(), 1);

        assertTrue(novyHrac.getInventar().isEmpty());
    }

    @Test
    void setInventarNullVytvoriPrazdnyInventar() {
        hrac.pridejPredmet(Predmet.PIVO, 3);
        hrac.setInventar(null);

        assertTrue(hrac.getInventar().isEmpty());
    }

    // Issue 26

    @Test
    void vypisInventareMaStabilniPoradi() {
        hrac.pridejPredmet(Predmet.PIVO, 2);
        hrac.pridejPredmet(Predmet.VRHACI_NUZ, 1);
        hrac.pridejPredmet(Predmet.KUKRI, 1);

        assertEquals(
                "Kukri × 1\nVrhací nůž × 1\nPivo × 2\n",
                hrac.vypisInventar());
    }

    @Test
    void vypisInventareVsechPredmetu() {
        hrac.pridejPredmet(Predmet.POTRAVINY, 6);
        hrac.pridejPredmet(Predmet.LYSOHLAVKA, 5);
        hrac.pridejPredmet(Predmet.PIVO, 4);
        hrac.pridejPredmet(Predmet.TRUBKOVA_BOMBA, 3);
        hrac.pridejPredmet(Predmet.VRHACI_NUZ, 2);
        hrac.pridejPredmet(Predmet.KUKRI, 1);

        assertEquals(
                "Kukri × 1\n"
                        + "Vrhací nůž × 2\n"
                        + "Trubková bomba × 3\n"
                        + "Pivo × 4\n"
                        + "Lysohlávka × 5\n"
                        + "Potraviny × 6\n",
                hrac.vypisInventar());
    }

    @Test
    void vypisPrazdnehoInventare() {
        assertEquals("Tvůj inventář je prázdný.",
                hrac.vypisInventar());
    }

    // Issue 33

    @Test
    void pivoLeciPodleSilyUcinkuPredmetu() {
        hrac.uberZdravi(10);
        int pred = hrac.getZdravi();

        hrac.pridejPredmet(Predmet.PIVO, 1);
        hrac.vypijPivo();

        assertEquals(pred + Predmet.PIVO.getSilaUcinku(),
                hrac.getZdravi());

        assertEquals(0, hrac.pocetPredmetu(Predmet.PIVO));
    }

    @Test
    void bezPivaSeZdraviNezmeni() {
        int pred = hrac.getZdravi();
        hrac.vypijPivo();

        assertEquals(pred, hrac.getZdravi());
    }
}