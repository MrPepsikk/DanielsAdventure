package mapa;

import org.junit.jupiter.api.Test;
import postavy.Hrac;
import postavy.NPC;
import postavy.TypNPC;
import predmety.Predmet;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SektorContractTest {
    @Test
    void kopirujeMapuPredmetuPriVytvoreni() {
        HashMap<Predmet, Integer> predmety = new HashMap<>();
        predmety.put(Predmet.PIVO, 2);
        Sektor sektor = new Sektor(predmety, new ArrayList<>());
        predmety.put(Predmet.PIVO, 9);
        Hrac hrac = hracProTest();

        sektor.sebratPredmety(hrac);

        assertEquals(2, hrac.pocetPredmetu(Predmet.PIVO));
    }

    @Test
    void kopirujeSeznamNpcPriVytvoreni() {
        NPC npc = npc();
        ArrayList<NPC> npcs = new ArrayList<>(List.of(npc));
        Sektor sektor = new Sektor(new HashMap<>(), npcs);
        npcs.clear();
        ArrayList<NPC> vysledek = new ArrayList<>();

        sektor.getNpcs(vysledek);

        assertEquals(List.of(npc), vysledek);
    }

    @Test
    void odmitneNullNpc() {
        ArrayList<NPC> npcs = new ArrayList<>();
        npcs.add(null);

        org.junit.jupiter.api.Assertions.assertThrows(IllegalArgumentException.class,
                () -> new Sektor(new HashMap<>(), npcs));
    }

    @Test
    void konstruktorPrijimaRozhraniMapAList() {
        boolean prijimaRozhrani = false;
        for (Constructor<?> constructor : Sektor.class.getConstructors()) {
            Class<?>[] parametry = constructor.getParameterTypes();
            if (parametry.length == 2
                    && parametry[0] == Map.class
                    && parametry[1] == List.class) {
                prijimaRozhrani = true;
                break;
            }
        }

        assertTrue(prijimaRozhrani, "Sektor má přijímat Map a List, ne konkrétní implementace.");
    }

    @Test
    void getNpcsVraciSeznamBezPredavanehoVystupnihoParametru() {
        Method getter = null;
        try {
            getter = Sektor.class.getMethod("getNpcs");
        } catch (NoSuchMethodException ignored) {
            // Ověření níže vypíše srozumitelné selhání, pokud metoda chybí.
        }

        assertTrue(getter != null, "Sektor má poskytovat getNpcs() bez výstupního parametru.");
        assertTrue(List.class.isAssignableFrom(getter.getReturnType()),
                "getNpcs() má vracet rozhraní List.");
    }

    private Hrac hracProTest() {
        Lokace lokace = new Lokace("Test", new ArrayList<>(
                List.of(new Sektor(new HashMap<>(), new ArrayList<>()))));
        return new Hrac("Daniel", 20, 20, new HashMap<>(), lokace, 1);
    }

    private NPC npc() {
        return new NPC("Strážný", TypNPC.NEPRATEL, 10, 10, 1, 0, 1);
    }
}
