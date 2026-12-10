package ukladani;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.node.ObjectNode;
import mapa.Lokace;
import postavy.Hrac;
import predmety.Predmet;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class Uloziste {
    private static final ObjectMapper JSON = new ObjectMapper()
            .enable(JsonParser.Feature.STRICT_DUPLICATE_DETECTION)
            .enable(SerializationFeature.INDENT_OUTPUT)
            .enable(com.fasterxml.jackson.databind.DeserializationFeature.FAIL_ON_TRAILING_TOKENS);

    private final Path kamSeUlozilo;

    public Uloziste() {
        this(Path.of(System.getProperty("user.home"), ".daniels-adventure", "uloziste.json"));
    }

    public Uloziste(Path kamSeUlozilo) {
        this.kamSeUlozilo = Objects.requireNonNull(
                kamSeUlozilo, "Cesta k uložené pozici nesmí být null.");
    }

    public void uloz(Hrac hrac) {
        Objects.requireNonNull(hrac, "Hráč nesmí být null.");
        ObjectNode pozice = JSON.createObjectNode();
        pozice.put("zdravi", hrac.getZdravi());
        pozice.put("lokace", hrac.getAktualniLokace().toString());
        pozice.put("sektor", hrac.getAktualniSektor());

        ObjectNode inventar = pozice.putObject("inventar");
        Map<Predmet, Integer> hracuvInventar = hrac.getInventar();
        for (Predmet predmet : Predmet.values()) {
            inventar.put(predmet.name(), hracuvInventar.getOrDefault(predmet, 0));
        }

        Path cil = kamSeUlozilo.toAbsolutePath().normalize();
        Path docasnySoubor = null;
        try {
            Files.createDirectories(cil.getParent());
            docasnySoubor = Files.createTempFile(cil.getParent(), "uloziste-", ".tmp");
            Files.writeString(docasnySoubor, JSON.writeValueAsString(pozice), StandardCharsets.UTF_8);
            Files.move(docasnySoubor, cil, StandardCopyOption.ATOMIC_MOVE,
                    StandardCopyOption.REPLACE_EXISTING);
            System.out.println("Pozice byla uložena do souboru " + cil + ".");
        } catch (IOException e) {
            System.out.println("Uložení se nezdařilo: " + e.getMessage());
        } finally {
            if (docasnySoubor != null) {
                try {
                    Files.deleteIfExists(docasnySoubor);
                } catch (IOException e) {
                    System.out.println("Dočasný soubor se nepodařilo odstranit: " + e.getMessage());
                }
            }
        }
    }

    public void uloz(Hrac hrac, Map<Predmet, Integer> ignorovanyInventar) {
        uloz(hrac);
    }

    public boolean nacti(Hrac hrac, List<Lokace> lokace) {
        try {
            JsonNode pozice = JSON.readTree(Files.readString(kamSeUlozilo, StandardCharsets.UTF_8));
            if (pozice == null || !pozice.isObject()) {
                throw new IllegalArgumentException("Uložená pozice musí být JSON objekt.");
            }

            int zdravi = celeCislo(pozice.get("zdravi"), "zdraví");
            JsonNode uzelLokace = pozice.get("lokace");
            if (uzelLokace == null || !uzelLokace.isTextual()) {
                throw new IllegalArgumentException("Neplatný název lokace.");
            }
            String nazevLokace = uzelLokace.textValue();
            int sektor = celeCislo(pozice.get("sektor"), "sektor");

            if (zdravi < 0 || zdravi > hrac.getMaximalniZdravi()) {
                throw new IllegalArgumentException("Neplatné zdraví hráče.");
            }
            Lokace cilovaLokace = lokace.stream()
                    .filter(l -> l.toString().equals(nazevLokace))
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("Neplatná lokace."));
            if (sektor < 1 || sektor > cilovaLokace.getPocetSektoru()) {
                throw new IllegalArgumentException("Neplatný sektor.");
            }

            JsonNode ulozenyInventar = pozice.get("inventar");
            if (ulozenyInventar == null || !ulozenyInventar.isObject()) {
                throw new IllegalArgumentException("Inventář musí být JSON objekt.");
            }
            HashMap<Predmet, Integer> novyInventar = new HashMap<>();
            for (Predmet predmet : Predmet.values()) {
                JsonNode pocetNode = ulozenyInventar.get(predmet.name());
                if (pocetNode != null) {
                    int pocet = celeCislo(pocetNode, "počet předmětu " + predmet);
                    if (pocet < 0) {
                        throw new IllegalArgumentException("Neplatný počet předmětů: " + predmet);
                    }
                    if (pocet > 0) {
                        novyInventar.put(predmet, pocet);
                    }
                }
            }

            int rozdil = zdravi - hrac.getZdravi();
            if (rozdil > 0) {
                hrac.priberZdravi(rozdil);
            } else if (rozdil < 0) {
                hrac.uberZdravi(-rozdil);
            }
            hrac.setAktualniLokace(cilovaLokace);
            hrac.setAktualniSektor(sektor);
            hrac.setInventar(novyInventar);

            System.out.println("Pozice byla načtena ze souboru " + kamSeUlozilo + ".");
            return true;
        } catch (IOException | RuntimeException e) {
            System.out.println("Načtení pozice se nezdařilo: " + e.getMessage());
            return false;
        }
    }

    private int celeCislo(JsonNode uzel, String popis) {
        if (uzel == null || !uzel.isIntegralNumber() || !uzel.canConvertToInt()) {
            throw new IllegalArgumentException("Neplatná hodnota: " + popis + ".");
        }
        return uzel.intValue();
    }
}
