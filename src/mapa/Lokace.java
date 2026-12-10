package mapa;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Lokace {
   private final String nazev;
    private final List<Sektor> sektory;
    private Lokace dalsiLokace;
    private Lokace predchoziLokace;

    public Lokace(String nazev, List<Sektor> sektory) {
        this.nazev = Objects.requireNonNull(nazev, "Název lokace nesmí být null.");
        if (sektory == null || sektory.isEmpty() || sektory.contains(null)) {
            throw new IllegalArgumentException("Lokace musí obsahovat alespoň jeden platný sektor.");
        }
        this.sektory = new ArrayList<>(sektory);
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
