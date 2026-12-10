package mechaniky;

import postavy.Hrac;
import postavy.NPC;
import predmety.Predmet;

import postavy.TypNPC;
import java.util.Objects;
import java.util.function.DoubleSupplier;

public class Interakce {
    private final Hrac hrac;
    private final TypNPC typ;
    private final NPC npc;
    private final DoubleSupplier nahoda;

    public Interakce(Hrac hrac, TypNPC typ) {
        this(hrac, typ, null, Math::random);
    }

    public Interakce(Hrac hrac, NPC npc, DoubleSupplier nahoda) {
        this(hrac, Objects.requireNonNull(npc, "NPC nesmí být null.").getTyp(), npc, nahoda);
    }

    private Interakce(Hrac hrac, TypNPC typ, NPC npc, DoubleSupplier nahoda) {
        if (typ != TypNPC.OBCHODNIK && typ != TypNPC.ZEBRAK) {
            throw new IllegalArgumentException("S tímto typem postavy nelze obchodovat ani vyjednávat.");
        }
        this.hrac = Objects.requireNonNull(hrac, "Hráč nesmí být null.");
        this.typ = typ;
        this.npc = npc;
        this.nahoda = Objects.requireNonNull(nahoda, "Zdroj náhody nesmí být null.");
    }

    public Interakce(Hrac hrac, NPC npc) {
        this(hrac, npc, Math::random);
    }

    private void overTyp(TypNPC ocekavanyTyp) {
        if (typ != ocekavanyTyp) {
            throw new IllegalStateException("Neplatná interakce pro typ postavy: " + typ);
        }
    }

    //obchodnik
    public String prijmoutObchod()
    {
        overTyp(TypNPC.OBCHODNIK);

        if(hrac.pocetPredmetu(Predmet.PIVO) < 1)
        {
            return "Nemáš žádné pivo, které bys mohl nabídnout.";
        }
        if (npc != null && !npc.maVrhaciNuzNaProdej()) {
            return "Obchodník už nemá žádné vrhací nože na prodej.";
        }

        if (npc != null) {
            npc.odeberVrhaciNuzZeZasoby();
        }
        hrac.odeberPredmet(Predmet.PIVO, 1);
        hrac.pridejPredmet(Predmet.VRHACI_NUZ, 1);
        return "Obchod dokončen: odevzdal jsi pivo a získal vrhací nůž.";

    }

    //obchodnik
    public boolean pokusOKradez()
    {
        overTyp(TypNPC.OBCHODNIK);
        if (npc != null && !npc.maVrhaciNuzNaProdej()) {
            return false;
        }
        if (nahoda.getAsDouble() < 0.5
                && (npc == null || npc.odeberVrhaciNuzZeZasoby()))
        {
            hrac.pridejPredmet(Predmet.VRHACI_NUZ, 1);
            return true;
        }

        return false;
    }

    //obchodnik
    public String odejit()
    {
        overTyp(TypNPC.OBCHODNIK);

        return "Rozhodl ses odejít bez obchodu.";
    }
    //bezdomovec
    public String prijmoutZebrani()
    {
        overTyp(TypNPC.ZEBRAK);

        if (hrac.pocetPredmetu(Predmet.PIVO) < 1)
            return "Nemáš žádné pivo, které bys mohl darovat.";

        hrac.odeberPredmet(Predmet.PIVO, 1);

        return "Daroval jsi bezdomovci pivo.";
    }

    //bezdomovec
    public boolean odmitnoutZebrani()
    {
        overTyp(TypNPC.ZEBRAK);

        return nahoda.getAsDouble() < 0.5;
    }

}
