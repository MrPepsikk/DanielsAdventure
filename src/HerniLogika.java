import javax.swing.*;
import java.util.ArrayList;
import java.util.Scanner;

public class HerniLogika {
    //Tady toho bude hodne, obvious
    private Hrac hrac;
    private ArrayList<Lokace> lokace;
    private Scanner scanner;
    private boolean vyhra = false;
    private Uloziste uloziste = new Uloziste();



    public HerniLogika(Hrac hrac, ArrayList<Lokace> lokace, Scanner scanner) {
        this.hrac = hrac;
        this.lokace = lokace;
        this.scanner = scanner;
    }


    void hra()
    {
        System.out.println("Doma doslo jidlo vyrazis ven.");
        setkani();

        while (hrac.getZdravi() > 0 && vyhra == false)
        {
            System.out.println(("Dostupne cisnosti: status inventar akce"));


            switch (scanner.nextLine())
            {
                case "status":
                    System.out.println(hrac.vypisStaus());
                    break;
                case "inventar":
                    inventar();
                    break;
                case "akce":
                    akce();
                    break;
                default:
                    System.out.println("Neznamej prikaz");
            }

        }
        if(vyhra)
        {
            System.out.println("Dostal jsi se domu joooo, super Danieli. Fakt dobra prace.");

        }
        else
        {
            System.out.println("Rip U dead bruh!!!!!");
        }
    }

    void inventar()
    {
        System.out.println(hrac.vypisInventar());
        System.out.println("leceni vratit");

        if(scanner.nextLine().equals("leceni"))
        {
            if(hrac.getZdravi() == hrac.getMaximalniZdravi())
            {
                System.out.println("Mas max health");

            }
            else if (hrac.pocetPredmetu(Predmet.PIVO) > 0)
            {
                hrac.vypijPivo();
            }
            else
            {
                System.out.println("Nemas pivo broke boy");
            }
        }
    }

    void akce()
    {
        System.out.println("jit_dal, jit_zpet, prozkoumat, ulozit, nacist, vratit");

        switch (scanner.nextLine()) {
            case "jit_dal":
                pohyb(1);
                break;
            case "jit_zpet":
                pohyb(-1);
                break;
            case "prozkoumat":
                // Sektory hrace jsou cislovane od 1, ArrayList od 0.
                System.out.println(hrac.getAcctualLokace().getSektor(hrac.getActualSector() - 1).sebratPredmety(hrac));
                break;
            case "ulozit":
                java.util.HashMap<Predmet, Integer> aktualniInventar = new java.util.HashMap<>();
                for (Predmet p : Predmet.values()) {
                    int pocet = hrac.pocetPredmetu(p);
                    if (pocet > 0) {
                        aktualniInventar.put(p, pocet);
                    }
                }
                uloziste.uloz(hrac, aktualniInventar);
                break;
            case "nacist":
                uloziste.nacti(hrac, lokace);
                break;
            case "vratit":
                break;
            default:
                System.out.println("Neznama akce.");
        }


    }

    void pohyb(int smer)
    {
        Lokace aktualni = hrac.getAcctualLokace();
        int sektor = hrac.getActualSector() + smer;

        if(sektor > aktualni.getPocetSektoru()) {
            if (aktualni == lokace.get(lokace.size() - 1)) {
                if (hrac.pocetPredmetu(Predmet.POTRAVINY) > 0) {
                    hrac.setAcctualLokace(lokace.get(0));
                    hrac.setActualSector(1);
                    vyhra = true;
                } else {
                    System.out.println("Nemas potraviny.");
                }
                return;
            }

            if (aktualni.getDalsiLokace() == null) {
                return;
            }

            aktualni = aktualni.getDalsiLokace();
            sektor = 1;
        }
            if (sektor < 1)
            {
                if (aktualni.getPredchoziLokace() == null) {
                    System.out.println("Dál zpět nemůžeš.");
                    return;
                }

                aktualni = aktualni.getPredchoziLokace();
                sektor = aktualni.getPocetSektoru();

            }



        hrac.setAcctualLokace(aktualni);
        hrac.setActualSector(sektor);

        System.out.println("Vstoupil jsi do sektoru " + sektor + " z " + aktualni.getPocetSektoru());

        setkani();


    }

