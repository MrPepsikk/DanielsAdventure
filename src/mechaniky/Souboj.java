package mechaniky;

import postavy.Hrac;
import predmety.Predmet;
import postavy.NPC;
import java.util.ArrayList;

public class Souboj {
    // Maximální počet akčních bodů, které může hráč mít.
    private static final int MAX_ACTION_POINTS = 6;

    private Hrac hrac;
    private ArrayList<NPC> nepratele;
    private int actionPoints;

    public Souboj(Hrac hrac, ArrayList<NPC> nepratele, int actionPoints) {
        this.hrac = hrac;
        this.nepratele = nepratele;
        // Počáteční počet AP nesmí překročit povolené maximum.
        this.actionPoints = Math.max(0, Math.min(actionPoints, MAX_ACTION_POINTS));
    }

    public boolean jeSoubojUkoncen() {
        // Souboj končí, pokud hráč zemřel
        // nebo již neexistuje žádný živý nepřítel.
        return hrac.getZdravi() <= 0
                || nepratele.stream()
                .noneMatch(enemy -> enemy.getZdravi() > 0);
    }


    public String uderit(int cil) {
        // Ověření, zda zadaný index odpovídá existujícímu nepříteli.
        if (cil < 0 || cil >= nepratele.size()) {
            return "Neplatný cíl. Zadej platné číslo protivníka.";
        }

        NPC typek = nepratele.get(cil);

        // Nelze útočit na již poraženého protivníka.
        if (typek.getZdravi() <= 0) {
            return "Tento protivník už byl poražen.";
        }

        // Kontrola potřebných akčních bodů.
        if (actionPoints < Predmet.KUKRI.getCenaAkce()) {
            return "Nemáš dostatek akčních bodů pro útok kukri.";
        }

        // Kontrola dosahu zbraně.
        if (typek.getVzdalenost() > Predmet.KUKRI.getMaxDosah()) {
            return typek.getJmeno() + " je mimo dosah kukri.";
        }

        String vrat = "Zasáhl jsi " + typek.getJmeno()
                + ". Zdraví před zásahem: " + typek.getZdravi();

        typek.uberZdravi(Predmet.KUKRI.getSilaUcinku());

        vrat += " -> " + typek.getZdravi() + ".";

        // Akční body odečteme až po úspěšném zásahu.
        actionPoints -= Predmet.KUKRI.getCenaAkce();

        if (actionPoints <= 0 && !jeSoubojUkoncen()) {
            vrat += "\n" + ukonciTah();
        }

        return vrat;
    }


    public String vrhnout(int cil) {
        // Nejprve ověříme platnost cíle.
        if (cil < 0 || cil >= nepratele.size()) {
            return "Neplatný cíl. Zadej platné číslo protivníka.";
        }

        NPC typek = nepratele.get(cil);

        if (typek.getZdravi() <= 0) {
            return "Tento protivník už byl poražen.";
        }

        // Kontrola dostupnosti vrhacího nože.
        if (hrac.pocetPredmetu(Predmet.VRHACI_NUZ) <= 0) {
            return "Nemáš žádný vrhací nůž.";
        }

        // Kontrola akčních bodů.
        if (actionPoints < Predmet.VRHACI_NUZ.getCenaAkce()) {
            return "Nemáš dostatek akčních bodů pro vržení nože.";
        }

        // Kontrola dosahu.
        if (typek.getVzdalenost() > Predmet.VRHACI_NUZ.getMaxDosah()) {
            return typek.getJmeno() + " je mimo dosah vrhacího nože.";
        }

        String vrat = "Zasáhl jsi " + typek.getJmeno()
                + ". Zdraví před zásahem: " + typek.getZdravi();

        typek.uberZdravi(Predmet.VRHACI_NUZ.getSilaUcinku());

        // Nůž i akční body spotřebujeme pouze při úspěšném zásahu.
        hrac.odeberPredmet(Predmet.VRHACI_NUZ, 1);
        actionPoints -= Predmet.VRHACI_NUZ.getCenaAkce();

        vrat += " -> " + typek.getZdravi() + ".";

        if (actionPoints <= 0 && !jeSoubojUkoncen()) {
            vrat += "\n" + ukonciTah();
        }

        return vrat;
    }



