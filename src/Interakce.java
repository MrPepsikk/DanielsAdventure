public class Interakce {
    private final Hrac hrac;
    private final TypNPC typ;

    public Interakce(Hrac hrac, TypNPC typ) {
        if (typ != TypNPC.OBCHODNIK && typ != TypNPC.ZEBRAK) {
            throw new IllegalArgumentException("S tímto typem NPC nelze obchodovat ani vyjednávat.");
        }
        this.hrac = hrac;
        this.typ = typ;
    }

    private void overTyp(TypNPC ocekavanyTyp) {
        if (typ != ocekavanyTyp) {
            throw new IllegalStateException("Neplatná interakce pro typ NPC: " + typ);
        }
    }

    //obchodnik
    String prijmoutObchod()
    {
        overTyp(TypNPC.OBCHODNIK);

        if(hrac.pocetPredmetu(Predmet.PIVO) < 1)
        {
            return "Nemas zadne pivo.";
        }

        hrac.odeberPredmet(Predmet.PIVO, 1);
        hrac.pridejPredmet(Predmet.VRHACI_NUZ, 1);
        return "Vyměnil jsi pivo za vrhací nůž.";

    }

    //obchodnik
    boolean pokusOKradez()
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
    String odejit()
    {
        overTyp(TypNPC.OBCHODNIK);

        return "Odešel jsi od obchodníka.";
    }
    //bezdomovec
    String prijmoutZebrani()
    {
        overTyp(TypNPC.ZEBRAK);

        if (hrac.pocetPredmetu(Predmet.PIVO) < 1)
            return "Nemáš žádné pivo.";

        hrac.odeberPredmet(Predmet.PIVO, 1);

        return "Dal jsi bezdomovci pivo.";
    }

    //bezdomovec
    boolean odmitnoutZebrani()
    {
        overTyp(TypNPC.ZEBRAK);

        return Math.random() < 0.5;
    }

    boolean jeObchodnik()
    {
        return typ == TypNPC.OBCHODNIK;
    }

}
