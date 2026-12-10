package hra;

import mapa.Lokace;
import mapa.Sektor;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import postavy.Hrac;
import predmety.Predmet;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PohybContractTest {
    private final PrintStream puvodniVystup = System.out;
    private final ByteArrayOutputStream vystup = new ByteArrayOutputStream();

    @AfterEach
    void obnovVystup() {
        System.setOut(puvodniVystup);
    }

    @Test
    void oznamiChybejiciDalsiLokaciAJasneVysvetliProcNelzePokracovat()
            throws ReflectiveOperationException {
        Lokace konec = lokace("Konec");
        Lokace jina = lokace("Jiná");
        HerniLogika hra = hra(new Hrac("Daniel", 20, 20, new HashMap<>(), konec, 1),
                List.of(konec, jina));
        zacniZachytavatVystup();

        hra.pohyb(1);

        String text = vystup.toString(StandardCharsets.UTF_8);
        assertTrue(text.contains("Cesta dál odsud nepokračuje."));
        assertTrue(text.contains("Nemáš potraviny potřebné k návratu domů."));
        assertEquals(StavHry.PROBIHA, stav(hra));
    }

    @Test
    void konecMapyUrciPodlePropojeniNikoliPoradiSeznamu() throws ReflectiveOperationException {
        Lokace domov = lokace("Domov");
        Lokace konec = lokace("Hustý les");
        Lokace jina = lokace("Jiná lokace");
        domov.setDalsiLokace(konec);
        konec.setPredchoziLokace(domov);
        HashMap<Predmet, Integer> inventar = new HashMap<>();
        inventar.put(Predmet.POTRAVINY, 1);
        Hrac hrac = new Hrac("Daniel", 20, 20, inventar, konec, 1);
        HerniLogika hra = hra(hrac, List.of(domov, konec, jina));
        zacniZachytavatVystup();

        hra.pohyb(1);

        assertEquals(StavHry.VYHRA, stav(hra));
        assertEquals(domov, hrac.getAktualniLokace());
        assertTrue(vystup.toString(StandardCharsets.UTF_8).contains("rogalo"));
    }

    @Test
    void priVitezstviVypiseNavratDomuSJidlem() throws ReflectiveOperationException {
        Lokace domov = lokace("Domov");
        Lokace konec = lokace("Hustý les");
        domov.setDalsiLokace(konec);
        konec.setPredchoziLokace(domov);
        HashMap<Predmet, Integer> inventar = new HashMap<>();
        inventar.put(Predmet.POTRAVINY, 1);
        Hrac hrac = new Hrac("Daniel", 20, 20, inventar, konec, 1);
        HerniLogika hra = hra(hrac, List.of(domov, konec));
        hra.pohyb(1);
        zacniZachytavatVystup();

        hra.hra(false);

        String text = vystup.toString(StandardCharsets.UTF_8);
        assertTrue(text.contains("získal potřebné jídlo"));
        assertTrue(text.contains("vrací se domů"));
    }

    @Test
    void odmítneNeplatnySmerBezPohybu() {
        Lokace lokace = lokace("Les");
        Hrac hrac = new Hrac("Daniel", 20, 20, new HashMap<>(), lokace, 1);
        HerniLogika hra = hra(hrac, List.of(lokace));
        zacniZachytavatVystup();

        hra.pohyb(2);

        assertEquals(1, hrac.getAktualniSektor());
        assertTrue(vystup.toString(StandardCharsets.UTF_8).contains("Neplatný směr"));
    }

    private void zacniZachytavatVystup() {
        System.setOut(new PrintStream(vystup, true, StandardCharsets.UTF_8));
    }

    private HerniLogika hra(Hrac hrac, List<Lokace> lokace) {
        return new HerniLogika(hrac, new ArrayList<>(lokace), new Scanner(""));
    }

    private Lokace lokace(String nazev) {
        return new Lokace(nazev, new ArrayList<>(
                List.of(new Sektor(new HashMap<>(), new ArrayList<>()))));
    }

    private StavHry stav(HerniLogika hra) throws ReflectiveOperationException {
        var field = HerniLogika.class.getDeclaredField("stav");
        field.setAccessible(true);
        return (StavHry) field.get(hra);
    }
}
