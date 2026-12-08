import java.util.ArrayList;

public class Souboj {
    private Hrac hrac;
    private ArrayList<NPC> nepratele;
    private int actionPoints;


    public Souboj(Hrac hrac, ArrayList<NPC> nepratele, int actionPoints) {
        this.hrac = hrac;
        this.nepratele = nepratele;
        this.actionPoints = actionPoints;
    }

    //nemam tady tahHrace tah nepratele, prikaz je tahHrace, automaticky se deje hned potom tah NPCs;


    void uderit(String cil)
    {
        //Herni logika by asi nemela handlovat ty NPCs, dame jmeno NPC a musime tady najit. VSechnyNPC budou mit treba unikatni jmena? Proste Bezdomovec #127
        //asi nejak resit mrtvy, jako zdravi nejde do minus ale nema to moc pointu hazet do mrtvych. Pak az predavame stav tak by jsme to meli brat jako kdyby hrac dal spatne jmeno, a v stavu bitvy nevypisovat mrtveho enemaka
        for (NPC typek: nepratele)
        {
            if(cil == typek.getJmeno())
            {
                if(typek.getVzdalenost() <= 15)
                {
                    typek.uberZdravi(20);
                }

            }
        }


    }


    void vrhnout(String cil)
    {

        if(hrac.pocetPredmetu(Predmet.KUKRI) > 0  )
        {
            for (NPC typek: nepratele)
            {
                if(cil == typek.getJmeno())
                {
                    if(typek.getVzdalenost() <= 15)
                    {
                        typek.uberZdravi(20);
                    }

                }
            }
            hrac.odeberPredmet(Predmet.KUKRI,1);
        }

    }


    void bum()
    {

    }


    void  vylecit()
    {

    }


    void posilit()
    {

    }


    void vyhnout()
    {
        //50% sance zavolat utok enemaku nebo ne
    }


    void ukonciTah()
    {
        //nevidim moc pointu tohoto. Jak rikam spis bych udelal ze se vraci v predchozich tahach boolean jestli bitva skoncila nebo ne (ty jsi dead nebo vsivhni enemies)
    }


    boolean jeSoubojUkoncen()
    {
        //hold place, place holder, plac, pláču.
        return false;
    }

}
