package mechaniky;

import postavy.Hrac;
import predmety.Predmet;
import postavy.TypNPC;
import postavy.NPC;

import java.util.function.DoubleSupplier;

public class Interakce {
    private final Hrac hrac;
    private final TypNPC typ;
    private final NPC obchodnik;
    private final DoubleSupplier generatorNahody;

    // Konstruktor používaný například při žebrání.
    public Interakce(Hrac hrac, TypNPC typ) {
        this.hrac = hrac;
        this.typ = typ;
        this.obchodnik = null;
        this.generatorNahody = Math::random;
    }

    // Konstruktor pro interakci s konkrétním obchodníkem.
    public Interakce(Hrac hrac, NPC obchodnik) {
        this(hrac, obchodnik, Math::random);
    }

    // umoznuje při testování nastavit vlastní náhodu.
    Interakce(Hrac hrac, NPC obchodnik, DoubleSupplier generatorNahody) {
        this.hrac = hrac;
        this.obchodnik = obchodnik;
        this.typ = obchodnik.getTyp();
        this.generatorNahody = generatorNahody;
    }

    private void overTyp(TypNPC ocekavanyTyp) {
        if (typ != ocekavanyTyp) {
            throw new IllegalStateException("Neplatná interakce pro typ postavy: " + typ);
        }
    }

    //obchodnik
    public String prijmoutObchod() {
        overTyp(TypNPC.OBCHODNIK);

        if (obchodnik == null || !obchodnik.maZasobuVrhacichNozu()) {
            return "Obchodník už nemá žádné vrhací nože.";
        }

        if (hrac.pocetPredmetu(Predmet.PIVO) < 1) {
            return "Nemáš žádné pivo, které bys mohl nabídnout.";
        }

        obchodnik.odeberVrhaciNuz();
        hrac.odeberPredmet(Predmet.PIVO, 1);
        hrac.pridejPredmet(Predmet.VRHACI_NUZ, 1);

        return "Obchod dokončen: odevzdal jsi pivo a získal vrhací nůž.";
    }

    //obchodnik
    public boolean pokusOKradez() {
        overTyp(TypNPC.OBCHODNIK);

        if (obchodnik == null || !obchodnik.maZasobuVrhacichNozu()) {
            return false;
        }

        if (generatorNahody.getAsDouble() < 0.5) {
            obchodnik.odeberVrhaciNuz();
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
