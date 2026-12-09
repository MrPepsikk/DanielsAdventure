package postavy;

import mapa.Lokace;
import mapa.Sektor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import predmety.Predmet;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HracTest {
    private Hrac hrac;

    @BeforeEach
    void setUp() {
        Lokace lokace = new Lokace("Testovací lokace",
                new ArrayList<>(List.of(new Sektor(new HashMap<>(), new ArrayList<>()))));
        hrac = new Hrac("Daniel", 15, 20, new HashMap<>(), lokace, 1);
    }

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
}
