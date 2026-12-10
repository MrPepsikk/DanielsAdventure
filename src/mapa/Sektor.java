package mapa;

import postavy.Hrac;
import postavy.NPC;
import predmety.Predmet;

import java.util.ArrayList;
import java.util.HashMap;

public class Sektor {
   private HashMap<Predmet, Integer> predmety;
   private ArrayList<NPC> npcs;

    public Sektor(HashMap<Predmet, Integer> predmety, ArrayList<NPC> npcs) {
        this.predmety = predmety;
        this.npcs = npcs;
    }

    public String sebratPredmety(Hrac hrac)
   {
       String vrat = "";
      for (Predmet obj : predmety.keySet())
      {
          if (predmety.get(obj) > 0)
          {
              vrat += "Nalezeno: " + obj.getNazev() + " × " + predmety.get(obj) + "\n";
              hrac.pridejPredmet(obj,predmety.get(obj));
              predmety.put(obj,0);

          }

      }
       if (vrat.isEmpty())
       {
           vrat = "V tomto sektoru už nic dalšího nenajdeš.";
       }
       return vrat;
   }

   public void getNpcs(ArrayList<NPC> predat)
   {

      //asi pak kontrolovat jestli jsou vubec zivy, pak az predavat? Mrtvoly tam muzou zustat I guess, nemusime mazat podle me.
      for (NPC typek: npcs)
      {
          if(typek.getZdravi() > 0)
          {
              predat.add(typek);
          }

      }
   }


}
