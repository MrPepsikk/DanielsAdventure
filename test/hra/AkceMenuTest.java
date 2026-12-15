package hra;

import mapa.Lokace;
import mapa.Sektor;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import postavy.Hrac;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertTrue;

class AkceMenuTest {
    private final PrintStream puvodniVystup = System.out;

    @AfterEach
    void obnovVystup() {
        System.setOut(puvodniVystup);
    }

    @Test
    void zustaneVNabidceAkciDokudHracNeZvoliVratit() {
        Lokace lokace = new Lokace("Test",
                new ArrayList<>(List.of(new Sektor(new HashMap<>(), new ArrayList<>()))));
        Hrac hrac = new Hrac("Daniel", 20, 20, new HashMap<>(), lokace, 1);
        HerniLogika hra = new HerniLogika(hrac, new ArrayList<>(List.of(lokace)),
                new Scanner("napoveda\nnapoveda\nvratit\n"));
        ByteArrayOutputStream vystup = new ByteArrayOutputStream();
        System.setOut(new PrintStream(vystup, true, StandardCharsets.UTF_8));

        hra.akce();

        String text = vystup.toString(StandardCharsets.UTF_8);
        assertTrue(text.indexOf("jit_dal -") != -1);
        assertTrue(text.indexOf("jit_dal -") != text.lastIndexOf("jit_dal -"),
                "V nabídce akcí mají jít provést opakované příkazy před návratem.");
    }
}
