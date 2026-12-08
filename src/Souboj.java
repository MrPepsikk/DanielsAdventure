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


    String uderit(int cil)
    {

        //asi nejak resit mrtvy, jako zdravi nejde do minus ale nema to moc pointu hazet do mrtvych. Pak az predavame stav tak by jsme to meli brat jako kdyby hrac dal spatne jmeno, a v stavu bitvy nevypisovat mrtveho enemaka
        if(actionPoints > 0 && cil >= 0 && cil < nepratele.size())
        {
            //osetrit
            NPC typek = nepratele.get(cil);
            String vrat = "";
            if(typek.getVzdalenost() <= 15)
            {
                vrat = "Uderil jsi nepritele " + typek.getZdravi();
                typek.uberZdravi(20);
                vrat = vrat + "->" + typek.getZdravi();
                actionPoints--;

                if(actionPoints <= 0)
                {
                    vrat += "\n" + ukonciTah();
                }
                return vrat;

            }
            else
            {
                return "typek je moc daleko";
            }
        }
        else
        {
            return "Neuderil jsi nepritele";
        }
        //osetrit




    }






    String vrhnout(int cil)
    {

        String vrat = "Nevrhl jsi nuz";
        if(hrac.pocetPredmetu(Predmet.VRHACI_NUZ) > 0 && actionPoints > 0 && cil >= 0 && cil < nepratele.size() )
        {

                NPC typek = nepratele.get(cil);
                if(typek.getVzdalenost() <= 15)
                {
                    vrat = "Zasahl jsi nepritele " + typek.getZdravi();
                    typek.uberZdravi(20);
                    vrat += "->" + typek.getZdravi();
                    actionPoints--;

                    if(actionPoints <= 0)
                    {
                        vrat += "\n" + ukonciTah();
                    }



            }
                else
                {
                    vrat = "Nepritel je moc daleko";
                }
            hrac.odeberPredmet(Predmet.VRHACI_NUZ,1);
        }
        return vrat;
    }


    String ukonciTah()
    {
        String vrat = "Tah nepratel:\n";
        for(NPC enemy : nepratele)
        {
            if (enemy.getZdravi() > 0)
            {
                vrat += enemy.getJmeno() + " | Zdravi hrace: " + hrac.getZdravi();
                enemy.udelejTah(hrac);
                vrat += "->" + hrac.getZdravi() + "\n";
            }
        }
        vrat += "Zacina tvuj tah";
        actionPoints = 3;
        return vrat;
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


    String bum()
    {
        String vrat = "Nepouzil jsi bombu";
        if (hrac.pocetPredmetu(Predmet.TRUBKOVA_BOMBA) > 0 && actionPoints > 0)
        {
            vrat = "Hodil jsi bombu\n";
            for (NPC enemy : nepratele)
            {
                if (enemy.getZdravi() > 0 && enemy.getVzdalenost() <= 15)
                {
                    vrat += enemy.getJmeno() + ": " + enemy.getZdravi();
                    enemy.uberZdravi(20);
                    vrat += "->" + enemy.getZdravi() + "\n";
                }
            }
            hrac.odeberPredmet(Predmet.TRUBKOVA_BOMBA, 1);
            actionPoints--;
            if (actionPoints <= 0) {
                vrat += "\n" + ukonciTah();
            }
        }
        return vrat;
    }


    String  vylecit()
    {
        String vrat = "Nemas zadne pivo";
        if (hrac.pocetPredmetu(Predmet.PIVO) > 0) {

            vrat = "Vypil jsi pivo. Zdravi: " + hrac.getZdravi();
            hrac.priberZdravi(10); // uprav podle sve metody na Hracovi
            vrat += "->" + hrac.getZdravi();
            hrac.odeberPredmet(Predmet.PIVO, 1);
        }

        return vrat;
    }


    String posilit()
    {
        String vrat = "Nemas zadnou lysohlavku";
        if (hrac.pocetPredmetu(Predmet.LYSOHLAVKA) > 0) {
            vrat = "Pouzil jsi lysohlavku. AP: " + actionPoints;
        actionPoints += 2; // uprav podle toho, kolik AP ma pridat
            vrat += "->" + actionPoints;
        hrac.odeberPredmet(Predmet.LYSOHLAVKA, 1);
    }
        return vrat;
    }


    String vyhnout()
    {
        String vrat = "Nemas dostatek AP";
        //50% sance zavolat utok enemaku nebo ne
        if (actionPoints > 0) {
            actionPoints--;
            vrat = "Uspesne ses vyhnul utoku";
            if (Math.random() >= 0.5) {
                vrat = "Nepodarilo se ti vyhnout utoku";
                if (actionPoints <= 0) {
                    vrat += "\n" + ukonciTah();
                }
                }
            }
        return vrat;
    }



    //boolean jeSoubojUkoncen()
    //{
        //nevidim moc pointu tohoto. Jak rikam spis bych udelal ze se vraci v predchozich tahach boolean jestli bitva skoncila nebo ne (ty jsi dead nebo vsivhni enemies)
        //hold place, place holder, plac, pláču.
        //return false;
    //}

}
