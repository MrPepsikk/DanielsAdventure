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
        hrac.setAktualniLokace(obchod);
        hrac.setAktualniSektor(3);
        hrac.setInventar(inventar(Predmet.KUKRI, 1));

        assertTrue(uloziste.nacti(hrac, lokace));
        assertEquals(12, hrac.getZdravi());
        assertSame(les, hrac.getAktualniLokace());
        assertEquals(2, hrac.getAktualniSektor());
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
        assertSame(les, hrac.getAktualniLokace());
        assertEquals(2, hrac.getAktualniSektor());
        assertEquals(1, hrac.pocetPredmetu(Predmet.PIVO));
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
