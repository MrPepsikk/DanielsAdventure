package predmety;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PredmetTest {

    @Test
    void kukriMaSpravneVlastnosti() {
        overPredmet(Predmet.KUKRI, "Kukri", 35, 15, 2);
    }

    @Test
    void vrhaciNuzMaSpravneVlastnosti() {
        overPredmet(Predmet.VRHACI_NUZ, "Vrhací nůž", 25, 1000, 1);
    }

    @Test
    void trubkovaBombaMaSpravneVlastnosti() {
        overPredmet(Predmet.TRUBKOVA_BOMBA,
                "Trubková bomba", 80, 80, 3);
    }

    @Test
    void pivoMaSpravneVlastnosti() {
        overPredmet(Predmet.PIVO, "Pivo", 10, 0, 0);
    }

    @Test
    void lysohlavkaMaSpravneVlastnosti() {
        overPredmet(Predmet.LYSOHLAVKA, "Lysohlávka", 20, 0, 0);
    }

    @Test
    void potravinyMajiSpravneVlastnosti() {
        overPredmet(Predmet.POTRAVINY, "Potraviny", 15, 0, 0);
    }

    private void overPredmet(Predmet predmet, String nazev,
                             int sila, int dosah, int cena) {
        assertEquals(nazev, predmet.getNazev());
        assertEquals(sila, predmet.getSilaUcinku());
        assertEquals(dosah, predmet.getMaxDosah());
        assertEquals(cena, predmet.getCenaAkce());
    }
}