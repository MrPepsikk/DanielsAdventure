package hra;

import mapa.Lokace;
import mapa.Sektor;
import mechaniky.Interakce;
import mechaniky.Souboj;
import postavy.Hrac;
import postavy.NPC;
import postavy.TypNPC;
import predmety.Predmet;
import prikazy.PrikazStatus;
import prikazy.PrikazBezParametru;
import prikazy.PrikazSCilem;
import ukladani.Uloziste;

import prikazy.PrikazAkce;
import prikazy.PrikazInventar;
import prikazy.SpravcePrikazu;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;
import java.util.Scanner;

public class HerniLogika {
    private final Hrac hrac;
    private final ArrayList<Lokace> lokace;
    private final Scanner scanner;
    private final Uloziste uloziste = new Uloziste();
    private StavHry stav = StavHry.PROBIHA;

    // Každá nabídka má vlastní sadu povolených příkazů.
    private final SpravcePrikazu hlavniPrikazy = new SpravcePrikazu();
    private final SpravcePrikazu prikazyInventare = new SpravcePrikazu();
    private final SpravcePrikazu prikazyAkci = new SpravcePrikazu();

    public HerniLogika(Hrac hrac, ArrayList<Lokace> lokace, Scanner scanner) {
        this.hrac = hrac;
        this.lokace = lokace;
        this.scanner = scanner;
        registrujPrikazy();
    }

    private void registrujPrikazy() {
        hlavniPrikazy.zaregistruj(new PrikazStatus(hrac));
        hlavniPrikazy.zaregistruj(new PrikazInventar(this));
        hlavniPrikazy.zaregistruj(new PrikazAkce(this));
        hlavniPrikazy.zaregistruj(new PrikazBezParametru("konec", "Vrátí se do hlavního menu bez automatického uložení.",
                () -> stav = StavHry.UKONCENA));
        pridejNapovedu(hlavniPrikazy);

        prikazyInventare.zaregistruj(new PrikazBezParametru("leceni", "Vypije pivo a obnoví zdraví.", this::leceni));
        pridejNavrat(prikazyInventare);
        pridejNapovedu(prikazyInventare);

        prikazyAkci.zaregistruj(new PrikazBezParametru("jit_dal", "Postoupí o sektor dál.", () -> pohyb(1)));
        prikazyAkci.zaregistruj(new PrikazBezParametru("jit_zpet", "Vrátí se o sektor zpět.", () -> pohyb(-1)));
        prikazyAkci.zaregistruj(new PrikazBezParametru("prozkoumat", "Sebere předměty v sektoru.", this::prozkoumat));
        prikazyAkci.zaregistruj(new PrikazBezParametru("ulozit", "Uloží hru.", this::ulozitHru));
        prikazyAkci.zaregistruj(new PrikazBezParametru("nacist", "Načte uloženou pozici.", this::nacistBehemHry));
        pridejNavrat(prikazyAkci);
        pridejNapovedu(prikazyAkci);
    }

    private void pridejNapovedu(SpravcePrikazu spravce) {
        spravce.zaregistruj(new PrikazBezParametru("napoveda", "Vypíše příkazy a jejich význam.", spravce::vypisNapovedu));
    }

    private void pridejNavrat(SpravcePrikazu spravce) {
        // Podnabídka se po jednom příkazu uzavře, stejně jako v původní hře.
        spravce.zaregistruj(new PrikazBezParametru("vratit", "Vrátí se do hlavní nabídky příkazů.", () -> {}));
    }

    // Jeden Scanner pro celou hru. Konec vstupu se nepočítá jako prohra.
    private String nactiVstup() {
        if (!scanner.hasNextLine()) {
            stav = StavHry.UKONCENA;
            return null;
        }
        return scanner.nextLine().trim().toLowerCase(Locale.ROOT);
    }

    private void provedPrikaz(SpravcePrikazu spravce) {
        String vstup = nactiVstup();
        if (vstup != null) {
            spravce.proved(vstup);
        }
    }

    public void hra() {
        hra(true);
    }

    /** Nová hra zobrazí úvod, načtená hra naváže na uloženou pozici. */
    public void hra(boolean novaHra) {
        if (novaHra) {
            System.out.println("""

                    ========================================
                              PROLOG
                    ========================================
                    Doma došlo jídlo. Daniel vyráží do světa,
                    aby našel něco k snědku.
                    """);
        } else {
            System.out.println("""

                    ========================================
                         POKRAČOVÁNÍ V DOBRODRUŽSTVÍ
                    ========================================
                    Navazuješ tam, kde tvá cesta skončila.
                    """);
        }
        if (hrac.getZdravi() > 0) {
            setkani();
        }

        while (stav == StavHry.PROBIHA && hrac.getZdravi() > 0) {
            System.out.println("\nPŘÍKAZY");
            System.out.println("--------");
            System.out.println(hlavniPrikazy.vypisPrikazy());
            provedPrikaz(hlavniPrikazy);
        }

        if (stav == StavHry.PROBIHA && hrac.getZdravi() <= 0) {
            stav = StavHry.PROHRA;
        }
        switch (stav) {
            case VYHRA -> System.out.println("""

                    ========================================
                              VÍTĚZSTVÍ
                    ========================================
                    Daniel se vrací domů s jídlem.
                    Jeho dobrodružství je u konce.
                    """);
            case PROHRA -> System.out.println("""

                    ========================================
                           KONEC CESTY
                    ========================================
                    Daniel padl dřív, než se mu podařilo
                    vrátit domů.
                    """);
            case UKONCENA -> System.out.println("""

                    ========================================
                       DOBRODRUŽSTVÍ PŘERUŠENO
                    ========================================
                    Vrátil ses do hlavního menu.
                    """);
            default -> { }
        }
    }

