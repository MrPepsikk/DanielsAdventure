package prikazy;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/** Registruje příkazy, vyhledává je podle názvu a ověřuje počet parametrů. */
public class SpravcePrikazu {
    // LinkedHashMap zachovává pořadí registrace při výpisu nápovědy.
    private final Map<String, IPrikaz> prikazy = new LinkedHashMap<>();

    public void zaregistruj(IPrikaz prikaz) {
        String nazev = prikaz.getNazev().toLowerCase(Locale.ROOT);
        if (prikazy.putIfAbsent(nazev, prikaz) != null) {
            throw new IllegalArgumentException("Příkaz již existuje: " + nazev);
        }
    }

    public void proved(String vstup) {
        if (vstup == null || vstup.isBlank()) {
            System.out.println("Zadej příkaz, kterým chceš pokračovat.");
            return;
        }

        String[] casti = vstup.trim().split("\\s+");
        IPrikaz prikaz = prikazy.get(casti[0].toLowerCase(Locale.ROOT));
        if (prikaz == null) {
            System.out.println("Tento příkaz neznám. Napiš 'napoveda' a zobrazí se dostupné možnosti.");
            return;
        }

        String[] parametry = Arrays.copyOfRange(casti, 1, casti.length);
        if (parametry.length != prikaz.getPocetParametru()) {
            System.out.println("Nesprávné použití. Očekává se: " + prikaz.getPouziti());
            return;
        }

        // Polymorfismus: správce neřeší, který konkrétní příkaz vykonává.
        prikaz.proved(parametry);
    }

    public String vypisPrikazy() {
        return String.join(", ", prikazy.keySet());
    }

    public void vypisNapovedu() {
        for (IPrikaz prikaz : prikazy.values()) {
            System.out.println(prikaz.getPouziti() + " - " + prikaz.getPopis());
        }
    }
}
