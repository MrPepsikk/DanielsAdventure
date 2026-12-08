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

   //musim nejak vypisovat status toho co se stalo. Treba udelat promenou status String? A tam budou funkce zapisovat?


    boolean jeSoubojUkoncen()
    {
        if (hrac.getZdravi() <= 0)
        {
            return true;
        }

        for (NPC enemy : nepratele)
        {
            if(enemy.getZdravi() > 0)
            {
                return false;
            }
        }

        return true;

    }


    void uderit(int cil)
    {

        //asi nejak resit mrtvy, jako zdravi nejde do minus ale nema to moc pointu hazet do mrtvych. Pak az predavame stav tak by jsme to meli brat jako kdyby hrac dal spatne jmeno, a v stavu bitvy nevypisovat mrtveho enemaka
        if(actionPoints > 0 && cil >= 0 && cil < nepratele.size())
        {
            NPC typek = nepratele.get(cil);
            if(typek.getVzdalenost() <= 15)
            {
                typek.uberZdravi(20);
                actionPoints--;

                if(actionPoints <= 0)
                {
                    ukonciTah();
                }


            }
        }
        //osetrit




    }






    void vrhnout(int cil)
    {

        if(hrac.pocetPredmetu(Predmet.VRHACI_NUZ) > 0 && actionPoints > 0 && cil >= 0 && cil < nepratele.size() )
        {
                NPC typek = nepratele.get(cil);
                if(typek.getVzdalenost() <= 15)
                {
                    typek.uberZdravi(20);
                    actionPoints--;

                    if(actionPoints <= 0)
                    {
                        ukonciTah();
                    }



            }
            hrac.odeberPredmet(Predmet.VRHACI_NUZ,1);
        }

    }


    void ukonciTah()
    {
        for(NPC enemy : nepratele)
        {
            if (enemy.getZdravi() > 0) {
                enemy.udelejTah(hrac);
            }
        }
        actionPoints = 3;
    }


    String vypsatStav()
    {
        String vratitString = "";
        vratitString += "Hrac: " + hrac.getJmeno() + " | Zdravi: " + hrac.getZdravi() + " | AP: " + actionPoints + "\n";
        for (int i = 0; i < nepratele.size(); i++) {
            NPC enemy = nepratele.get(i);
            if (enemy.getZdravi() > 0) {
                vratitString += i + ": " + enemy.getJmeno() + " (HP: " + enemy.getZdravi() + ", vzdalenost: " + enemy.getVzdalenost() + ")\n";
            }
        }
        return vratitString;
    }


    void bum()
    {
        if (hrac.pocetPredmetu(Predmet.TRUBKOVA_BOMBA) > 0 && actionPoints > 0) {
            for (NPC enemy : nepratele) {
                if (enemy.getZdravi() > 0 && enemy.getVzdalenost() <= 15) {
                    enemy.uberZdravi(20);
                }
            }
            hrac.odeberPredmet(Predmet.TRUBKOVA_BOMBA, 1);
            actionPoints--;
            if (actionPoints <= 0) {
                ukonciTah();
            }
        }
    }


    void  vylecit()
    {

        if (hrac.pocetPredmetu(Predmet.PIVO) > 0) {
            hrac.priberZdravi(10); // uprav podle sve metody na Hracovi
            hrac.odeberPredmet(Predmet.PIVO, 1);
        }


    }


    void posilit()
    {
        if (hrac.pocetPredmetu(Predmet.LYSOHLAVKA) > 0) {
        actionPoints += 2; // uprav podle toho, kolik AP ma pridat
        hrac.odeberPredmet(Predmet.LYSOHLAVKA, 1);
    }
    }


    void vyhnout()
    {
        //50% sance zavolat utok enemaku nebo ne
        if (actionPoints > 0) {
            actionPoints--;
            if (Math.random() >= 0.5) {
                if (actionPoints <= 0) {
                    ukonciTah();
                }
                }
            }

    }



    //boolean jeSoubojUkoncen()
    //{
        //nevidim moc pointu tohoto. Jak rikam spis bych udelal ze se vraci v predchozich tahach boolean jestli bitva skoncila nebo ne (ty jsi dead nebo vsivhni enemies)
        //hold place, place holder, plac, pláču.
        //return false;
    //}

}
