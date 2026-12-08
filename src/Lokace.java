import java.util.ArrayList;

public class Lokace {
   private String nazev;
    private ArrayList<Sektor> sektory;
    private Lokace dalsiLokace;
    private Lokace predchoziLokace;

    int getPocetSektoru()
    {
        //placeholder
        return 5;
    }

    Lokace getPredchoziLokace()
    {
       return predchoziLokace;
    }

    Lokace getDalsiLokace()
    {
     return dalsiLokace;
    }

    Sektor getSektor(int cisloSektoru)
    {
        return sektory.get(cisloSektoru);
    }


}
