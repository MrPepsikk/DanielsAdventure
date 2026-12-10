package postavy;

import mapa.Lokace;
import mapa.Sektor;
import org.junit.jupiter.api.Test;
import predmety.Predmet;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PoziceHraceContractTest {
    @Test
    void vyzadujeNeNullLokaciPriVytvoreni() {
        assertThrows(IllegalArgumentException.class,
                () -> new Hrac("Daniel", 20, 20, new HashMap<>(), null, 1));
    }

    @Test
    void vyzadujeSektorVRozsahuLokacePriVytvoreni() {
        Lokace lokace = lokace("Les", 2);

        assertThrows(IllegalArgumentException.class,
                () -> new Hrac("Daniel", 20, 20, new HashMap<>(), lokace, 0));
        assertThrows(IllegalArgumentException.class,
                () -> new Hrac("Daniel", 20, 20, new HashMap<>(), lokace, 3));
    }

    @Test
    void zmenaSektoruOdmitaHodnotuMimoRozsah() {
        Hrac hrac = new Hrac("Daniel", 20, 20, new HashMap<>(), lokace("Les", 2), 1);

        assertThrows(IllegalArgumentException.class, () -> hrac.setAktualniSektor(0));
        assertThrows(IllegalArgumentException.class, () -> hrac.setAktualniSektor(3));
        assertEquals(1, hrac.getAktualniSektor());
    }

    @Test
    void pouzivaCeskeNazvyMetodProAktualniPozici() throws ReflectiveOperationException {
        Method getLokace = Hrac.class.getMethod("getAktualniLokace");
        Method setLokace = Hrac.class.getMethod("setAktualniLokace", Lokace.class);
        Method getSektor = Hrac.class.getMethod("getAktualniSektor");
        Method setSektor = Hrac.class.getMethod("setAktualniSektor", int.class);

        assertEquals(Lokace.class, getLokace.getReturnType());
        assertEquals(void.class, setLokace.getReturnType());
        assertEquals(int.class, getSektor.getReturnType());
        assertEquals(void.class, setSektor.getReturnType());
        assertTrue(List.of(Hrac.class.getMethods()).stream()
                .noneMatch(method -> method.getName().equals("getAcctualLokace")
                        || method.getName().equals("getActualSector")
                        || method.getName().equals("setAcctualLokace")
                        || method.getName().equals("setActualSector")));
    }

    private Lokace lokace(String nazev, int pocetSektoru) {
        ArrayList<Sektor> sektory = new ArrayList<>();
        for (int i = 0; i < pocetSektoru; i++) {
            sektory.add(new Sektor(new HashMap<Predmet, Integer>(), new ArrayList<>()));
        }
        return new Lokace(nazev, sektory);
    }
}