    void setkani()
    {

        ArrayList<NPC> npcs = new ArrayList<>();
        ArrayList<NPC> nepratele = new ArrayList<>();

        Sektor sektor = hrac.getAcctualLokace().getSektor(hrac.getActualSector() - 1);
        sektor.getNpcs(npcs);

        for (NPC npc : npcs) {
            if (npc.getZdravi() <= 0)
            {
                continue;
            }

            String jmeno = npc.getJmeno();
            System.out.println("Narazil jsi na: " + jmeno);

            if (jmeno.equalsIgnoreCase("Bezdomovec")) {
                Interakce interakce = new Interakce(hrac, false);
                System.out.println("Žádá tě o pivo: prijmout, odmitnout");
<<<<<<< HEAD
<<<<<<< HEAD
<<<<<<< HEAD
                if (scanner.nextLine().equals("prijmout") && hrac.pocetPredmetu(Predmet.PIVO) > 0)
=======
                String volba = nactiVstup();
                if (volba == null) return;
                if (volba.equals("prijmout") && hrac.pocetPredmetu(Predmet.PIVO) > 0)
>>>>>>> parent of aa57b58 (refactor: replace name-based logic with enum types)
=======
                String volba = nactiVstup();
                if (volba == null) return;
                if (volba.equals("prijmout") && hrac.pocetPredmetu(Predmet.PIVO) > 0)
>>>>>>> parent of aa57b58 (refactor: replace name-based logic with enum types)
=======
                String volba = nactiVstup();
                if (volba == null) return;
                if (volba.equals("prijmout") && hrac.pocetPredmetu(Predmet.PIVO) > 0)
>>>>>>> parent of aa57b58 (refactor: replace name-based logic with enum types)
                {
                    System.out.println(interakce.prijmoutZebrani());
                }

                else
                {

                    if (interakce.odmitnoutZebrani())
                        nepratele.add(npc);
                }

            }

            else if (jmeno.equalsIgnoreCase("Nomád")  || jmeno.equalsIgnoreCase("Renegát"))

            {

                Interakce interakce = new Interakce(hrac, true);

                System.out.println("Momád nabízí obchod. Dá ti vrhací nuz, pokud ty mu dáš pivo: prijmout, ukrast, odejit");

<<<<<<< HEAD
<<<<<<< HEAD
<<<<<<< HEAD
                switch (scanner.nextLine()) {
=======
                String volba = nactiVstup();
                if (volba == null) return;
                switch (volba) {
>>>>>>> parent of aa57b58 (refactor: replace name-based logic with enum types)
=======
                String volba = nactiVstup();
                if (volba == null) return;
                switch (volba) {
>>>>>>> parent of aa57b58 (refactor: replace name-based logic with enum types)
=======
                String volba = nactiVstup();
                if (volba == null) return;
                switch (volba) {
>>>>>>> parent of aa57b58 (refactor: replace name-based logic with enum types)
                    case "prijmout":
                        System.out.println(interakce.prijmoutObchod());
                        break;
                    case "ukrast":
                        if (!interakce.pokusOKradez())
                        {
                            System.out.println("Kradez se nezdarila.");
                            nepratele.add(npc);
                        }
                        else
                        {
                            System.out.println("Krades se zdarila.");
                        }
                        break;
                    case "odejit":
                        System.out.println(interakce.odejit());
                        break;
                }

            }
            else
            {
                nepratele.add(npc);
            }
        }

        if (!nepratele.isEmpty())
            souboj(nepratele);

    }

<<<<<<< HEAD
<<<<<<< HEAD
<<<<<<< HEAD
    void souboj(ArrayList<NPC> nepratele)
    {

=======
=======
>>>>>>> parent of aa57b58 (refactor: replace name-based logic with enum types)
=======
>>>>>>> parent of aa57b58 (refactor: replace name-based logic with enum types)

    void souboj(ArrayList<NPC> nepratele) {
>>>>>>> parent of aa57b58 (refactor: replace name-based logic with enum types)
        Souboj souboj = new Souboj(hrac, nepratele, 3);
        System.out.println("Zacatek souboje!!! Byl jsi prepaden");
        while (!souboj.jeSoubojUkoncen()) {

            System.out.println(souboj.vypsatStav());
            System.out.println("uderit, vrhnout, bum, vylecit, posilit, vyhnout, tah");
            System.out.println("Syntax: uderit 3       (timto uderite enemy cislo 3)");
            System.out.println("Syntax: vylecit spotrebuje pivo, posilit houbu");
            String[] prikaz = scanner.nextLine().trim().split("\\s+"); //fuj

            try {
                switch (prikaz[0]) {
                    case "uderit":
                        System.out.println(souboj.uderit(Integer.parseInt(prikaz[1])));
                        break;
                    case "vrhnout":
                        System.out.println(souboj.vrhnout(Integer.parseInt(prikaz[1])));
                        break;
                    case "bum":
                        System.out.println(souboj.bum());
                        break;
                    case "vylecit":
                        System.out.println(souboj.vylecit());
                        break;
                    case "posilit":
                        System.out.println(souboj.posilit());
                        break;
                    case "vyhnout":
                        System.out.println(souboj.vyhnout());
                        break;
                    case "tah":
                        System.out.println(souboj.ukonciTah());
                        break;
                    default:
                        System.out.println("Neznamy přikaz.");
                }
            } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
                System.out.println("Neplatny prikaz.");
            }
        }

        if (hrac.getZdravi() > 0)
            System.out.println("Vyhral jsi souboj.");
    }


    }


