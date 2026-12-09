package mechaniky;

import postavy.Hrac;
import predmety.Predmet;

import postavy.TypNPC;

public class Interakce {
    private final Hrac hrac;
    private final TypNPC typ;

    public Interakce(Hrac hrac, TypNPC typ) {
        if (typ != TypNPC.OBCHODNIK && typ != TypNPC.ZEBRAK) {
            throw new IllegalArgumentException("S tímto typem postavy nelze obchodovat ani vyjednávat.");
        }
        this.hrac = hrac;
        this.typ = typ;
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

        hrac.odeberPredmet(Predmet.PIVO, 1);
        hrac.pridejPredmet(Predmet.VRHACI_NUZ, 1);
        return "Obchod dokončen: odevzdal jsi pivo a získal vrhací nůž.";

    }

    //obchodnik
    public boolean pokusOKradez()
    {
        overTyp(TypNPC.OBCHODNIK);
        if (Math.random() < 0.5)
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

        return Math.random() < 0.5;
    }

    boolean jeObchodnik()
    {
        return typ == TypNPC.OBCHODNIK;
    }

}
