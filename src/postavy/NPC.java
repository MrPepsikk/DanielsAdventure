package postavy;

import java.util.Objects;
import predmety.Predmet;

public class NPC extends Postava {

    private final TypNPC typ;
    private int sila;
    private int vzdalenost;
    private int vzdalenostProUtok;
    // Počet vrhacích nožů, které má obchodník k dispozici.
    private int zasobaVrhacichNozu;

    public NPC(String jmeno, TypNPC typ, int zdravi, int maximalniZdravi, int sila, int vzdalenost, int vzdalenostProUtok) {
        super(jmeno, zdravi, maximalniZdravi);
        this.typ = Objects.requireNonNull(typ, "Typ postavy.NPC nesmí být null.");
        // Obchodník začíná s jedním vrhacím nožem.
        this.zasobaVrhacichNozu = typ == TypNPC.OBCHODNIK ? 1 : 0;
        this.sila = sila;
        this.vzdalenost = vzdalenost;
        this.vzdalenostProUtok = vzdalenostProUtok;
    }

    public TypNPC getTyp() {
        return typ;
    }

    public int getVzdalenost() {
        return vzdalenost;
    }

    /**
     * Provede tah NPC během souboje.
     *
     * Voják a renegát používají vrhací nože, takže mohou
     * útočit na hráče i z větší vzdálenosti.
     *
     * Ostatní NPC se musí nejprve dostat do svého útočného dosahu.
     *
     * @param hrac hráč, proti kterému NPC bojuje
     */
    public void udelejTah(Hrac hrac) {
        // Mrtvé NPC nemůže provádět žádné akce.
        if (this.getZdravi() <= 0) {
            return;
        }

        // Voják a renegát mají útok na dálku pomocí vrhacích nožů.
        if (typ == TypNPC.VOJAK || typ == TypNPC.RENEGAT) {
            hrac.uberZdravi(Predmet.VRHACI_NUZ.getSilaUcinku());

            // Po útoku se NPC vzdálí.
            vzdalenost = 20;
            return;
        }

        // Ostatní NPC používají standardní útok zblízka.
        if (vzdalenost > vzdalenostProUtok) {
            vzdalenost = Math.max(0, vzdalenost - 5);
        } else {
            hrac.uberZdravi(sila);

            // Po útoku se NPC vzdálí.
            vzdalenost = 20;
        }
    }

    /**
     * Zjistí, zda má obchodník ještě nějaké vrhací nože.
     */
    public boolean maZasobuVrhacichNozu() {
        return zasobaVrhacichNozu > 0;
    }

    /**
     * Odebere jeden vrhací nůž ze zásoby obchodníka.
     *
     * @return true, pokud se nůž podařilo odebrat
     */
    public boolean odeberVrhaciNuz() {
        if (zasobaVrhacichNozu <= 0) {
            return false;
        }

        zasobaVrhacichNozu--;
        return true;
    }

}
