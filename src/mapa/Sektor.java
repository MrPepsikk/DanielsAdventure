package mapa;

import postavy.Hrac;
import postavy.NPC;
import predmety.Predmet;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Sektor {
   private final Map<Predmet, Integer> predmety;
   private final List<NPC> npcs;

    public Sektor(Map<Predmet, Integer> predmety, List<NPC> npcs) {
        if (predmety == null || npcs == null) {
            throw new IllegalArgumentException("Předměty ani NPC nesmí být null.");
        }
        if (npcs.contains(null)) {
            throw new IllegalArgumentException("Seznam NPC nesmí obsahovat null.");
        }
        this.predmety = new HashMap<>(predmety);
        this.npcs = new ArrayList<>(npcs);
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

   public List<NPC> getNpcs() {
       return npcs.stream()
               .filter(npc -> npc.getZdravi() > 0)
               .toList();
   }

   public void getNpcs(ArrayList<NPC> predat) {
       predat.addAll(getNpcs());
   }


}