    public String ukonciTah() {
        String vrat = "\nTAH NEPŘÁTEL\n------------\n";

        for (NPC enemy : nepratele) {
            if (enemy.getZdravi() > 0) {
                // Uložíme původní vzdálenost před akcí nepřítele.
                int puvodniVzdalenost = enemy.getVzdalenost();

                vrat += enemy.getJmeno() + " útočí. Zdraví Daniela: "
                        + hrac.getZdravi();

                // Nepřítel provede svůj tah.
                enemy.udelejTah(hrac);

                vrat += " -> " + hrac.getZdravi() + "\n";

                // Porovnáme vzdálenost před a po tahu.
                int novaVzdalenost = enemy.getVzdalenost();

                if (novaVzdalenost < puvodniVzdalenost) {
                    vrat += enemy.getJmeno() + " se přiblížil. Vzdálenost: "
                            + puvodniVzdalenost + " -> " + novaVzdalenost + ".\n";
                } else if (novaVzdalenost > puvodniVzdalenost) {
                    vrat += enemy.getJmeno() + " se vzdálil. Vzdálenost: "
                            + puvodniVzdalenost + " -> " + novaVzdalenost + ".\n";
                }
            }

            // Pokud hráč zemřel, další nepřátelé už neútočí.
            if (hrac.getZdravi() <= 0) {
                break;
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

    /**
     * Použije trubkovou bombu a poškodí všechny živé nepřátele v jejím dosahu.
     * Bomba i akční body se spotřebují pouze při zásahu alespoň jednoho nepřítele.
     */
    public String bum() {
        // Kontrola dostupnosti bomby.
        if (hrac.pocetPredmetu(Predmet.TRUBKOVA_BOMBA) <= 0) {
            return "Nemáš žádnou trubkovou bombu.";
        }

        // Kontrola akčních bodů.
        if (actionPoints < Predmet.TRUBKOVA_BOMBA.getCenaAkce()) {
            return "Nemáš dostatek akčních bodů pro použití bomby.";
        }

        // Zjistíme, zda je v dosahu alespoň jeden živý nepřítel.
        boolean zasazitelnyNepritel = nepratele.stream().anyMatch(enemy ->
                enemy.getZdravi() > 0
                        && enemy.getVzdalenost() <= Predmet.TRUBKOVA_BOMBA.getMaxDosah()
        );

        if (!zasazitelnyNepritel) {
            return "V dosahu bomby není žádný živý protivník. Bomba nebyla spotřebována.";
        }

        String vrat = "Hodil jsi trubkovou bombu!\n";

        // Bomba poškodí všechny živé nepřátele v dosahu.
        for (NPC enemy : nepratele) {
            if (enemy.getZdravi() > 0
                    && enemy.getVzdalenost() <= Predmet.TRUBKOVA_BOMBA.getMaxDosah()) {

                vrat += enemy.getJmeno() + " | zdraví před výbuchem: "
                        + enemy.getZdravi();

                enemy.uberZdravi(Predmet.TRUBKOVA_BOMBA.getSilaUcinku());

                vrat += " -> " + enemy.getZdravi() + "\n";
            }
        }

        // Spotřebování bomby a akčních bodů po úspěšném použití.
        hrac.odeberPredmet(Predmet.TRUBKOVA_BOMBA, 1);
        actionPoints -= Predmet.TRUBKOVA_BOMBA.getCenaAkce();

        if (actionPoints <= 0 && !jeSoubojUkoncen()) {
            vrat += "\n" + ukonciTah();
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


    /**
     * Použije lysohlávku a doplní hráči akční body.
     * Počet AP nikdy nesmí překročit maximální povolenou hodnotu.
     */
    public String posilit() {
        // Hráč nemá žádnou lysohlávku.
        if (hrac.pocetPredmetu(Predmet.LYSOHLAVKA) <= 0) {
            return "Nemáš žádnou lysohlávku.";
        }

        // Hráč už dosáhl maximálního počtu AP.
        if (actionPoints >= MAX_ACTION_POINTS) {
            return "Už máš maximální počet akčních bodů.";
        }

        int puvodniAP = actionPoints;

        // Přidáme AP, ale nepřekročíme maximum 6.
        actionPoints = Math.min(
                actionPoints + Predmet.LYSOHLAVKA.getSilaUcinku(),
                MAX_ACTION_POINTS
        );

        // Použitá lysohlávka se odebere z inventáře.
        hrac.odeberPredmet(Predmet.LYSOHLAVKA, 1);

        return "Použil jsi lysohlávku. Akční body: "
                + puvodniAP + " -> " + actionPoints + ".";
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

}
