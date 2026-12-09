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
                return "Tento protivník už byl poražen.";
            }
            String vrat = "";
            if(typek.getVzdalenost() <= Predmet.KUKRI.getMaxDosah())
            {
                vrat = "Zasáhl jsi " + typek.getJmeno() + ". Zdraví před zásahem: "
                        + typek.getZdravi();
                typek.uberZdravi(Predmet.KUKRI.getSilaUcinku());
                vrat += " -> " + typek.getZdravi() + ".";
                actionPoints = actionPoints - Predmet.KUKRI.getCenaAkce();

                if(actionPoints <= 0 && !jeSoubojUkoncen())
                {
                    vrat += "\n" + ukonciTah();
                }
                return vrat;

            }
            else
            {
                return typek.getJmeno() + " je mimo dosah kukri.";
            }
        }
        else
        {
            return "Útok se nezdařil. Zkontroluj cíl, dosah a akční body.";
        }
        //osetrit




    }






    public String vrhnout(int cil)
    {

        String vrat = "Vrhací nůž se nepodařilo použít. Zkontroluj cíl, zásoby a akční body.";

        if(hrac.pocetPredmetu(Predmet.VRHACI_NUZ) > 0 && actionPoints >= Predmet.VRHACI_NUZ.getCenaAkce() && cil >= 0 && cil < nepratele.size() )
        {

                NPC typek = nepratele.get(cil);

            if(typek.getZdravi() <= 0)
            {
                return "Tento protivník už byl poražen.";
            }


                if(typek.getVzdalenost() <= Predmet.VRHACI_NUZ.getMaxDosah())
                {
                    vrat = "Zasáhl jsi " + typek.getJmeno() + ". Zdraví před zásahem: "
                            + typek.getZdravi();
                    typek.uberZdravi(Predmet.VRHACI_NUZ.getSilaUcinku());
                    hrac.odeberPredmet(Predmet.VRHACI_NUZ,1);
                    vrat += " -> " + typek.getZdravi() + ".";
                    actionPoints = actionPoints - Predmet.VRHACI_NUZ.getCenaAkce();

                    if(actionPoints <= 0 && !jeSoubojUkoncen())
                    {
                        vrat += "\n" + ukonciTah();
                    }



            }
                else
                {
                    vrat = typek.getJmeno() + " je mimo dosah.";
                }

        }
        return vrat;
    }


    public String ukonciTah()
    {
        String vrat = "\nTAH NEPŘÁTEL\n------------\n";
        for(NPC enemy : nepratele)
        {
            if (enemy.getZdravi() > 0)
            {
                vrat += enemy.getJmeno() + " útočí. Zdraví Daniela: " + hrac.getZdravi();
                enemy.udelejTah(hrac);
                vrat += " -> " + hrac.getZdravi() + "\n";
            }
        }
        vrat += "Nepřátelský tah skončil. Začíná tvůj tah.";
        actionPoints = 3;
        return vrat;
    }


    public String vypsatStav()
    {
        String vratitString = "";
        vratitString = "STAV SOUBOJE\n------------\n";
        vratitString += hrac.getJmeno() + " | Zdraví: " + hrac.getZdravi() + "/"
                + hrac.getMaximalniZdravi() + " | Akční body: " + actionPoints + "\n";
        for (int i = 0; i < nepratele.size(); i++) {
            NPC enemy = nepratele.get(i);
            if (enemy.getZdravi() > 0) {
                vratitString += i + ": " + enemy.getJmeno() + " (zdraví: "
                        + enemy.getZdravi() + ", vzdálenost: " + enemy.getVzdalenost() + ")\n";
            }
        }
        return vratitString;
    }


    public String bum()
    {
        String vrat = "Bombu se nepodařilo použít. Zkontroluj zásoby a akční body.";
        if (hrac.pocetPredmetu(Predmet.TRUBKOVA_BOMBA) > 0 && actionPoints >= Predmet.TRUBKOVA_BOMBA.getCenaAkce())
        {
            vrat = "Hodil jsi trubkovou bombu!\n";
            for (NPC enemy : nepratele)
            {
                if (enemy.getZdravi() > 0 && enemy.getVzdalenost() <= Predmet.TRUBKOVA_BOMBA.getMaxDosah())
                {
                    vrat += enemy.getJmeno() + " | zdraví před výbuchem: " + enemy.getZdravi();
                    enemy.uberZdravi(Predmet.TRUBKOVA_BOMBA.getSilaUcinku());
                    vrat += " -> " + enemy.getZdravi() + "\n";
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
            return "Máš plné zdraví. Pivo si nech na později.";
        }

        String vrat = "Nemáš žádné pivo.";
        if (hrac.pocetPredmetu(Predmet.PIVO) > 0) {

            vrat = "Vypil jsi pivo. Zdraví před léčením: " + hrac.getZdravi();
            hrac.priberZdravi(Predmet.PIVO.getSilaUcinku()); // uprav podle sve metody na Hracovi
            vrat += " -> " + hrac.getZdravi() + ".";
            hrac.odeberPredmet(Predmet.PIVO, 1);
        }

        return vrat;
    }


    public String posilit()
    {
        String vrat = "Nemáš žádnou lysohlávku.";
        if (hrac.pocetPredmetu(Predmet.LYSOHLAVKA) > 0) {
            vrat = "Použil jsi lysohlávku. Akční body: " + actionPoints;
        actionPoints += Predmet.LYSOHLAVKA.getSilaUcinku(); // uprav podle toho, kolik AP ma pridat
            vrat += " -> " + actionPoints + ".";
        hrac.odeberPredmet(Predmet.LYSOHLAVKA, 1);
    }
        return vrat;
    }


    public String vyhnout()
    {
        if (actionPoints <= 0)
        {
            return "Nemáš dostatek akčních bodů.";
        }
        actionPoints--;

        if(Math.random() < 0.5)
        {
            actionPoints = 3;
            return "Úspěšně ses vyhnul útoku.";
        }
        else
        {
            return "Vyhnutí se nezdařilo.\n" + ukonciTah();
        }
    }



    //boolean jeSoubojUkoncen()
    //{
        //nevidim moc pointu tohoto. Jak rikam spis bych udelal ze se vraci v predchozich tahach boolean jestli bitva skoncila nebo ne (ty jsi dead nebo vsivhni enemies)
        //hold place, place holder, plac, pláču.
        //return false;
    //}

}
