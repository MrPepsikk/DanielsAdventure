package postavy;

public abstract class Postava {
    private String jmeno;
    private int zdravi;
    private int maximalniZdravi;

// dobrý večer
public Postava(String jmeno, int zdravi, int maximalniZdravi) {
    if (maximalniZdravi < 0 || zdravi < 0 || zdravi > maximalniZdravi) {
        throw new IllegalArgumentException("Neplatné počáteční zdraví.");
    }

    this.jmeno = jmeno;
    this.zdravi = zdravi;
    this.maximalniZdravi = maximalniZdravi;
}

    public String getJmeno() {
        return jmeno;
    }

    public void uberZdravi(int poskozeni) {
        if (poskozeni < 0) {
            throw new IllegalArgumentException("Poškození nesmí být záporné.");
        }

        zdravi = Math.max(0, zdravi - poskozeni);
    }

    public void priberZdravi(int kolik) {
        if (kolik < 0) {
            throw new IllegalArgumentException("Léčení nesmí být záporné.");
        }

        if (kolik > maximalniZdravi - zdravi) {
            zdravi = maximalniZdravi;
        } else {
            zdravi += kolik;
        }
    }

    public int getZdravi()
    {
        return this.zdravi;
    }

    public int getMaximalniZdravi() {
        return maximalniZdravi;
    }
}
