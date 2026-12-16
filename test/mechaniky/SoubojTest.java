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
    void utokNaNeplatnyCilNeboMrtvehoNepriteleNeubereBodyAniNuz() {
        hrac.pridejPredmet(Predmet.VRHACI_NUZ, 1);
        NPC mrtvy = nepritelSeZdravim(0, 10);
        NPC zivy = nepritelSeZdravim(40, 10);
        Souboj souboj = soubojS(mrtvy, zivy);

        assertTrue(souboj.uderit(-1).contains("Útok se nezdařil"));
        assertTrue(souboj.uderit(5).contains("Útok se nezdařil"));
        assertTrue(souboj.uderit(0).contains("už byl poražen"));

        assertTrue(souboj.vrhnout(-1).contains("nepodařilo použít"));
        assertTrue(souboj.vrhnout(5).contains("nepodařilo použít"));
        assertTrue(souboj.vrhnout(0).contains("už byl poražen"));

        assertEquals(1, hrac.pocetPredmetu(Predmet.VRHACI_NUZ));
        assertTrue(souboj.vypsatStav().contains("Akční body: 3"));
        assertFalse(souboj.vypsatStav().contains("0: Protivník"));
        assertTrue(souboj.vypsatStav().contains("1: Protivník"));
    }

    @Test
    void vrhnutiBezNozeNeboMimoDosahNespotrebujeZasobyAniBody() {
        NPC blizky = nepritelSeZdravim(40, 20);
        Souboj bezNoze = soubojS(blizky);
        assertTrue(bezNoze.vrhnout(0).contains("nepodařilo použít"));

        hrac.pridejPredmet(Predmet.VRHACI_NUZ, 1);
        NPC daleky = nepritelSeZdravim(40, 1001);
        Souboj mimoDosah = soubojS(daleky);
        assertTrue(mimoDosah.vrhnout(0).contains("je mimo dosah"));
        assertEquals(1, hrac.pocetPredmetu(Predmet.VRHACI_NUZ));
        assertTrue(mimoDosah.vypsatStav().contains("Akční body: 3"));
    }

    @Test
    void bombaPoskodiVsechnyZiveNeprateleVDosahuASpotrebujeTriAkcniBody() {
        hrac.pridejPredmet(Predmet.TRUBKOVA_BOMBA, 1);
        NPC blizky1 = nepritelSeZdravim(100, 15);
        NPC blizky2 = nepritelSeZdravim(60, 80);
        NPC daleky = nepritelSeZdravim(50, 81);
        Souboj souboj = soubojS(blizky1, blizky2, daleky);

        String vysledek = souboj.bum();

        assertTrue(vysledek.contains("Hodil jsi trubkovou bombu!"));
        assertTrue(vysledek.contains("TAH NEPŘÁTEL"));
        assertEquals(20, blizky1.getZdravi());
        assertEquals(0, blizky2.getZdravi());
        assertEquals(50, daleky.getZdravi());
        assertEquals(0, hrac.pocetPredmetu(Predmet.TRUBKOVA_BOMBA));
        assertTrue(souboj.vypsatStav().contains("Akční body: 3"));
    }

    @Test
    void bombaBezZasobNeboBezBoduSeNepouzije() {
        NPC nepritel = nepritelSeZdravim(40, 10);
        Souboj souboj = soubojS(nepritel);
        assertTrue(souboj.bum().contains("Bombu se nepodařilo použít"));

        hrac.pridejPredmet(Predmet.TRUBKOVA_BOMBA, 1);
        Souboj maloBodu = new Souboj(hrac, new ArrayList<>(List.of(nepritel)), 2);
        assertTrue(maloBodu.bum().contains("Bombu se nepodařilo použít"));
        assertEquals(1, hrac.pocetPredmetu(Predmet.TRUBKOVA_BOMBA));
    }

    @Test
    void vylecitAPosilitPracujiSInventaremAZdravim() {
        Souboj souboj = soubojS(nepritelSeZdravim(40, 10));

        assertTrue(souboj.vylecit().contains("Máš plné zdraví"));
        hrac.uberZdravi(12);
        assertEquals("Nemáš žádné pivo.", souboj.vylecit());

        hrac.pridejPredmet(Predmet.PIVO, 1);
        assertTrue(souboj.vylecit().contains("8 -> 18"));
        assertEquals(18, hrac.getZdravi());
        assertEquals(0, hrac.pocetPredmetu(Predmet.PIVO));

        assertEquals("Nemáš žádnou lysohlávku.", souboj.posilit());
        hrac.pridejPredmet(Predmet.LYSOHLAVKA, 1);
        assertTrue(souboj.posilit().contains("3 -> 23"));
        assertEquals(0, hrac.pocetPredmetu(Predmet.LYSOHLAVKA));
        assertTrue(souboj.vypsatStav().contains("Akční body: 23"));
    }

    @Test
    void vyhnoutBezAkcnichBoduSelzeASmrtHraceUkonciSouboj() {
        NPC utocnik = new NPC("Boss", TypNPC.BOSS, 50, 50, 25, 5, 10);
        Souboj bezBodu = new Souboj(hrac, new ArrayList<>(List.of(utocnik)), 0);
        assertEquals("Nemáš dostatek akčních bodů.", bezBodu.vyhnout());

        Souboj souboj = soubojS(utocnik);
        souboj.ukonciTah();
        assertEquals(0, hrac.getZdravi());
        assertTrue(souboj.jeSoubojUkoncen());
    }

    @Test
    void vycerpaniAkcnichBoduAutomatickyUkonciTahKdyzNepritelZije() {
        hrac.pridejPredmet(Predmet.VRHACI_NUZ, 1);
        NPC nepritel = nepritelSeZdravim(100, 10);
        Souboj souboj = soubojS(nepritel);

        souboj.uderit(0);
        String druhyUtok = souboj.vrhnout(0);

        assertTrue(druhyUtok.contains("TAH NEPŘÁTEL"));
        assertEquals(5, nepritel.getVzdalenost());
        assertTrue(souboj.vypsatStav().contains("Akční body: 3"));
    }

    private Souboj soubojS(NPC... nepratele) {
        return new Souboj(hrac, new ArrayList<>(List.of(nepratele)), 3);
    }

    private NPC nepritelSeZdravim(int zdravi, int vzdalenost) {
        return new NPC("Protivník", TypNPC.NEPRATEL, zdravi, zdravi, 2, vzdalenost, 5);
    }
}
