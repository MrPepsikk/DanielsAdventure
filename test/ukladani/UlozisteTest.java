package ukladani;

import mapa.Lokace;
import mapa.Sektor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import postavy.Hrac;
import predmety.Predmet;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UlozisteTest {
    @TempDir
    Path tempDir;

    @Test
    void uloziANacteHracuvStav() {
        Path soubor = tempDir.resolve("pozice.json");
        Uloziste uloziste = new Uloziste(soubor);
        Lokace les = lokace("Les", 2);
        Lokace obchod = lokace("Obchod", 3);
        List<Lokace> lokace = List.of(les, obchod);
        Hrac hrac = new Hrac("Daniel", 12, 20, new HashMap<>(), les, 2);
        hrac.pridejPredmet(Predmet.PIVO, 2);

        uloziste.uloz(hrac, inventar(Predmet.PIVO, 2));
        hrac.uberZdravi(7);
        hrac.setAcctualLokace(obchod);
        hrac.setActualSector(3);
        hrac.setInventar(inventar(Predmet.KUKRI, 1));

        assertTrue(uloziste.nacti(hrac, lokace));
        assertEquals(12, hrac.getZdravi());
        assertSame(les, hrac.getAcctualLokace());
        assertEquals(2, hrac.getActualSector());
        assertEquals(2, hrac.pocetPredmetu(Predmet.PIVO));
        assertEquals(0, hrac.pocetPredmetu(Predmet.KUKRI));
    }

    @Test
    void neplatneUlozeniNezmeniStavHrace() throws IOException {
        Path soubor = tempDir.resolve("neplatna-pozice.json");
        Files.writeString(soubor, """
                {
                  "zdravi": -1,
                  "lokace": "Les",
                  "sektor": 1,
                  "inventar": {}
                }
                """);
        Uloziste uloziste = new Uloziste(soubor);
        Lokace les = lokace("Les", 2);
        Hrac hrac = new Hrac("Daniel", 15, 20, inventar(Predmet.PIVO, 1), les, 2);

        assertFalse(uloziste.nacti(hrac, List.of(les)));
        assertEquals(15, hrac.getZdravi());
        assertSame(les, hrac.getAcctualLokace());
        assertEquals(2, hrac.getActualSector());
        assertEquals(1, hrac.pocetPredmetu(Predmet.PIVO));
    }

    @Test
    void nullCestaVyhodiVyjimkuAChybejiciSouborVratiFalse() {
        assertThrows(NullPointerException.class, () -> new Uloziste(null));

        Uloziste uloziste = new Uloziste(tempDir.resolve("neexistuje.json"));
        Lokace les = lokace("Les", 2);
        Hrac hrac = new Hrac("Daniel", 15, 20, inventar(Predmet.PIVO, 1), les, 1);

        assertFalse(uloziste.nacti(hrac, List.of(les)));
        assertEquals(15, hrac.getZdravi());
    }

    @Test
    void odmitneNeplatnySektorNeznamouLokaciZapornyPredmetANadlimitniZdravi() throws IOException {
        Lokace les = lokace("Les", 2);
        Hrac hrac = new Hrac("Daniel", 15, 20, inventar(Predmet.PIVO, 1), les, 2);

        List<String> neplatneJsony = List.of(
                """
                { "zdravi": 21, "lokace": "Les", "sektor": 1, "inventar": {} }
                """,
                """
                { "zdravi": 10, "lokace": "Neexistuje", "sektor": 1, "inventar": {} }
                """,
                """
                { "zdravi": 10, "lokace": "Les", "sektor": 0, "inventar": {} }
                """,
                """
                { "zdravi": 10, "lokace": "Les", "sektor": 3, "inventar": {} }
                """,
                """
                {
                  "zdravi": 10,
                  "lokace": "Les",
                  "sektor": 1,
                  "inventar": {
                    "PIVO": -2
                  }
                }
                """,
                """
                { "zdravi": 10, "sektor": 1 }
                """
        );

        for (int i = 0; i < neplatneJsony.size(); i++) {
            Path soubor = tempDir.resolve("bad-" + i + ".json");
            Files.writeString(soubor, neplatneJsony.get(i));
            Uloziste uloziste = new Uloziste(soubor);

            assertFalse(uloziste.nacti(hrac, List.of(les)), "Mělo selhat pro vstup #" + i);
            assertEquals(15, hrac.getZdravi());
            assertSame(les, hrac.getAcctualLokace());
            assertEquals(2, hrac.getActualSector());
            assertEquals(1, hrac.pocetPredmetu(Predmet.PIVO));
        }
    }

    @Test
    void uloziANacteDiakritikuAVsechnyPredmety() {
        Path soubor = tempDir.resolve("diakritika.json");
        Uloziste uloziste = new Uloziste(soubor);
        Lokace pozemek = lokace("Danielův pozemek", 5);
        Lokace tabor = lokace("Vojenský tábor", 5);
        HashMap<Predmet, Integer> plnyInventar = new HashMap<>();
        plnyInventar.put(Predmet.KUKRI, 1);
        plnyInventar.put(Predmet.VRHACI_NUZ, 3);
        plnyInventar.put(Predmet.TRUBKOVA_BOMBA, 2);
        plnyInventar.put(Predmet.PIVO, 4);
        plnyInventar.put(Predmet.LYSOHLAVKA, 1);
        plnyInventar.put(Predmet.POTRAVINY, 1);

        Hrac hrac = new Hrac("Daniel", 17, 20, plnyInventar, tabor, 4);
        uloziste.uloz(hrac, plnyInventar);

        Hrac nacteny = new Hrac("Daniel", 5, 20, new HashMap<>(), pozemek, 1);
        assertTrue(uloziste.nacti(nacteny, List.of(pozemek, tabor)));
        assertEquals(17, nacteny.getZdravi());
        assertSame(tabor, nacteny.getAcctualLokace());
        assertEquals(4, nacteny.getActualSector());
        for (Predmet p : Predmet.values()) {
            assertEquals(plnyInventar.get(p), nacteny.pocetPredmetu(p));
        }
    }

    @Test
    void nactePlatnyJednoradkovyJson() throws IOException {
        Path soubor = tempDir.resolve("single-line.json");
        Files.writeString(soubor,
                "{\"zdravi\": 14, \"lokace\": \"Les\", \"sektor\": 2, \"inventar\": {\"PIVO\": 3}}");
        Uloziste uloziste = new Uloziste(soubor);
        Lokace les = lokace("Les", 2);
        Hrac hrac = new Hrac("Daniel", 20, 20, new HashMap<>(), les, 1);

        assertTrue(uloziste.nacti(hrac, List.of(les)));
        assertEquals(14, hrac.getZdravi());
        assertEquals(2, hrac.getActualSector());
        assertEquals(3, hrac.pocetPredmetu(Predmet.PIVO));
    }

    private Lokace lokace(String nazev, int pocetSektoru) {
        ArrayList<Sektor> sektory = new ArrayList<>();
        for (int i = 0; i < pocetSektoru; i++) {
            sektory.add(new Sektor(new HashMap<>(), new ArrayList<>()));
        }
        return new Lokace(nazev, sektory);
    }

    private HashMap<Predmet, Integer> inventar(Predmet predmet, int pocet) {
        HashMap<Predmet, Integer> inventar = new HashMap<>();
        inventar.put(predmet, pocet);
        return inventar;
    }
}
