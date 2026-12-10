package predmety;

public enum Predmet
{
    //prozatim
    KUKRI("Kukri", 35, 15, 2),
    VRHACI_NUZ("Vrhací nůž", 25, 1000, 1),
    TRUBKOVA_BOMBA("Trubková bomba", 80, 80, 3),
    PIVO("Pivo", 10, 0, 0),
    LYSOHLAVKA("Lysohlávka", 20, 0, 0),
    POTRAVINY("Potraviny", 15, 0, 0);

    private final String nazev;


    private final int silaUcinku;
    private final int maxDosah;
    private final int cenaAkce;

    Predmet(String nazev,  int silaUcinku, int maxDosah, int cenaAkce) {
        this.nazev = nazev;

        this.silaUcinku = silaUcinku;
        this.maxDosah = maxDosah;
        this.cenaAkce = cenaAkce;
    }

    public String getNazev() {
        return nazev;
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