    public void inventar() {
        System.out.println("\n========================================");
        System.out.println("                 INVENTÁŘ");
        System.out.println("========================================");
        System.out.println(hrac.vypisInventar());
        System.out.println("\nCO CHCEŠ UDĚLAT?");
        System.out.println("----------------");
        System.out.println(prikazyInventare.vypisPrikazy());
        provedPrikaz(prikazyInventare);
    }

    private void leceni() {
        if (hrac.getZdravi() == hrac.getMaximalniZdravi()) {
            System.out.println("Jsi v plné síle. Léčení teď nepotřebuješ.");
        } else if (hrac.pocetPredmetu(Predmet.PIVO) > 0) {
            hrac.vypijPivo();
            System.out.println("Napil ses piva. Zdraví: " + hrac.getZdravi()
                    + "/" + hrac.getMaximalniZdravi() + ".");
        } else {
            System.out.println("Nemáš žádné pivo, kterým by ses mohl vyléčit.");
        }
    }

    public void akce() {
        System.out.println("\n========================================");
        System.out.println("                  AKCE");
        System.out.println("========================================");
        System.out.println(prikazyAkci.vypisPrikazy());
        provedPrikaz(prikazyAkci);
    }

    private void prozkoumat() {
        // Sektory hráče jsou číslované od 1, ArrayList od 0.
        System.out.println(hrac.getAcctualLokace().getSektor(hrac.getActualSector() - 1).sebratPredmety(hrac));
    }

    private void ulozitHru() {
        HashMap<Predmet, Integer> aktualniInventar = new HashMap<>();
        for (Predmet p : Predmet.values()) {
            int pocet = hrac.pocetPredmetu(p);
            if (pocet > 0) {
                aktualniInventar.put(p, pocet);
            }
        }
        uloziste.uloz(hrac, aktualniInventar);
    }

    /** Vrací informaci o úspěchu, aby menu nespustilo hru po chybě načtení. */
    public boolean nactiHru() {
        return uloziste.nacti(hrac, lokace);
    }

    private void nacistBehemHry() {
        if (nactiHru() && hrac.getZdravi() > 0) {
            setkani();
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
                    stav = StavHry.VYHRA;
                } else {
                    System.out.println("Ještě nemáš potraviny. Cesta domů musí počkat.");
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
                    System.out.println("Tímto směrem už cesta nevede.");
                    return;
                }

                aktualni = aktualni.getPredchoziLokace();
                sektor = aktualni.getPocetSektoru();

            }



        hrac.setAcctualLokace(aktualni);
        hrac.setActualSector(sektor);

        System.out.println("\n----------------------------------------");
        System.out.println(aktualni.toString().toUpperCase(Locale.ROOT));
        System.out.println("SEKTOR " + sektor + " Z " + aktualni.getPocetSektoru());
        System.out.println("----------------------------------------");

