package mechaniky;

import postavy.Hrac;
import postavy.NPC;
import predmety.Predmet;

import java.util.ArrayList;
import java.util.List;

public class Souboj {
    private static final int MAX_AKCNI_BODY = 3;

    private final Hrac hrac;
    private final List<NPC> nepratele;
    private int actionPoints;

    public Souboj(Hrac hrac, ArrayList<NPC> nepratele, int actionPoints) {
        this.hrac = hrac;
        this.nepratele = nepratele;
        this.actionPoints = Math.min(actionPoints, MAX_AKCNI_BODY);
    }

    public boolean jeSoubojUkoncen() {
        return hrac.getZdravi() <= 0
                || nepratele.stream().noneMatch(enemy -> enemy.getZdravi() > 0);
    }

    public String uderit(int cil) {
        if (!platnyCil(cil)) {
            return "Neplatný cíl útoku.";
        }
        if (actionPoints < Predmet.KUKRI.getCenaAkce()) {
            return "Nemáš dostatek akčních bodů pro útok kukri.";
        }

        NPC nepritel = nepratele.get(cil);
        if (nepritel.getZdravi() <= 0) {
            return "Tento protivník už byl poražen.";
        }
        if (nepritel.getVzdalenost() > Predmet.KUKRI.getMaxDosah()) {
            return nepritel.getJmeno() + " je mimo dosah kukri.";
        }

        String vysledek = "Zasáhl jsi " + nepritel.getJmeno() + ". Zdraví před zásahem: "
                + nepritel.getZdravi();
        nepritel.uberZdravi(Predmet.KUKRI.getSilaUcinku());
        vysledek += " -> " + nepritel.getZdravi() + ".";
        actionPoints -= Predmet.KUKRI.getCenaAkce();
        return ukonciPokudBezBodu(vysledek);
    }

    public String vrhnout(int cil) {
        if (!platnyCil(cil)) {
            return "Neplatný cíl pro vrhací nůž.";
        }
        NPC nepritel = nepratele.get(cil);
        if (nepritel.getZdravi() <= 0) {
            return "Tento protivník už byl poražen.";
        }
        if (hrac.pocetPredmetu(Predmet.VRHACI_NUZ) == 0) {
            return "Nemáš žádný vrhací nůž.";
        }
        if (actionPoints < Predmet.VRHACI_NUZ.getCenaAkce()) {
            return "Nemáš dostatek akčních bodů pro vržení nože.";
        }
        if (nepritel.getVzdalenost() > Predmet.VRHACI_NUZ.getMaxDosah()) {
            return nepritel.getJmeno() + " je mimo dosah vrhacího nože.";
        }

        String vysledek = "Zasáhl jsi " + nepritel.getJmeno() + ". Zdraví před zásahem: "
                + nepritel.getZdravi();
        nepritel.uberZdravi(Predmet.VRHACI_NUZ.getSilaUcinku());
        hrac.odeberPredmet(Predmet.VRHACI_NUZ, 1);
        vysledek += " -> " + nepritel.getZdravi() + ".";
        actionPoints -= Predmet.VRHACI_NUZ.getCenaAkce();
        return ukonciPokudBezBodu(vysledek);
    }

    public String ukonciTah() {
        StringBuilder vysledek = new StringBuilder("\nTAH NEPŘÁTEL\n------------\n");
        for (NPC nepritel : nepratele) {
            if (hrac.getZdravi() <= 0) {
                vysledek.append("Daniel padl. Zbývající nepřátelé už neútočí.\n");
                break;
            }
            if (nepritel.getZdravi() > 0) {
                int puvodniVzdalenost = nepritel.getVzdalenost();
                String akce = nepritel.udelejTah(hrac);
                vysledek.append(akce).append(" | Zdraví Daniela: ")
                        .append(hrac.getZdravi())
                        .append(" | vzdálenost: ").append(puvodniVzdalenost)
                        .append(" -> ").append(nepritel.getVzdalenost()).append('\n');
            }
        }
        if (hrac.getZdravi() > 0) {
            vysledek.append("Nepřátelský tah skončil. Začíná tvůj tah.");
            actionPoints = MAX_AKCNI_BODY;
        }
        return vysledek.toString();
    }

