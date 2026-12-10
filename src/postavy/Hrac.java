package postavy;

import mapa.Lokace;
import predmety.Predmet;
import java.util.Map;
import java.util.HashMap;
import java.util.stream.Collectors;

public class Hrac extends Postava {


    public Hrac(String jmeno, int zdravi, int maximalniZdravi, HashMap<Predmet, Integer> inventar, Lokace acctualLokace, int actualSector) {
        super(jmeno, zdravi, maximalniZdravi);
        if (acctualLokace == null || actualSector < 1
                || actualSector > acctualLokace.getPocetSektoru()) {
            throw new IllegalArgumentException("Neplatná počáteční lokace nebo sektor.");
        }
        if (inventar == null)
        {
            this.inventar = new HashMap<>();
        }
        else
        {
            this.inventar = new HashMap<>(inventar);
        }
        this.acctualLokace = acctualLokace;
        this.actualSector = actualSector;
    }

    //integer ne int
    private HashMap<Predmet,Integer> inventar;
    private Lokace acctualLokace;
    private int actualSector;

    public void pridejPredmet(Predmet vec, int pocet) {
        if (pocet <= 0) {
            throw new IllegalArgumentException("Počet musí být kladný.");
        }

        if (vec == null) {
            return;
        }

        inventar.put(vec, inventar.getOrDefault(vec, 0) + pocet);
    }


    public void odeberPredmet(Predmet vec, int pocet) {
        if (pocet <= 0) {
            throw new IllegalArgumentException("Počet musí být kladný.");
        }

        if (vec == null) {
            return;
        }

        int aktualniPocet = inventar.getOrDefault(vec, 0);

        if (pocet > aktualniPocet) {
            return;
        }

        if (pocet == aktualniPocet) {
            inventar.remove(vec);
        } else {
            inventar.put(vec, aktualniPocet - pocet);
        }
    }

    public int pocetPredmetu(Predmet vec)
    {
        if(inventar.containsKey(vec))
        {
            return inventar.get(vec);

        }

        else
        {
            return 0;
        }
    }

    public Map<Predmet, Integer> getInventar() {
        return new HashMap<>(inventar);
    }

    public String vypisInventar() {
        if (inventar == null || inventar.isEmpty()) {
            return "Tvůj inventář je prázdný.";
        }

        String vypis = inventar.entrySet().stream()
                .filter(entry -> entry.getValue() > 0)
                .sorted(Map.Entry.comparingByKey())
                .map(entry -> entry.getKey().getNazev()
                        + " × " + entry.getValue() + "\n")
                .collect(Collectors.joining());

        if (vypis.isEmpty()) {
            return "Tvůj inventář je prázdný.";
        }

        return vypis;
    }

    public Lokace getAktualniLokace() {
        return acctualLokace;
    }

    public void setAktualniLokace(Lokace aktualniLokace) {
        if (aktualniLokace == null) {
            throw new IllegalArgumentException("Aktuální lokace nesmí být null.");
        }
        this.acctualLokace = aktualniLokace;
    }

    public int getAktualniSektor() {
        return actualSector;
    }

    public void setAktualniSektor(int aktualniSektor) {
        if (aktualniSektor < 1 || aktualniSektor > acctualLokace.getPocetSektoru()) {
            throw new IllegalArgumentException("Sektor je mimo rozsah aktuální lokace.");
        }
        this.actualSector = aktualniSektor;
    }

    public void setInventar(HashMap<Predmet, Integer> inventar) {
        if (inventar == null)
        {
            this.inventar = new HashMap<>();
        }
        else
        {
            this.inventar = new HashMap<>(inventar);
        }
    }

    //tostejny
    public String vypisStatus()
    {
        return "Zdraví: " + getZdravi() + "/" + getMaximalniZdravi()
                + " | Lokace: " + acctualLokace + " | Sektor: " + actualSector
                + "/" + acctualLokace.getPocetSektoru();
    }

    public void vypijPivo()
    {

        int pocet_piv = pocetPredmetu(Predmet.PIVO);

        if (pocet_piv > 0)
        {
            this.odeberPredmet(Predmet.PIVO,1);
            this.priberZdravi(Predmet.PIVO.getSilaUcinku());
        }
    }

}
