package postavy;

import mapa.Lokace;
import predmety.Predmet;
import java.util.Map;
import java.util.HashMap;
import java.util.stream.Collectors;

public class Hrac extends Postava {


    public Hrac(String jmeno, int zdravi, int maximalniZdravi, HashMap<Predmet, Integer> inventar, Lokace acctualLokace, int actualSector) {
        super(jmeno, zdravi, maximalniZdravi);
        if (inventar == null)
        {
            this.inventar = new HashMap<>();
        }
        else
        {
            this.inventar = inventar;
        }
        this.acctualLokace = acctualLokace;
        this.actualSector = actualSector;
    }

    //integer ne int
    private HashMap<Predmet,Integer> inventar;
    private Lokace acctualLokace;
    private int actualSector;

    public void pridejPredmet( Predmet vec, int pocet)
    {
        //pocet kladny overit

        if(pocet < 0 || vec == null)
        {
            return;
        }

        if(inventar.containsKey(vec))
        {
            inventar.put(vec, inventar.get(vec) + pocet);
        }
        else
        {
            inventar.put(vec,pocet);
        }


    }
    public void odeberPredmet(Predmet vec, int pocet)
    {
        //pocet jen kladny!!!!

        if(pocet < 0 || vec == null)
        {
            return;
        }

        if(inventar.containsKey(vec))
        {
            if(inventar.get(vec) - pocet > 0)
            {
                inventar.put(vec, inventar.get(vec) - pocet);
            }
            else
            {
                inventar.remove(vec);
            }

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

        // filtr.
        String vypis = inventar.entrySet().stream().filter(entry -> entry.getValue() > 0).map(entry -> entry.getKey().getNazev() + " × " + entry.getValue() + "\n").collect(Collectors.joining());

        if (vypis.isEmpty()) {
            return "Tvůj inventář je prázdný.";
        } else {
            return vypis;
        }
    }

    public Lokace getAcctualLokace() {
        return acctualLokace;
    }

    public void setAcctualLokace(Lokace acctualLokace) {
        if (acctualLokace != null)
        {
            this.acctualLokace = acctualLokace;
        }
    }

    public int getActualSector() {
        return actualSector;
    }

    public void setActualSector(int actualSector) {
        this.actualSector = actualSector;
    }

    public void setInventar(HashMap<Predmet, Integer> inventar) {
        if (inventar == null)
        {
            this.inventar = new HashMap<>();
        }
        else
        {
            this.inventar = inventar;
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
