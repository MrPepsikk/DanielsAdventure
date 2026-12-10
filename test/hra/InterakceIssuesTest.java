package hra;

import mapa.Lokace;
import mapa.Sektor;
import mechaniky.Interakce;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import postavy.Hrac;
import postavy.NPC;
import postavy.TypNPC;
import predmety.Predmet;
import ukladani.Uloziste;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InterakceIssuesTest {
    private final PrintStream puvodniVystup = System.out;
    private final ByteArrayOutputStream vystup = new ByteArrayOutputStream();

    @AfterEach
    void obnovVystup() {
        System.setOut(puvodniVystup);
    }

    @Test
    void prijetiZebraniBezPivaNezavolaNahodneOdmitnuti() {
        NPC zebrak = npc("Žebrák", TypNPC.ZEBRAK);
        Lokace lokace = lokace(zebrak);
        Hrac hrac = hrac(lokace);
        KontrolovanaHerniLogika hra = new KontrolovanaHerniLogika(
                hrac, lokace, new Scanner("prijmout\n"));
        zachytVystup();

        hra.setkani();

        assertEquals(0, hra.pokusyOdmitnuti);
        assertTrue(vystup.toString(StandardCharsets.UTF_8).contains("Nemáš žádné pivo"));
        assertFalse(vystup.toString(StandardCharsets.UTF_8).contains("ZAČÁTEK SOUBOJE"));
    }

    @Test
    void poNacteniPoziceSeSetkaniNeopakuje() throws Exception {
        NPC nepritel = npc("Strážný", TypNPC.NEPRATEL);
        Lokace lokace = lokace(nepritel);
        Hrac ulozenyHrac = hrac(lokace);
        Path soubor = java.nio.file.Files.createTempFile("uloziste-test", ".json");
        try {
            new Uloziste(soubor).uloz(ulozenyHrac);
            HerniLogika hra = new HerniLogika(hrac(lokace),
                    new ArrayList<>(List.of(lokace)), new Scanner(""), new Uloziste(soubor));
            Method nacti = HerniLogika.class.getDeclaredMethod("nacistBehemHry");
            nacti.setAccessible(true);
            zachytVystup();

            nacti.invoke(hra);

            assertFalse(vystup.toString(StandardCharsets.UTF_8).contains("SETKÁNÍ"));
        } finally {
            java.nio.file.Files.deleteIfExists(soubor);
        }
    }

    @Test
    void neplatnaVolbaUObchodnikaZobraziMoznostiAOpakujeSe() {
        NPC obchodnik = npc("Obchodník", TypNPC.OBCHODNIK);
        Lokace lokace = lokace(obchodnik);
        HerniLogika hra = new HerniLogika(hrac(lokace),
                new ArrayList<>(List.of(lokace)), new Scanner("nevim\nodejit\n"));
        zachytVystup();

        hra.setkani();

        String text = vystup.toString(StandardCharsets.UTF_8);
        assertTrue(text.contains("prijmout | ukrast | odejit"));
        assertTrue(text.contains("Zadej prijmout, ukrast nebo odejit."));
        assertTrue(text.contains("Rozhodl ses odejít"));
    }

    @Test
    void kradezOdebereVrhaciNuzZeZasobyObchodnika() throws Exception {
        NPC obchodnik = npc("Obchodník", TypNPC.OBCHODNIK);
        Hrac hrac = hrac(lokace(obchodnik));
        Class<?> typDodavatele = Class.forName("java.util.function.DoubleSupplier");
        var konstruktor = Interakce.class.getConstructor(Hrac.class, NPC.class, typDodavatele);
        Interakce interakce = (Interakce) konstruktor.newInstance(
                hrac, obchodnik, (java.util.function.DoubleSupplier) () -> 0.0);
        Method zkusit = Interakce.class.getMethod("pokusOKradez");

        assertTrue((boolean) zkusit.invoke(interakce));
        assertEquals(1, hrac.pocetPredmetu(Predmet.VRHACI_NUZ));
        assertFalse((boolean) zkusit.invoke(interakce));
        assertEquals(1, hrac.pocetPredmetu(Predmet.VRHACI_NUZ));
    }

    @Test
    void nepouzivaNepotrebnouMetoduJeObchodnik() {
        assertThrows(NoSuchMethodException.class,
                () -> Interakce.class.getDeclaredMethod("jeObchodnik"));
    }

    private void zachytVystup() {
        System.setOut(new PrintStream(vystup, true, StandardCharsets.UTF_8));
    }

    private Hrac hrac(Lokace lokace) {
        return new Hrac("Daniel", 20, 20, new HashMap<>(), lokace, 1);
    }

    private NPC npc(String jmeno, TypNPC typ) {
        return new NPC(jmeno, typ, 20, 20, 1, 0, 0);
    }

    private Lokace lokace(NPC npc) {
        return new Lokace("Test", new ArrayList<>(List.of(
                new Sektor(new HashMap<>(), new ArrayList<>(List.of(npc))))));
    }

    private static class KontrolovanaHerniLogika extends HerniLogika {
        int pokusyOdmitnuti;
        private final Hrac kontrolovanyHrac;

        KontrolovanaHerniLogika(Hrac hrac, Lokace lokace, Scanner scanner) {
            super(hrac, new ArrayList<>(List.of(lokace)), scanner);
            this.kontrolovanyHrac = hrac;
        }

        @Override
        protected Interakce vytvorInterakci(NPC npc) {
            return new Interakce(kontrolovanyHrac, npc.getTyp()) {
                @Override
                public boolean odmitnoutZebrani() {
                    pokusyOdmitnuti++;
                    return true;
                }
            };
        }
    }
}