        setkani();


    }

    void setkani() {
        ArrayList<NPC> npcs = new ArrayList<>();
        ArrayList<NPC> nepratele = new ArrayList<>();
        Sektor sektor = hrac.getAcctualLokace().getSektor(hrac.getActualSector() - 1);
        sektor.getNpcs(npcs);

        for (NPC npc : npcs) {
            if (npc.getZdravi() <= 0) {
                continue;
            }
            System.out.println("\n>>> SETKÁNÍ: " + npc.getJmeno().toUpperCase(Locale.ROOT) + " <<<");

            // Jméno slouží pouze k výpisu. O chování rozhoduje enum.
            switch (npc.getTyp()) {
                case NEPRATEL, BOSS -> nepratele.add(npc);
                case ZEBRAK -> zebrani(npc, nepratele);
                case OBCHODNIK -> obchodovani(npc, nepratele);
            }
            if (stav != StavHry.PROBIHA) {
                return;
            }
        }

        if (!nepratele.isEmpty()) {
            souboj(nepratele);
        }
    }

    private void zebrani(NPC npc, ArrayList<NPC> nepratele) {
        Interakce interakce = new Interakce(hrac, npc.getTyp());

        while (stav == StavHry.PROBIHA) {
            System.out.println("\n" + npc.getJmeno() + " tě žádá o pivo.");
            System.out.println("Dostupné možnosti:");
            System.out.println("- prijmout: daruješ jedno pivo.");
            System.out.println("- odmitnout: odmítneš žádost, bezdomovec může zaútočit.");

            String volba = nactiVstup();
            if (volba == null) return;

            if (volba.equals("prijmout")) {
                if (hrac.pocetPredmetu(Predmet.PIVO) < 1) {
                    System.out.println("Nemáš žádné pivo, které bys mohl darovat.");
                    return;
                }

                System.out.println(interakce.prijmoutZebrani());
                return;
            }

            if (volba.equals("odmitnout")) {
                if (interakce.odmitnoutZebrani()) {
                    System.out.println(npc.getJmeno() + " se rozzlobil a zaútočí na tebe!");
                    nepratele.add(npc);
                } else {
                    System.out.println(npc.getJmeno() + " přijal tvoje odmítnutí.");
                }
                return;
            }

            System.out.println("Neplatná volba: " + volba);
            System.out.println("Zadej jednu z možností: prijmout nebo odmitnout.");
        }
    }

    private void obchodovani(NPC npc, ArrayList<NPC> nepratele) {
        Interakce interakce = new Interakce(hrac, npc);

        while (stav == StavHry.PROBIHA) {
            System.out.println("\n" + npc.getJmeno()
                    + " ti nabízí vrhací nůž výměnou za jedno pivo.");

            // Hráč vidí všechny dostupné možnosti a jejich význam.
            System.out.println("Dostupné možnosti:");
            System.out.println("- prijmout: vyměníš jedno pivo za vrhací nůž.");
            System.out.println("- ukrast: pokusíš se ukrást vrhací nůž.");
            System.out.println("- odejit: ukončíš jednání s obchodníkem.");

            String volba = nactiVstup();
            if (volba == null) return;

            switch (volba) {
                case "prijmout" -> {
                    System.out.println(interakce.prijmoutObchod());
                }

                case "ukrast" -> {
                    if (!npc.maZasobuVrhacichNozu()) {
                        System.out.println("Obchodník už nemá žádné vrhací nože.");
                    } else if (interakce.pokusOKradez()) {
                        System.out.println("Krádež se zdařila. Získal jsi vrhací nůž.");
                    } else {
                        System.out.println("Krádež se nezdařila. "
                                + npc.getJmeno() + " tě přistihl a zaútočí na tebe!");
                        nepratele.add(npc);
                    }
                }

                case "odejit" -> {
                    System.out.println(interakce.odejit());
                }

                default -> {
                    System.out.println("Neplatná volba: " + volba);
                    System.out.println("Zadej jednu z možností: prijmout, ukrast nebo odejit.");
                    continue;
                }
            }

            return;
        }
    }

    void souboj(ArrayList<NPC> nepratele) {
        Souboj souboj = new Souboj(hrac, nepratele, 3);
        SpravcePrikazu prikazySouboje = new SpravcePrikazu();
        prikazySouboje.zaregistruj(new PrikazSCilem("uderit", "Útok kukri na zvoleného nepřítele.",
                cil -> System.out.println(souboj.uderit(cil))));
        prikazySouboje.zaregistruj(new PrikazSCilem("vrhnout", "Vrhnutí nože na zvoleného nepřítele.",
                cil -> System.out.println(souboj.vrhnout(cil))));
        prikazySouboje.zaregistruj(new PrikazBezParametru("bum", "Použije bombu.", () -> System.out.println(souboj.bum())));
        prikazySouboje.zaregistruj(new PrikazBezParametru("vylecit", "Vypije pivo.", () -> System.out.println(souboj.vylecit())));
        prikazySouboje.zaregistruj(new PrikazBezParametru("posilit", "Přidá akční body.", () -> System.out.println(souboj.posilit())));
        prikazySouboje.zaregistruj(new PrikazBezParametru("vyhnout", "Pokus o vyhnutí se útokům.", () -> System.out.println(souboj.vyhnout())));
        prikazySouboje.zaregistruj(new PrikazBezParametru("tah", "Ukončí hráčův tah.", () -> System.out.println(souboj.ukonciTah())));
        pridejNapovedu(prikazySouboje);

        System.out.println("""

                ========================================
                         ZAČÁTEK SOUBOJE
                ========================================
                Nepřátelé ti zastoupili cestu!
                """);
        while (stav == StavHry.PROBIHA && !souboj.jeSoubojUkoncen()) {
            System.out.println(souboj.vypsatStav());
            System.out.println("\nTVŮJ TAH");
            System.out.println("--------");
            System.out.println(prikazySouboje.vypisPrikazy());
            System.out.println("Cíl útoku zadej podle čísla u nepřítele, například: uderit 0.");
            provedPrikaz(prikazySouboje);
        }

        if (stav == StavHry.PROBIHA && hrac.getZdravi() > 0) {
            System.out.println("\nSOUBOJ VYHRÁN | Nepřátelé byli poraženi.");
        }
    }
}
