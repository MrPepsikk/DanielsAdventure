public class NPC extends Postava{


    private int sila;
    private int vzdalenost;
    private int vzdalenostProUtok;

    public NPC(String jmeno, int zdravi, int maximalniZdravi, int sila, int vzdalenost, int vzdalenostProUtok) {
        super(jmeno, zdravi, maximalniZdravi);
        this.sila = sila;
        this.vzdalenost = vzdalenost;
        this.vzdalenostProUtok = vzdalenostProUtok;
    }

    public int getVzdalenost() {
        return vzdalenost;
    }

    //logika toho jak se ma hejbnout, pripadne damage hrace
    void udelejTah(Hrac hrac)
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
                vzdalenost = 20; //jakoze skoci zpatky aby hrac mel cas zautocit, nevim presne jak je ten fight myslenej
            }

        }

    }

}
