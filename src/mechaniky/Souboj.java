package mechaniky;

import postavy.Hrac;
import predmety.Predmet;

import postavy.NPC;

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


    public boolean jeSoubojUkoncen()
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


    public String uderit(int cil)
    {

        //asi nejak resit mrtvy, jako zdravi nejde do minus ale nema to moc pointu hazet do mrtvych. Pak az predavame stav tak by jsme to meli brat jako kdyby hrac dal spatne jmeno, a v stavu bitvy nevypisovat mrtveho enemaka
        if(actionPoints >= Predmet.KUKRI.getCenaAkce() && cil >= 0 && cil < nepratele.size())
        {
            //osetrit
            NPC typek = nepratele.get(cil);
            if(typek.getZdravi() <= 0)
            {
                return "Tento typek uz je mrtvej";
            }
            String vrat = "";
            if(typek.getVzdalenost() <= Predmet.KUKRI.getMaxDosah())
            {
                vrat = "Uderil jsi nepritele " + typek.getZdravi();
                typek.uberZdravi(Predmet.KUKRI.getSilaUcinku());
                vrat = vrat + "->" + typek.getZdravi();
                actionPoints = actionPoints - Predmet.KUKRI.getCenaAkce();

                if(actionPoints <= 0 && !jeSoubojUkoncen())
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






    public String vrhnout(int cil)
    {

        String vrat = "Nevrhl jsi nuz";

        if(hrac.pocetPredmetu(Predmet.VRHACI_NUZ) > 0 && actionPoints >= Predmet.VRHACI_NUZ.getCenaAkce() && cil >= 0 && cil < nepratele.size() )
        {

                NPC typek = nepratele.get(cil);

            if(typek.getZdravi() <= 0)
            {
                return "Tento typek uz je mrtvej";
            }


                if(typek.getVzdalenost() <= Predmet.VRHACI_NUZ.getMaxDosah())
                {
                    vrat = "Zasahl jsi nepritele " + typek.getZdravi();
                    typek.uberZdravi(Predmet.VRHACI_NUZ.getSilaUcinku());
                    hrac.odeberPredmet(Predmet.VRHACI_NUZ,1);
                    vrat += "->" + typek.getZdravi();
                    actionPoints = actionPoints - Predmet.VRHACI_NUZ.getCenaAkce();

                    if(actionPoints <= 0 && !jeSoubojUkoncen())
                    {
                        vrat += "\n" + ukonciTah();
                    }



            }
                else
                {
                    vrat = "Nepritel je moc daleko";
                }

        }
        return vrat;
    }


    public String ukonciTah()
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


    public String vypsatStav()
    {
        String vratitString = "";
        vratitString += "postavy.Hrac: " + hrac.getJmeno() + " | Zdravi: " + hrac.getZdravi() + " | AP: " + actionPoints + "\n";
        for (int i = 0; i < nepratele.size(); i++) {
            NPC enemy = nepratele.get(i);
            if (enemy.getZdravi() > 0) {
                vratitString += i + ": " + enemy.getJmeno() + " (HP: " + enemy.getZdravi() + ", vzdalenost: " + enemy.getVzdalenost() + ")\n";
            }
        }
        return vratitString;
    }


    public String bum()
    {
        String vrat = "Nepouzil jsi bombu";
        if (hrac.pocetPredmetu(Predmet.TRUBKOVA_BOMBA) > 0 && actionPoints >= Predmet.TRUBKOVA_BOMBA.getCenaAkce())
        {
            vrat = "Hodil jsi bombu\n";
            for (NPC enemy : nepratele)
            {
                if (enemy.getZdravi() > 0 && enemy.getVzdalenost() <= Predmet.TRUBKOVA_BOMBA.getMaxDosah())
                {
                    vrat += enemy.getJmeno() + ": " + enemy.getZdravi();
                    enemy.uberZdravi(Predmet.TRUBKOVA_BOMBA.getSilaUcinku());
                    vrat += "->" + enemy.getZdravi() + "\n";
                }
            }
            hrac.odeberPredmet(Predmet.TRUBKOVA_BOMBA, 1);
            actionPoints = actionPoints - Predmet.TRUBKOVA_BOMBA.getCenaAkce();
            if (actionPoints <= 0 && !jeSoubojUkoncen()) {
                vrat += "\n" + ukonciTah();
            }
        }
        return vrat;
    }


    public String  vylecit()
    {
        if (hrac.getZdravi() >= hrac.getMaximalniZdravi())
        {
            return "Jsi zdravy jako rybka, je zbytecne se lecit";
        }

        String vrat = "Nemas zadne pivo";
        if (hrac.pocetPredmetu(Predmet.PIVO) > 0) {

            vrat = "Vypil jsi pivo. Zdravi: " + hrac.getZdravi();
            hrac.priberZdravi(Predmet.PIVO.getSilaUcinku()); // uprav podle sve metody na Hracovi
            vrat += "->" + hrac.getZdravi();
            hrac.odeberPredmet(Predmet.PIVO, 1);
        }

        return vrat;
    }


    public String posilit()
    {
        String vrat = "Nemas zadnou lysohlavku";
        if (hrac.pocetPredmetu(Predmet.LYSOHLAVKA) > 0) {
            vrat = "Pouzil jsi lysohlavku. AP: " + actionPoints;
        actionPoints += Predmet.LYSOHLAVKA.getSilaUcinku(); // uprav podle toho, kolik AP ma pridat
            vrat += "->" + actionPoints;
        hrac.odeberPredmet(Predmet.LYSOHLAVKA, 1);
    }
        return vrat;
    }


    public String vyhnout()
    {
        if (actionPoints <= 0)
        {
            return "Nemas dostatek AP";
        }
        actionPoints--;

        if(Math.random() < 0.5)
        {
            actionPoints = 3;
            return "Uskocil jsi pred nepritelem.";
        }
        else
        {
            return "Nepodarilo se ti uskocit. " + ukonciTah();
        }
    }



    //boolean jeSoubojUkoncen()
    //{
        //nevidim moc pointu tohoto. Jak rikam spis bych udelal ze se vraci v predchozich tahach boolean jestli bitva skoncila nebo ne (ty jsi dead nebo vsivhni enemies)
        //hold place, place holder, plac, pláču.
        //return false;
    //}

}
