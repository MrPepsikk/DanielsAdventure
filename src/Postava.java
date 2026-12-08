public abstract class Postava {
    private String jmeno;
    private int zdravi;
    private int maximalniZdravi;

// dobrý večer
    public Postava(String jmeno, int zdravi, int maximalniZdravi) {
        this.jmeno = jmeno;
        this.zdravi = zdravi;
        this.maximalniZdravi = maximalniZdravi;
    }

    public String getJmeno() {
        return jmeno;
    }

    void uberZdravi(int poskozeni)
    {
        //chyba kdyz poskozeni zaporn pak hodit
        if(zdravi - poskozeni < 0)
        {
            zdravi = 0;
        }
        else
        {
            zdravi = zdravi - poskozeni;
        }
    }
    void priberZdravi(int kolik)
    {
        //vstup by nemel byt zaporny
        if(zdravi + kolik > maximalniZdravi)
        {
            zdravi = maximalniZdravi;
        }
        else
        {
            zdravi = zdravi + kolik;
        }
    }

    int getZdravi()
    {
        return this.zdravi;
    }

    public int getMaximalniZdravi() {
        return maximalniZdravi;
    }
}
