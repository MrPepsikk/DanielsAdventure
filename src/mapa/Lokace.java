package mapa;

import java.util.ArrayList;

public class Lokace {
   private String nazev;
    private ArrayList<Sektor> sektory;
    private Lokace dalsiLokace;
    private Lokace predchoziLokace;

    public Lokace(String nazev, ArrayList<Sektor> sektory) {
        this.nazev = nazev;
        this.sektory = sektory;
    }

    public void setDalsiLokace(Lokace dalsiLokace) {
        this.dalsiLokace = dalsiLokace;
    }

    public void setPredchoziLokace(Lokace predchoziLokace) {
        this.predchoziLokace = predchoziLokace;
    }

    public int getPocetSektoru()
    {
        //placeholder
        return sektory.size();
    }

    public Lokace getPredchoziLokace()
    {
       return predchoziLokace;
    }

    public Lokace getDalsiLokace()
    {
     return dalsiLokace;
    }

    @Override
    public String toString() {
        return nazev;
    }

    public Sektor getSektor(int cisloSektoru)
    {
        return sektory.get(cisloSektoru);
    }


}
