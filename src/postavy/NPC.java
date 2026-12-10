package postavy;

import predmety.Predmet;

import java.util.Objects;

public class NPC extends Postava {


    private final TypNPC typ;
    private int sila;
    private int vzdalenost;
    private int vzdalenostProUtok;
    private final boolean utokNaDalku;
    private int zasobaVrhacichNozu;

    public NPC(String jmeno, TypNPC typ, int zdravi, int maximalniZdravi, int sila, int vzdalenost, int vzdalenostProUtok) {
        this(jmeno, typ, zdravi, maximalniZdravi, sila, vzdalenost, vzdalenostProUtok, false);
    }

    public NPC(String jmeno, TypNPC typ, int zdravi, int maximalniZdravi, int sila,
               int vzdalenost, int vzdalenostProUtok, boolean utokNaDalku) {
        super(jmeno, zdravi, maximalniZdravi);
        this.typ = Objects.requireNonNull(typ, "Typ postavy.NPC nesmí být null.");
        if (sila < 0 || vzdalenost < 0 || vzdalenostProUtok < 0) {
            throw new IllegalArgumentException("Síla ani vzdálenosti NPC nesmí být záporné.");
        }
        this.sila = sila;
        this.vzdalenost = vzdalenost;
        this.vzdalenostProUtok = vzdalenostProUtok;
        this.utokNaDalku = utokNaDalku;
        this.zasobaVrhacichNozu = typ == TypNPC.OBCHODNIK ? 1 : 0;
    }

    public TypNPC getTyp() {
        return typ;
    }

    public int getVzdalenost() {
        return vzdalenost;
    }

    //logika toho jak se ma hejbnout, pripadne damage hrace
    public String udelejTah(Hrac hrac)
    {
        if (getZdravi() <= 0) {
            return "";
        }
        if (utokNaDalku && vzdalenost <= Predmet.VRHACI_NUZ.getMaxDosah()) {
            hrac.uberZdravi(sila);
            return getJmeno() + " hází vrhací nůž.";
        }
        if (vzdalenost > vzdalenostProUtok) {
            vzdalenost = Math.max(0, vzdalenost - 5);
            return getJmeno() + " se přibližuje.";
        }
        hrac.uberZdravi(sila);
        vzdalenost = 20;
        return getJmeno() + " útočí zblízka.";
    }

    public boolean maVrhaciNuzNaProdej() {
        return zasobaVrhacichNozu > 0;
    }

    public boolean odeberVrhaciNuzZeZasoby() {
        if (zasobaVrhacichNozu == 0) {
            return false;
        }
        zasobaVrhacichNozu--;
        return true;
    }

}