    public String vypsatStav() {
        StringBuilder stav = new StringBuilder("STAV SOUBOJE\n------------\n")
                .append(hrac.getJmeno()).append(" | Zdraví: ")
                .append(hrac.getZdravi()).append("/")
                .append(hrac.getMaximalniZdravi()).append(" | Akční body: ")
                .append(actionPoints).append('\n');
        for (int i = 0; i < nepratele.size(); i++) {
            NPC nepritel = nepratele.get(i);
            if (nepritel.getZdravi() > 0) {
                stav.append(i).append(": ").append(nepritel.getJmeno())
                        .append(" (zdraví: ").append(nepritel.getZdravi())
                        .append(", vzdálenost: ").append(nepritel.getVzdalenost())
                        .append(")\n");
            }
        }
        return stav.toString();
    }

    public String bum() {
        if (hrac.pocetPredmetu(Predmet.TRUBKOVA_BOMBA) == 0) {
            return "Nemáš žádnou trubkovou bombu.";
        }
        if (actionPoints < Predmet.TRUBKOVA_BOMBA.getCenaAkce()) {
            return "Nemáš dostatek akčních bodů pro použití bomby.";
        }
        List<NPC> zasiahnutelni = nepratele.stream()
                .filter(nepritel -> nepritel.getZdravi() > 0)
                .filter(nepritel -> nepritel.getVzdalenost() <= Predmet.TRUBKOVA_BOMBA.getMaxDosah())
                .toList();
        if (zasiahnutelni.isEmpty()) {
            return "Bombu nelze použít: žádný živý nepřítel není v dosahu.";
        }

        StringBuilder vysledek = new StringBuilder("Hodil jsi trubkovou bombu!\n");
        for (NPC nepritel : zasiahnutelni) {
            vysledek.append(nepritel.getJmeno()).append(" | zdraví před výbuchem: ")
                    .append(nepritel.getZdravi());
            nepritel.uberZdravi(Predmet.TRUBKOVA_BOMBA.getSilaUcinku());
            vysledek.append(" -> ").append(nepritel.getZdravi()).append('\n');
        }
        hrac.odeberPredmet(Predmet.TRUBKOVA_BOMBA, 1);
        actionPoints -= Predmet.TRUBKOVA_BOMBA.getCenaAkce();
        return actionPoints <= 0 && !jeSoubojUkoncen()
                ? vysledek + "\n" + ukonciTah() : vysledek.toString();
    }

    public String vylecit() {
        if (hrac.getZdravi() >= hrac.getMaximalniZdravi()) {
            return "Máš plné zdraví. Pivo si nech na později.";
        }
        if (hrac.pocetPredmetu(Predmet.PIVO) == 0) {
            return "Nemáš žádné pivo.";
        }

        int puvodniZdravi = hrac.getZdravi();
        hrac.priberZdravi(Predmet.PIVO.getSilaUcinku());
        hrac.odeberPredmet(Predmet.PIVO, 1);
        return "Vypil jsi pivo. Zdraví před léčením: " + puvodniZdravi
                + " -> " + hrac.getZdravi() + ".";
    }

    public String posilit() {
        if (hrac.pocetPredmetu(Predmet.LYSOHLAVKA) == 0) {
            return "Nemáš žádnou lysohlávku.";
        }

        if (actionPoints >= MAX_AKCNI_BODY) {
            return "Máš už maximální počet akčních bodů.";
        }

        int puvodniBody = actionPoints;

        actionPoints = Math.min(MAX_AKCNI_BODY,
                actionPoints + Predmet.LYSOHLAVKA.getSilaUcinku());

        hrac.odeberPredmet(Predmet.LYSOHLAVKA, 1);

        return "Použil jsi lysohlávku. Akční body: " + puvodniBody + " -> " + actionPoints + ".";
    }

    public String vyhnout() {
        if (actionPoints <= 0)
            return "Nemáš dostatek akčních bodů.";
        
        actionPoints--;

        if (Math.random() < 0.5) {
            actionPoints = MAX_AKCNI_BODY;
            return "Úspěšně ses vyhnul útoku.";
        }

        return "Vyhnutí se nezdařilo.\n" + ukonciTah();
    }

    private boolean platnyCil(int cil) {
        return cil >= 0 && cil < nepratele.size();
    }

    private String ukonciPokudBezBodu(String vysledek) {
        return actionPoints <= 0 && !jeSoubojUkoncen()
                ? vysledek + "\n" + ukonciTah() : vysledek;
    }
}
