package ukladani;

import postavy.Hrac;
import predmety.Predmet;
import mapa.Lokace;

import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;

public class Uloziste {
    private final Path kamSeUlozilo;

    public Uloziste() {
        this(Path.of("uloziste.json"));
    }

    public Uloziste(Path kamSeUlozilo) {
        this.kamSeUlozilo = Objects.requireNonNull(kamSeUlozilo, "Cesta k uložené pozici nesmí být null.");
    }

    public void uloz(Hrac hrac, HashMap<Predmet, Integer> inventar) {
        StringBuilder json = new StringBuilder();
        json.append("{\n");
        json.append("  \"zdravi\": ").append(hrac.getZdravi()).append(",\n");
        json.append("  \"lokace\": \"").append(hrac.getAcctualLokace()).append("\",\n");
        json.append("  \"sektor\": ").append(hrac.getActualSector()).append(",\n");
        json.append("  \"inventar\": {\n");

        Predmet[] predmety = Predmet.values();
        for (int i = 0; i < predmety.length; i++) {
            Predmet p = predmety[i];
            int pocet = inventar.getOrDefault(p, 0);
            json.append("    \"").append(p.name()).append("\": ").append(pocet);
            if (i < predmety.length - 1) {
                json.append(",");
            }
            json.append("\n");
        }

        json.append("  }\n");
        json.append("}");

        try (FileWriter writer = new FileWriter(kamSeUlozilo.toFile(), StandardCharsets.UTF_8)) {
            writer.write(json.toString());
            System.out.println("Pozice byla uložena do souboru " + kamSeUlozilo + ".");
        } catch (IOException e) {
            System.out.println("Uložení se nezdařilo: " + e.getMessage());
        }
    }

    /** Načte základní stav hráče. Při chybě jej ponechá beze změny. */
    public boolean nacti(Hrac hrac, List<Lokace> lokace) {
        try {
            String text = Files.readString(kamSeUlozilo);

            int zdravi = Integer.parseInt(najdiHodnotu(text, "\"zdravi\":"));
            String nazevLokace = najdiText(text, "\"lokace\":");
            int sektor = Integer.parseInt(najdiHodnotu(text, "\"sektor\":"));

            if (zdravi < 0 || zdravi > hrac.getMaximalniZdravi()) {
                throw new IllegalArgumentException("Neplatné zdraví hráče.");
            }
            Lokace cilovaLokace = null;
            for (Lokace l : lokace) {
                if (l.toString().equals(nazevLokace)) {
                    cilovaLokace = l;
                    break;
                }
            }
            if (cilovaLokace == null || sektor < 1 || sektor > cilovaLokace.getPocetSektoru()) {
                throw new IllegalArgumentException("Neplatná lokace nebo sektor.");
            }

            HashMap<Predmet, Integer> novyInventar = new HashMap<>();
            for (Predmet p : Predmet.values()) {
                String klic = "\"" + p.name() + "\":";
                if (text.contains(klic)) {
                    int pocet = Integer.parseInt(najdiHodnotu(text, klic));
                    if (pocet < 0) {
                        throw new IllegalArgumentException("Neplatný počet předmětů: " + p);
                    }
                    if (pocet > 0) {
                        novyInventar.put(p, pocet);
                    }
                }
            }

            // Teprve po ověření všech hodnot změníme hráče.
            int rozdil = zdravi - hrac.getZdravi();
            if (rozdil > 0) {
                hrac.priberZdravi(rozdil);
            } else if (rozdil < 0) {
                hrac.uberZdravi(-rozdil);
            }
            hrac.setAcctualLokace(cilovaLokace);
            hrac.setActualSector(sektor);
            hrac.setInventar(novyInventar);

            System.out.println("Pozice byla načtena ze souboru " + kamSeUlozilo + ".");
            return true;
        } catch (IOException | RuntimeException e) {
            System.out.println("Načtení pozice se nezdařilo: " + e.getMessage());
            return false;
        }
    }

    private String najdiHodnotu(String text, String klic) {
        int pozice = text.indexOf(klic);
        if (pozice < 0) {
            throw new IllegalArgumentException("Chybí klíč: " + klic);
        }
        int start = pozice + klic.length();
        int end = text.length();
        for (char oddelovac : new char[]{',', '}', '\n', '\r'}) {
            int index = text.indexOf(oddelovac, start);
            if (index != -1 && index < end) {
                end = index;
            }
        }
        return text.substring(start, end).trim();
    }

    private String najdiText(String text, String klic) {
        int pozice = text.indexOf(klic);
        if (pozice < 0) {
            throw new IllegalArgumentException("Chybí klíč: " + klic);
        }
        int start = pozice + klic.length();
        int prvniUvozovka = text.indexOf("\"", start);
        if (prvniUvozovka < 0) {
            throw new IllegalArgumentException("Neplatná textová hodnota u klíče: " + klic);
        }
        int druhaUvozovka = text.indexOf("\"", prvniUvozovka + 1);
        if (druhaUvozovka < 0) {
            throw new IllegalArgumentException("Neukončený text u klíče: " + klic);
        }
        return text.substring(prvniUvozovka + 1, druhaUvozovka);
    }
}
