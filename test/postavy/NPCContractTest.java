package postavy;

import mapa.Lokace;
import mapa.Sektor;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class NPCContractTest {
    @Test
    void odmitneZapornouSiluaVzdalenosti() {
        assertThrows(IllegalArgumentException.class,
                () -> new NPC("Nepřítel", TypNPC.NEPRATEL, 10, 10, -1, 0, 0));
        assertThrows(IllegalArgumentException.class,
                () -> new NPC("Nepřítel", TypNPC.NEPRATEL, 10, 10, 1, -1, 0));
        assertThrows(IllegalArgumentException.class,
                () -> new NPC("Nepřítel", TypNPC.NEPRATEL, 10, 10, 1, 0, -1));
    }

    @Test
    void vojakMaKonfigurovatelnyUtokNaDalku() throws ReflectiveOperationException {
        Constructor<NPC> konstruktor = NPC.class.getConstructor(String.class, TypNPC.class,
                int.class, int.class, int.class, int.class, int.class, boolean.class);
        Lokace lokace = new Lokace("Tábor",
                new ArrayList<>(List.of(new Sektor(new HashMap<>(), new ArrayList<>()))));
        Hrac hrac = new Hrac("Daniel", 20, 20, new HashMap<>(), lokace, 1);
        NPC vojak = konstruktor.newInstance("Voják", TypNPC.NEPRATEL,
                40, 40, 4, 15, 5, true);

        vojak.udelejTah(hrac);

        assertEquals(16, hrac.getZdravi());
        assertEquals(15, vojak.getVzdalenost());
    }
}
