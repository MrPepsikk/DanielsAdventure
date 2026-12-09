package postavy;

import mapa.Lokace;

import predmety.Predmet;

import java.util.HashMap;

public class Hrac extends Postava {


    public Hrac(String jmeno, int zdravi, int maximalniZdravi, HashMap<Predmet, Integer> inventar, Lokace acctualLokace, int actualSector) {
        super(jmeno, zdravi, maximalniZdravi);
        this.inventar = inventar;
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


    //prozatim, mozna predelat na vraceni stringu idk.
    public String vypisInventar()
    {
        if(inventar.isEmpty() || inventar == null)
        {
            return "Tvůj inventář je prázdný.";
        }

        String vratitText = "";
        for (Predmet obj : inventar.keySet())
        {
            int pocet = inventar.get(obj);
            vratitText += obj.getNazev() + " × " + pocet + "\n";

        }
        return vratitText;


    }

    public Lokace getAcctualLokace() {
        return acctualLokace;
    }

    public void setAcctualLokace(Lokace acctualLokace) {
        this.acctualLokace = acctualLokace;
    }

    public int getActualSector() {
        return actualSector;
    }

    public void setActualSector(int actualSector) {
        this.actualSector = actualSector;
    }

    public void setInventar(HashMap<Predmet, Integer> inventar) {
        this.inventar = inventar;
    }

    //tostejny
    public String vypisStaus()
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
