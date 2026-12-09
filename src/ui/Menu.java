package ui;

import hra.Main;

import hra.HerniLogika;

import java.util.Scanner;

/** Hlavní menu řídí spuštění, načtení a opakování jednotlivých her. */
public class Menu {
    private final Scanner scanner;

    public Menu(Scanner scanner) {
        this.scanner = scanner;
    }

    public void spust() {
        while (true) {
            vypisMenu();
            if (!scanner.hasNextLine()) {
                return;
            }

            switch (scanner.nextLine().trim()) {
                case "1" -> Main.vytvorHru(scanner).hra();
                case "2" -> nacistHru();
                case "3" -> vypisNapovedu();
                case "4" -> vypisInformace();
                case "5" -> {
                    System.out.println("Děkujeme za hraní!");
                    return;
                }
                default -> System.out.println("Neplatná volba. Zadej číslo od 1 do 5.");
            }
        }
    }

    private void vypisMenu() {
        System.out.println("""

                ===================================
                       DANIELOVO DOBRODRUŽSTVÍ
                ===================================
                1. Nová hra
                2. Načíst hru
                3. Nápověda
                4. Informace o hře
                5. Ukončit hru
                ===================================
                """);
        System.out.print("Zadej možnost: ");
    }

    private void nacistHru() {
        // Načtení nesmí používat objekty z předchozí rozehrané hry.
        HerniLogika hra = Main.vytvorHru(scanner);
        if (hra.nactiHru()) {
            hra.hra(false);
        }
        // Při chybě načítání se pouze znovu zobrazí hlavní menu.
    }

    private void vypisNapovedu() {
        System.out.println("""
                Cíl: Získat potraviny v obchodě a vrátit se domů.
                status   - zdraví a aktuální poloha
                inventar - předměty a léčení
                akce     - pohyb, průzkum, uložení a načtení hry
                napoveda - příkazy dostupné v aktuální nabídce
                konec    - návrat do hlavního menu bez automatického uložení

                V souboji se řiď zobrazenými příkazy a značkami nepřátel.
                Hru lze uložit mimo souboj příkazem akce, poté ulozit.
                Uložení zachycuje hráče, ne stav NPC a předmětů ve světě.
                """);
    }

    private void vypisInformace() {
        System.out.println("""
                Danielovo Dobrodružství - textová adventura v Javě.
                Vývojáři: Pavel Zenáhlík, Vojtěch Vízner, Jakub Hušek, David Topol.
                """);
    }
}
