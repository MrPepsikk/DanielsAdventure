import java.util.ArrayList;
import java.util.HashMap;

public class Sektor {
   private HashMap<Predmet, Integer> predmety;
   private ArrayList<NPC> npcs;

    public Sektor(HashMap<Predmet, Integer> predmety, ArrayList<NPC> npcs) {
        this.predmety = predmety;
        this.npcs = npcs;
    }

    void sebratPredmety(Hrac hrac)
   {
      for (Predmet obj : predmety.keySet())
      {
         hrac.pridejPredmet(obj,predmety.get(obj));
         predmety.put(obj,0);
      }
   }

   void getNpcs(ArrayList<NPC> predat)
   {

      //asi pak kontrolovat jestli jsou vubec zivy, pak az predavat? Mrtvoly tam muzou zustat I guess, nemusime mazat podle me.
      for (NPC typek: npcs)
      {
         predat.add(typek);
      }
   }

   //velmi empty dodat veci domyslet
}
