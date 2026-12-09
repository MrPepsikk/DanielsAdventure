package predmety;

public enum Predmet
{
    //prozatim
    KUKRI("Kukri", true, false, 35, 15, 2),
    VRHACI_NUZ("Vrhací nůž", true, true, 25, 1000, 1),
    TRUBKOVA_BOMBA("Trubková bomba", true, true, 80, 80, 3),
    PIVO("Pivo", false, true, 10, 0, 0),
    LYSOHLAVKA("Lysohlávka", false, true, 20, 0, 0),
    POTRAVINY("Potraviny", false, true, 15, 0, 0);

    private final String nazev;
    private final boolean zbran;
    private final boolean spotrebni;
    private final int silaUcinku;
    private final int maxDosah;
    private final int cenaAkce;

    Predmet(String nazev, boolean zbran, boolean spotrebni, int silaUcinku, int maxDosah, int cenaAkce) {
        this.nazev = nazev;
        this.zbran = zbran;
        this.spotrebni = spotrebni;
        this.silaUcinku = silaUcinku;
        this.maxDosah = maxDosah;
        this.cenaAkce = cenaAkce;
    }

    public String getNazev() {
        return nazev;
    }

    public boolean jeZbran() {
        return zbran;
    }

    public boolean jeSpotrebni() {
        return spotrebni;
    }

    public int getSilaUcinku() {
        return silaUcinku;
    }

    public int getMaxDosah() {
        return maxDosah;
    }

    public int getCenaAkce() {
        return cenaAkce;
    }

}
