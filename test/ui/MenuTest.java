package ui;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertTrue;

class MenuTest {
    private final PrintStream puvodniVystup = System.out;

    @AfterEach
    void obnovVystup() {
        System.setOut(puvodniVystup);
    }

    @Test
    void menuZobraziNapoveduInformaceNeplatnouVolbuAUkonciSe() {
        String vstup = String.join("\n", "3", "4", "99", "5") + "\n";
        Menu menu = new Menu(new Scanner(vstup));
        ByteArrayOutputStream vystup = presmerujVystup();

        menu.spust();

        String text = vystup.toString(StandardCharsets.UTF_8);
        assertTrue(text.contains("DANIELOVO DOBRODRUŽSTVÍ"));
        assertTrue(text.contains("Cíl: Získat potraviny v obchodě a vrátit se domů."));
        assertTrue(text.contains("Vývojáři:"));
        assertTrue(text.contains("Neplatná volba. Zadej číslo od 1 do 5."));
        assertTrue(text.contains("Děkujeme za hraní!"));
    }

    @Test
    void menuSpustiNovouHruAPoNavratuSeUkonci() {
        String vstup = String.join("\n", "1", "konec", "5") + "\n";
        Menu menu = new Menu(new Scanner(vstup));
        ByteArrayOutputStream vystup = presmerujVystup();

        menu.spust();

        String text = vystup.toString(StandardCharsets.UTF_8);
        assertTrue(text.contains("PROLOG"));
        assertTrue(text.contains("DOBRODRUŽSTVÍ PŘERUŠENO"));
        assertTrue(text.contains("Děkujeme za hraní!"));
    }

    @Test
    void menuSeBezpecneUkonciPriPrazdnemVstupu() {
        Menu menu = new Menu(new Scanner(""));
        ByteArrayOutputStream vystup = presmerujVystup();

        menu.spust();

        assertTrue(vystup.toString(StandardCharsets.UTF_8).contains("Zadej možnost:"));
    }

    private ByteArrayOutputStream presmerujVystup() {
        ByteArrayOutputStream vystup = new ByteArrayOutputStream();
        System.setOut(new PrintStream(vystup, true, StandardCharsets.UTF_8));
        return vystup;
    }
}
