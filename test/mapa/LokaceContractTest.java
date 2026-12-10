package mapa;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LokaceContractTest {
    @Test
    void odmitneNullSeznamSektoru() {
        assertThrows(IllegalArgumentException.class, () -> new Lokace("Les", null));
    }

    @Test
    void odmitneLokaciBezSektoru() {
        assertThrows(IllegalArgumentException.class,
                () -> new Lokace("Les", new ArrayList<>()));
    }

    @Test
    void konstruktorPrijimaRozhraniList() {
        boolean prijimaList = false;
        for (Constructor<?> constructor : Lokace.class.getConstructors()) {
            Class<?>[] parametry = constructor.getParameterTypes();
            if (parametry.length == 2
                    && parametry[0] == String.class
                    && parametry[1] == List.class) {
                prijimaList = true;
                break;
            }
        }

        assertTrue(prijimaList, "Lokace má přijímat List<Sektor>, ne konkrétní ArrayList.");
    }
}
