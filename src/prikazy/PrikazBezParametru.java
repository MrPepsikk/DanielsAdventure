package prikazy;

/** Příkaz, který nepotřebuje žádné argumenty. */
public class PrikazBezParametru implements IPrikaz {
    private final String nazev;
    private final String popis;
    // Runnable představuje akci, která nic nepřijímá ani nevrací.
    private final Runnable akce;

    public PrikazBezParametru(String nazev, String popis, Runnable akce) {
        this.nazev = nazev;
        this.popis = popis;
        this.akce = akce;
    }

    @Override
    public String getNazev() { return nazev; }

    @Override
    public String getPopis() { return popis; }

    @Override
    public int getPocetParametru() { return 0; }

    @Override
    public void proved(String[] parametry) {
        akce.run();
    }
}
