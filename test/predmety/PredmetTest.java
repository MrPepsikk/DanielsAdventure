package predmety;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PredmetTest {

    @Test
    void vsechnyPredmetyMajiPlatnyNazevANezaporneParametry() {
        assertEquals(6, Predmet.values().length);
        for (Predmet predmet : Predmet.values()) {
            assertNotNull(predmet.getNazev());
            assertFalse(predmet.getNazev().isBlank());
            assertTrue(predmet.getSilaUcinku() > 0);
            assertTrue(predmet.getMaxDosah() >= 0);
            assertTrue(predmet.getCenaAkce() >= 0);
        }
    }

    @Test
    void zbraneASpotrebniPredmetyMajiOcekavaneVlastnosti() {
        assertTrue(Predmet.KUKRI.jeZbran());
        assertFalse(Predmet.KUKRI.jeSpotrebni());
        assertEquals(35, Predmet.KUKRI.getSilaUcinku());
        assertEquals(15, Predmet.KUKRI.getMaxDosah());
        assertEquals(2, Predmet.KUKRI.getCenaAkce());

        assertTrue(Predmet.VRHACI_NUZ.jeZbran());
        assertTrue(Predmet.VRHACI_NUZ.jeSpotrebni());
        assertEquals(1, Predmet.VRHACI_NUZ.getCenaAkce());

        assertTrue(Predmet.TRUBKOVA_BOMBA.jeZbran());
        assertTrue(Predmet.TRUBKOVA_BOMBA.jeSpotrebni());
        assertEquals(80, Predmet.TRUBKOVA_BOMBA.getSilaUcinku());
        assertEquals(3, Predmet.TRUBKOVA_BOMBA.getCenaAkce());

        assertFalse(Predmet.PIVO.jeZbran());
        assertTrue(Predmet.PIVO.jeSpotrebni());
        assertEquals(0, Predmet.PIVO.getCenaAkce());

        assertFalse(Predmet.LYSOHLAVKA.jeZbran());
        assertTrue(Predmet.LYSOHLAVKA.jeSpotrebni());

        assertFalse(Predmet.POTRAVINY.jeZbran());
        assertTrue(Predmet.POTRAVINY.jeSpotrebni());
    }
}
