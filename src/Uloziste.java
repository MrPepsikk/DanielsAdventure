import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;

public class Uloziste {
    private String kamSeUlozilo = "uloziste.json";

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

        try (FileWriter writer = new FileWriter(kamSeUlozilo)) {
            writer.write(json.toString());
            System.out.println("Uloženo do " + kamSeUlozilo);
        } catch (IOException e) {
            System.out.println("Chyba při ukládání: " + e.getMessage());
        }
    }

    public void nacti(Hrac hrac, List<Lokace> lokace) {
        try {
            String text = Files.readString(Path.of(kamSeUlozilo));

            int zdravi = Integer.parseInt(najdiHodnotu(text, "\"zdravi\":"));
            String nazevLokace = najdiText(text, "\"lokace\":");
            int sektor = Integer.parseInt(najdiHodnotu(text, "\"sektor\":"));

            int rozdil = zdravi - hrac.getZdravi();
            if (rozdil > 0) {
                hrac.priberZdravi(rozdil);
            } else if (rozdil < 0) {
                hrac.uberZdravi(-rozdil);
            }

            for (Lokace l : lokace) {
                if (l.toString().equals(nazevLokace)) {
                    hrac.setAcctualLokace(l);
                    break;
                }
            }
            hrac.setActualSector(sektor);

            HashMap<Predmet, Integer> novyInventar = new HashMap<>();
            for (Predmet p : Predmet.values()) {
                String klic = "\"" + p.name() + "\":";
                if (text.contains(klic)) {
                    int pocet = Integer.parseInt(najdiHodnotu(text, klic));
                    if (pocet > 0) {
                        novyInventar.put(p, pocet);
                    }
                }
            }
            hrac.setInventar(novyInventar);

            System.out.println("Načteno ze " + kamSeUlozilo);
        } catch (Exception e) {
            System.out.println("Chyba při načítání: " + e.getMessage());
        }
    }

    private String najdiHodnotu(String text, String klic) {
        int start = text.indexOf(klic) + klic.length();
        int end = text.indexOf(",", start);
        if (end == -1) {
            end = text.indexOf("\n", start);
        }
        return text.substring(start, end).replace("}", "").trim();
    }

    private String najdiText(String text, String klic) {
        int start = text.indexOf(klic) + klic.length();
        int prvniUvozovka = text.indexOf("\"", start) + 1;
        int druhaUvozovka = text.indexOf("\"", prvniUvozovka);
        return text.substring(prvniUvozovka, druhaUvozovka);
    }
}