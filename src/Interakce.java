public class Interakce {
    //tady bude ta interakce s bezdomovcem/obchod jsem linej
    private Hrac hrac;
    private boolean obchodnik;

    //pokud volani nepovolene funkce tak throw error?


    public Interakce(Hrac hrac, boolean obchodnik) {
        this.hrac = hrac;

        this.obchodnik = obchodnik;
    }

    //obchodnik
    String prijmoutObchod()
    {
        //osetrit funkce ze nnei obchodnik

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
        if (!obchodnik)
            throw new IllegalStateException("Neplatná interakce.");

        return "Odešel jsi od obchodníka.";
    }
    //bezdomovec
    String prijmoutZebrani()
    {
        if (obchodnik)
            throw new IllegalStateException("Neplatná interakce.");

        if (hrac.pocetPredmetu(Predmet.PIVO) < 1)
            return "Nemáš žádné pivo.";

        hrac.odeberPredmet(Predmet.PIVO, 1);

        return "Dal jsi bezdomovci pivo.";
    }

    //bezdomovec
    boolean odmitnoutZebrani()
    {
        if (obchodnik)
        throw new IllegalStateException("Neplatná interakce.");

        return Math.random() < 0.5;
    }

    boolean jeObchodnik()
    {
        return obchodnik;
    }

}
