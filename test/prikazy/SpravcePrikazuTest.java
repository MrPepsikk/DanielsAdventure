package prikazy;

import mapa.Lokace;
import mapa.Sektor;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import postavy.Hrac;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SpravcePrikazuTest {
    private final PrintStream puvodniVystup = System.out;

    @AfterEach
    void obnovVystup() {
        System.setOut(puvodniVystup);
    }

    @Test
    void registrujePrikazyVPoradiAOdmitaDuplicityBezOhleduNaVelikostPismen() {
        SpravcePrikazu spravce = new SpravcePrikazu();
        spravce.zaregistruj(new PrikazBezParametru("status", "Stav", () -> {}));
        spravce.zaregistruj(new PrikazBezParametru("akce", "Akce", () -> {}));

        assertEquals("status, akce", spravce.vypisPrikazy());
        assertThrows(IllegalArgumentException.class,
                () -> spravce.zaregistruj(new PrikazBezParametru("STATUS", "Duplicitní", () -> {})));
    }

    @Test
    void provedePrikazBezOhleduNaVelikostPismenAMezery() {
        SpravcePrikazu spravce = new SpravcePrikazu();
        AtomicBoolean provedeno = new AtomicBoolean(false);
        spravce.zaregistruj(new PrikazBezParametru("status", "Stav", () -> provedeno.set(true)));

        spravce.proved("   StAtUs   ");

        assertTrue(provedeno.get());
    }

    @Test
    void osetriPrazdnyNeznamyASpatnyPocetParametru() {
        SpravcePrikazu spravce = new SpravcePrikazu();
        spravce.zaregistruj(new PrikazBezParametru("status", "Stav", () -> {}));
        ByteArrayOutputStream vystup = presmerujVystup();

        spravce.proved(null);
        spravce.proved("   ");
        spravce.proved("neexistuje");
        spravce.proved("status navic");

        String text = vystup.toString(StandardCharsets.UTF_8);
        assertTrue(text.contains("Zadej příkaz"));
        assertTrue(text.contains("Tento příkaz neznám"));
        assertTrue(text.contains("Nesprávné použití. Očekává se: status"));
    }

    @Test
    void prikazSCilemPredaCisloAOsetriNeplatnyVstup() {
        SpravcePrikazu spravce = new SpravcePrikazu();
        AtomicInteger cil = new AtomicInteger(-1);
        PrikazSCilem uderit = new PrikazSCilem("uderit", "Útok kukri", cil::set);
        spravce.zaregistruj(uderit);
        ByteArrayOutputStream vystup = presmerujVystup();

        assertEquals(1, uderit.getPocetParametru());
        assertEquals("uderit [číslo nepřítele]", uderit.getPouziti());

        spravce.proved("uderit abc");
        assertEquals(-1, cil.get());
        assertTrue(vystup.toString(StandardCharsets.UTF_8).contains("Číslo cíle musí být celé číslo."));

        spravce.proved("uderit 2");
        assertEquals(2, cil.get());
    }

    @Test
    void prikazStatusANapovedaVypisouInformace() {
        Lokace lokace = new Lokace("Les",
                new ArrayList<>(List.of(new Sektor(new HashMap<>(), new ArrayList<>()))));
        Hrac hrac = new Hrac("Daniel", 18, 20, new HashMap<>(), lokace, 1);
        SpravcePrikazu spravce = new SpravcePrikazu();
        spravce.zaregistruj(new PrikazStatus(hrac));
        ByteArrayOutputStream vystup = presmerujVystup();

        spravce.proved("status");
        spravce.vypisNapovedu();

        String text = vystup.toString(StandardCharsets.UTF_8);
        assertTrue(text.contains("Zdraví: 18/20 | Lokace: Les | Sektor: 1/1"));
        assertTrue(text.contains("status - Zobrazí zdraví, lokaci a sektor."));
    }

    @Test
    void prikazSCilemOdmitaChybejiciParametr() {
        SpravcePrikazu spravce = new SpravcePrikazu();
        AtomicBoolean zavolano = new AtomicBoolean(false);
        spravce.zaregistruj(new PrikazSCilem("vrhnout", "Hod nožem", i -> zavolano.set(true)));
        ByteArrayOutputStream vystup = presmerujVystup();

        spravce.proved("vrhnout");

        assertFalse(zavolano.get());
        assertTrue(vystup.toString(StandardCharsets.UTF_8).contains("vrhnout [číslo nepřítele]"));
    }

    private ByteArrayOutputStream presmerujVystup() {
        ByteArrayOutputStream vystup = new ByteArrayOutputStream();
        System.setOut(new PrintStream(vystup, true, StandardCharsets.UTF_8));
        return vystup;
    }
}
