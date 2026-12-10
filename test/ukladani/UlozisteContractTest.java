package ukladani;

import mapa.Lokace;
import mapa.Sektor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import postavy.Hrac;
import predmety.Predmet;

import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermission;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Set;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UlozisteContractTest {
    @TempDir
    Path tempDir;

    @Test
    void uloziTextVUtf8() throws IOException {
        Path soubor = tempDir.resolve("pozice.json");
        Path javaExecutable = Path.of(System.getProperty("java.home"), "bin", "java");
        ProcessBuilder processBuilder = new ProcessBuilder(
                javaExecutable.toString(),
                "-Dfile.encoding=US-ASCII",
                "-cp",
                System.getProperty("java.class.path"),
                UlozisteEncodingProbe.class.getName(),
                soubor.toString());
        processBuilder.redirectErrorStream(true);
        Process process = processBuilder.start();
        boolean skoncil;
        try {
            skoncil = process.waitFor(Duration.ofSeconds(10).toMillis(),
                    java.util.concurrent.TimeUnit.MILLISECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("Čekání na testovací JVM bylo přerušeno.", e);
        }

        if (!skoncil) {
            process.destroyForcibly();
        }
        assertTrue(skoncil, "Testovací JVM se včas neukončila.");
        assertEquals(0, process.exitValue(), new String(process.getInputStream().readAllBytes(),
                StandardCharsets.UTF_8));

        String obsah = Files.readString(soubor, StandardCharsets.UTF_8);
        assertEquals("Český les", new ObjectMapper().readTree(obsah).get("lokace").textValue());
    }

    @Test
    void atomickyNahradiUlozenouPoziciKompletnymJsonem() throws IOException {
        Path adresar = Files.createDirectory(tempDir.resolve("read-only"));
        Path soubor = adresar.resolve("pozice.json");
        Uloziste uloziste = new Uloziste(soubor);
        uloziste.uloz(hrac("Les", 10, inventar(Predmet.PIVO, 1)),
                inventar(Predmet.PIVO, 1));
        try {
            Files.setPosixFilePermissions(soubor, Set.of(PosixFilePermission.OWNER_READ));
            uloziste.uloz(hrac("Obchod", 19, inventar(Predmet.KUKRI, 1)),
                    inventar(Predmet.KUKRI, 1));

            JsonNode novaPozice = new ObjectMapper().readTree(Files.readString(soubor));
            assertEquals(19, novaPozice.get("zdravi").intValue());
            assertEquals("Obchod", novaPozice.get("lokace").textValue());
            try (var soubory = Files.list(adresar)) {
                assertEquals(1, soubory.count(), "Po uložení nesmí zůstat dočasný soubor.");
            }
        } finally {
            Files.setPosixFilePermissions(soubor, Set.of(
                    PosixFilePermission.OWNER_READ,
                    PosixFilePermission.OWNER_WRITE));
        }
    }

    @Test
    void odmitneTextKteryNeniPlatnyJson() throws IOException {
        Path soubor = tempDir.resolve("poskozena.json");
        Files.writeString(soubor, """
                toto neni JSON
                "zdravi": 12,
                "lokace": "Les",
                "sektor": 1,
                "PIVO": 2
                """, StandardCharsets.UTF_8);
        Lokace les = lokace("Les");
        Hrac hrac = hrac(les, 20, inventar(Predmet.KUKRI, 1));

        boolean nacteno = new Uloziste(soubor).nacti(hrac, List.of(les));

        assertFalse(nacteno, "Neplatný JSON soubor se nesmí načíst jako platná pozice.");
        assertEquals(20, hrac.getZdravi());
        assertEquals(1, hrac.pocetPredmetu(Predmet.KUKRI));
    }

    @Test
    void ukladaInventarZHraceMistoNezavislePredaneMapy() throws IOException {
        Path soubor = tempDir.resolve("pozice.json");
        Hrac hrac = hrac("Les", 20, inventar(Predmet.PIVO, 3));

        new Uloziste(soubor).uloz(hrac, inventar(Predmet.KUKRI, 7));

        JsonNode pozice = new ObjectMapper().readTree(Files.readString(soubor, StandardCharsets.UTF_8));
        assertEquals(3, pozice.get("inventar").get("PIVO").intValue());
        assertEquals(0, pozice.get("inventar").get("KUKRI").intValue());
    }

    @Test
    void vychoziCestaKPoziciJeAbsolutni() throws ReflectiveOperationException {
        Uloziste uloziste = new Uloziste();
        Field cesta = Uloziste.class.getDeclaredField("kamSeUlozilo");
        cesta.setAccessible(true);

        assertTrue(((Path) cesta.get(uloziste)).isAbsolute(),
                "Výchozí cesta k pozici nemá záviset na pracovním adresáři.");
    }

    private Hrac hrac(String nazevLokace, int zdravi, HashMap<Predmet, Integer> inventar) {
        return hrac(lokace(nazevLokace), zdravi, inventar);
    }

    private Hrac hrac(Lokace lokace, int zdravi, HashMap<Predmet, Integer> inventar) {
        return new Hrac("Daniel", zdravi, 20, inventar, lokace, 1);
    }

    private Lokace lokace(String nazev) {
        return new Lokace(nazev, new ArrayList<>(
                List.of(new Sektor(new HashMap<>(), new ArrayList<>()))));
    }

    private HashMap<Predmet, Integer> inventar(Predmet predmet, int pocet) {
        HashMap<Predmet, Integer> inventar = new HashMap<>();
        inventar.put(predmet, pocet);
        return inventar;
    }
}
