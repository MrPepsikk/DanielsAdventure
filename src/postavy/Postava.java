package postavy;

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

    public void uberZdravi(int poskozeni)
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
    public void priberZdravi(int kolik)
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

    public int getZdravi()
    {
        return this.zdravi;
    }

    public int getMaximalniZdravi() {
        return maximalniZdravi;
    }
}
