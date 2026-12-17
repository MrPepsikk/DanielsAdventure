package postavy;

import java.util.Objects;

public class NPC extends Postava {


    private final TypNPC typ;
    private int sila;
    private int vzdalenost;
    private int vzdalenostProUtok;

    public NPC(String jmeno, TypNPC typ, int zdravi, int maximalniZdravi, int sila, int vzdalenost, int vzdalenostProUtok) {
        super(jmeno, zdravi, maximalniZdravi);
        this.typ = Objects.requireNonNull(typ, "Typ postavy.NPC nesmí být null.");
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

    public void udelejTah(Hrac hrac)
    {
        if(this.getZdravi() > 0)
        {

            if(vzdalenost > vzdalenostProUtok)
            {
                if(vzdalenost - 5 > 0)
                {
                    vzdalenost = vzdalenost - 5;
                }
                else
                {
                    vzdalenost = 0;
                }
            }
            else
            {
                hrac.uberZdravi(sila);
                vzdalenost = 20;
            }

        }

    }

}
