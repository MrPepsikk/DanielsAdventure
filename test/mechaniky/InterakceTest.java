package mechaniky;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import postavy.Hrac;
import postavy.TypNPC;
import predmety.Predmet;

import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InterakceTest {

    private Hrac hrac;
    private Interakce interakce;

    @BeforeEach
    void setUp() {
        // Připravíme hráče bez piva.
        hrac = new Hrac(
                null,
                1,
                100,
                new HashMap<>(),
                null,
                0
        );

        interakce = new Interakce(hrac, TypNPC.ZEBRAK);
    }

    @Test
    void prijetiZebraniBezPivaNevytvoriDarovani() {
        String vysledek = interakce.prijmoutZebrani();

        assertEquals(
                "Nemáš žádné pivo, které bys mohl darovat.",
                vysledek
        );
        assertEquals(0, hrac.pocetPredmetu(Predmet.PIVO));
    }

    @Test
    void prijetiZebraniSpivemOdebereJednoPivo() {
        hrac.pridejPredmet(Predmet.PIVO, 1);

        String vysledek = interakce.prijmoutZebrani();

        assertEquals("Daroval jsi bezdomovci pivo.", vysledek);
        assertEquals(0, hrac.pocetPredmetu(Predmet.PIVO));
    }
}
