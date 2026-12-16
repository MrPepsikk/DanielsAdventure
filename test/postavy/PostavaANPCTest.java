package postavy;

import mapa.Lokace;
import mapa.Sektor;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PostavaANPCTest {

    @Test
    void zdraviSeOmezujeRozsahemAIgnorujeZaporneHodnoty() {
        NPC npc = new NPC("Voják", TypNPC.NEPRATEL, 15, 20, 4, 15, 15);

        npc.uberZdravi(-10);
        assertEquals(15, npc.getZdravi());

        npc.uberZdravi(100);
        assertEquals(0, npc.getZdravi());

        npc.priberZdravi(-5);
        assertEquals(0, npc.getZdravi());

        npc.priberZdravi(50);
        assertEquals(20, npc.getZdravi());
    }

    @Test
    void npcOdmitaNullTyp() {
        assertThrows(NullPointerException.class,
                () -> new NPC("Chyba", null, 10, 10, 2, 10, 5));
    }

    @Test
    void npcSePribliziKdyzJeMimoDosahUtoku() {
        Hrac hrac = vytvorHrace(20);
        NPC npc = new NPC("Výběrčí daní", TypNPC.NEPRATEL, 20, 20, 2, 12, 5);

        npc.udelejTah(hrac);

        assertEquals(7, npc.getVzdalenost());
        assertEquals(20, hrac.getZdravi());
    }

    @Test
    void npcZautociAOdskociNaVzdalenostDvacet() {
        Hrac hrac = vytvorHrace(20);
        NPC npc = new NPC("Voják", TypNPC.NEPRATEL, 40, 40, 4, 15, 15);

        npc.udelejTah(hrac);

        assertEquals(16, hrac.getZdravi());
        assertEquals(20, npc.getVzdalenost());
    }

    @Test
    void mrtveNpcNeudelaTah() {
        Hrac hrac = vytvorHrace(20);
        NPC npc = new NPC("Voják", TypNPC.NEPRATEL, 0, 40, 4, 5, 15);

        npc.udelejTah(hrac);

        assertEquals(20, hrac.getZdravi());
        assertEquals(5, npc.getVzdalenost());
    }

    private Hrac vytvorHrace(int zdravi) {
        Lokace lokace = new Lokace("Test",
                new ArrayList<>(List.of(new Sektor(new HashMap<>(), new ArrayList<>()))));
        return new Hrac("Daniel", zdravi, 20, new HashMap<>(), lokace, 1);
    }
}
