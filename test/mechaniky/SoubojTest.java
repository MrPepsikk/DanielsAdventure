package mechaniky;

import mapa.Lokace;
import mapa.Sektor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import postavy.Hrac;
import postavy.NPC;
import postavy.TypNPC;
import predmety.Predmet;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SoubojTest {
    private Hrac hrac;

    @BeforeEach
    void setUp() {
        Lokace lokace = new Lokace("Testovací lokace",
                new ArrayList<>(List.of(new Sektor(new HashMap<>(), new ArrayList<>()))));
        hrac = new Hrac("Daniel", 20, 20, new HashMap<>(), lokace, 1);
    }

    @Test
    void utokKukriPoskodiNepriteleASpotrebujeAkcniBody() {
        NPC nepritel = nepritelSeZdravim(40, 10);
        Souboj souboj = soubojS(nepritel);

        String vysledek = souboj.uderit(0);

        assertTrue(vysledek.contains("40 -> 5"));
        assertTrue(souboj.vypsatStav().contains("Akční body: 1"));
        assertFalse(souboj.jeSoubojUkoncen());
    }

    @Test
    void vrhnutiNozePoskodiNepriteleASpotrebujeNuz() {
        hrac.pridejPredmet(Predmet.VRHACI_NUZ, 1);
        NPC nepritel = nepritelSeZdravim(40, 20);
        Souboj souboj = soubojS(nepritel);

        String vysledek = souboj.vrhnout(0);

        assertTrue(vysledek.contains("40 -> 15"));
        assertEquals(0, hrac.pocetPredmetu(Predmet.VRHACI_NUZ));
        assertTrue(souboj.vypsatStav().contains("Akční body: 2"));
    }

    @Test
    void kukriMimoDosahNeubereAkcniBody() {
        Souboj souboj = soubojS(nepritelSeZdravim(40, 16));

        assertTrue(souboj.uderit(0).contains("mimo dosah kukri"));
        assertTrue(souboj.vypsatStav().contains("Akční body: 3"));
    }

    @Test
    void porazeniPoslednihoNepriteleUkonciSouboj() {
        Souboj souboj = soubojS(nepritelSeZdravim(20, 10));

        souboj.uderit(0);

        assertTrue(souboj.jeSoubojUkoncen());
    }


    @Test
    void nepratelePrestanuUtocitPoSmrtiHrace() {
        // Daniel má pouze 2 body zdraví.
        Hrac slabyHrac = new Hrac(
                "Daniel", 2, 20, new HashMap<>(), hrac.getAcctualLokace(), 1
        );

        NPC prvniNepritel = nepritelSeZdravim(20, 5);
        NPC druhyNepritel = nepritelSeZdravim(20, 5);

        Souboj souboj = new Souboj(
                slabyHrac,
                new ArrayList<>(List.of(prvniNepritel, druhyNepritel)),
                3
        );

        String vysledek = souboj.ukonciTah();

        // První nepřítel Daniela zabije.
        assertEquals(0, slabyHrac.getZdravi());

        // Druhý nepřítel už nesmí zaútočit.
        assertEquals(5, druhyNepritel.getVzdalenost());

        // Hra nesmí oznámit začátek dalšího hráčova tahu.
        assertTrue(vysledek.contains("Konec hry."));
        assertFalse(vysledek.contains("Začíná tvůj tah."));
    }

    @Test
    void vojakUtociNaHraceZDalky() {
        NPC vojak = new NPC(
                "Voják",
                TypNPC.VOJAK,
                100,
                100,
                5,
                500,
                5
        );

        vojak.udelejTah(hrac);

        assertEquals(
            Math.max(0, 20 - Predmet.VRHACI_NUZ.getSilaUcinku()),
            hrac.getZdravi()
        );

        assertEquals(20, vojak.getVzdalenost());
    }

    @Test
    void renegatUtociNaHraceZDalky() {
        NPC renegat = new NPC(
                "Renegát",
                TypNPC.RENEGAT,
                100,
                100,
                5,
                500,
                5
        );

        renegat.udelejTah(hrac);

        assertEquals(
            Math.max(0, 20 - Predmet.VRHACI_NUZ.getSilaUcinku()),
            hrac.getZdravi()
        );

        assertEquals(20, renegat.getVzdalenost());
    }

    @Test
    void beznyNepritelSeNejprvePriblizi() {
        NPC nepritel = new NPC(
                "Výběrčí daní",
                TypNPC.NEPRATEL,
                100,
                100,
                5,
                50,
                5
        );

        nepritel.udelejTah(hrac);

        assertEquals(20, hrac.getZdravi());
        assertEquals(45, nepritel.getVzdalenost());
    }

    @Test
    void posileniNezvysiAkcniBodyNadSest() {
        hrac.pridejPredmet(Predmet.LYSOHLAVKA, 1);
        Souboj souboj = soubojS(nepritelSeZdravim(100, 10));

        souboj.posilit();

        assertTrue(souboj.vypsatStav().contains("Akční body: 6"));
        assertEquals(0, hrac.pocetPredmetu(Predmet.LYSOHLAVKA));
    }

    @Test
    void posileniPriPetiBodechDoplniPouzeJedenBod() {
        hrac.pridejPredmet(Predmet.LYSOHLAVKA, 1);
        Souboj souboj = new Souboj(
                hrac,
                new ArrayList<>(List.of(nepritelSeZdravim(100, 10))),
                5
        );

        souboj.posilit();

        assertTrue(souboj.vypsatStav().contains("Akční body: 6"));
    }

    @Test
    void bezLysohlavkySeAkcniBodyNezmeni() {
        Souboj souboj = soubojS(nepritelSeZdravim(100, 10));

        souboj.posilit();

        assertTrue(souboj.vypsatStav().contains("Akční body: 3"));
    }

    @Test
    void konstruktorNedovoliViceNezSestAkcnichBodu() {
        Souboj souboj = new Souboj(
                hrac,
                new ArrayList<>(List.of(nepritelSeZdravim(100, 10))),
                10
        );

        assertTrue(souboj.vypsatStav().contains("Akční body: 6"));
    }

    @Test
    void bombaSeNespotrebujePokudJeNepritelMimoDosah() {
        hrac.pridejPredmet(Predmet.TRUBKOVA_BOMBA, 1);

        NPC nepritel = nepritelSeZdravim(100, 100);
        Souboj souboj = soubojS(nepritel);

        souboj.bum();

        assertEquals(1, hrac.pocetPredmetu(Predmet.TRUBKOVA_BOMBA));
        assertTrue(souboj.vypsatStav().contains("Akční body: 3"));
        assertEquals(100, nepritel.getZdravi());
    }

    @Test
    void bombaSeNespotrebujePokudNeexistujeZivyNepritel() {
        hrac.pridejPredmet(Predmet.TRUBKOVA_BOMBA, 1);

        NPC nepritel = nepritelSeZdravim(0, 10);
        Souboj souboj = soubojS(nepritel);

        souboj.bum();

        assertEquals(1, hrac.pocetPredmetu(Predmet.TRUBKOVA_BOMBA));
        assertTrue(souboj.vypsatStav().contains("Akční body: 3"));
    }

    @Test
    void bombaSeSpotrebujePriZasahuNepritele() {
        hrac.pridejPredmet(Predmet.TRUBKOVA_BOMBA, 1);

        NPC nepritel = nepritelSeZdravim(100, 10);

        Souboj souboj = new Souboj(hrac, new ArrayList<>(List.of(nepritel)), 4);

        souboj.bum();

        assertEquals(0, hrac.pocetPredmetu(Predmet.TRUBKOVA_BOMBA));
        assertEquals(100 - Predmet.TRUBKOVA_BOMBA.getSilaUcinku(),
                nepritel.getZdravi());

        assertTrue(souboj.vypsatStav().contains("Akční body: 1"));
    }


    @Test
    void utokKukriRozlisiNeplatnyCil() {
        Souboj souboj = soubojS(nepritelSeZdravim(40, 10));

        assertTrue(souboj.uderit(5).contains("Neplatný cíl"));
    }

    @Test
    void utokKukriRozlisiNedostatekAkcnichBodu() {
        Souboj souboj = new Souboj(
                hrac,
                new ArrayList<>(List.of(nepritelSeZdravim(40, 10))),
                1
        );

        assertTrue(souboj.uderit(0).contains("Nemáš dostatek akčních bodů"));
    }

    @Test
    void vrzeniNozeRozlisiChybejiciVybaveni() {
        Souboj souboj = soubojS(nepritelSeZdravim(40, 10));

        assertTrue(souboj.vrhnout(0).contains("Nemáš žádný vrhací nůž."));
    }

    @Test
    void vrzeniNozeRozlisiNedostatekAkcnichBodu() {
        hrac.pridejPredmet(Predmet.VRHACI_NUZ, 1);

        Souboj souboj = new Souboj(
                hrac,
                new ArrayList<>(List.of(nepritelSeZdravim(40, 10))),
                0
        );

        assertTrue(souboj.vrhnout(0).contains("Nemáš dostatek akčních bodů"));
        assertEquals(1, hrac.pocetPredmetu(Predmet.VRHACI_NUZ));
    }

    @Test
    void bombaRozlisiChybejiciVybaveni() {
        Souboj souboj = soubojS(nepritelSeZdravim(100, 10));

        assertTrue(souboj.bum().contains("Nemáš žádnou trubkovou bombu."));
    }

    @Test
    void bombaRozlisiNedostatekAkcnichBodu() {
        hrac.pridejPredmet(Predmet.TRUBKOVA_BOMBA, 1);

        Souboj souboj = new Souboj(
                hrac,
                new ArrayList<>(List.of(nepritelSeZdravim(100, 10))),
                2
        );

        assertTrue(souboj.bum().contains("Nemáš dostatek akčních bodů"));
        assertEquals(1, hrac.pocetPredmetu(Predmet.TRUBKOVA_BOMBA));
    }

    
    @Test
    void nepritelVypiseInformaciOPriblizeni() {
        NPC nepritel = nepritelSeZdravim(40, 10);
        Souboj souboj = soubojS(nepritel);

        String vysledek = souboj.ukonciTah();

        assertTrue(vysledek.contains("Protivník se přiblížil"));
        assertTrue(vysledek.contains("10 -> 5"));
        assertEquals(5, nepritel.getVzdalenost());
    }

    @Test
    void nepritelVypiseInformaciOVzdaleni() {
        NPC nepritel = nepritelSeZdravim(40, 5);
        Souboj souboj = soubojS(nepritel);

        String vysledek = souboj.ukonciTah();

        assertTrue(vysledek.contains("Protivník se vzdálil"));
        assertTrue(vysledek.contains("5 -> 20"));
        assertEquals(20, nepritel.getVzdalenost());
    }



    private Souboj soubojS(NPC... nepratele) {
        return new Souboj(hrac, new ArrayList<>(List.of(nepratele)), 3);
    }

    private NPC nepritelSeZdravim(int zdravi, int vzdalenost) {
        return new NPC("Protivník", TypNPC.NEPRATEL, zdravi, zdravi, 2, vzdalenost, 5);
    }
}
