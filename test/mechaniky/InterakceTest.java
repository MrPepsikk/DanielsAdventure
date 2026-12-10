package mechaniky;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import postavy.Hrac;
import postavy.NPC;
import postavy.TypNPC;
import predmety.Predmet;

import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InterakceTest {

    private Hrac hrac;
    private Interakce interakce;
    private NPC obchodnik;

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

        obchodnik = new NPC(
                "Nomád",
                TypNPC.OBCHODNIK,
                50, 50,
                5, 0, 0
        );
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

    @Test
    void obchodnikMaNaZacatkuJedenVrhaciNuz() {
        assertTrue(obchodnik.maZasobuVrhacichNozu());
    }

    @Test
    void uspesnaKradezOdebereNuzZeZasobyObchodnika() {
        Interakce interakce = new Interakce(hrac, obchodnik, () -> 0.1);

        assertTrue(interakce.pokusOKradez());
        assertEquals(1, hrac.pocetPredmetu(Predmet.VRHACI_NUZ));
        assertFalse(obchodnik.maZasobuVrhacichNozu());
    }

    @Test
    void neuspesnaKradezNeodebereNuzZeZasoby() {
        Interakce interakce = new Interakce(hrac, obchodnik, () -> 0.9);

        assertFalse(interakce.pokusOKradez());
        assertTrue(obchodnik.maZasobuVrhacichNozu());
        assertEquals(0, hrac.pocetPredmetu(Predmet.VRHACI_NUZ));
    }

    @Test
    void obchodnikBezZasobyUzNedaDalsiNuz() {
        obchodnik.odeberVrhaciNuz();

        Interakce interakce = new Interakce(hrac, obchodnik, () -> 0.1);

        assertFalse(interakce.pokusOKradez());
        assertEquals(0, hrac.pocetPredmetu(Predmet.VRHACI_NUZ));
    }
}
