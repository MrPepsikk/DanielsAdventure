package prikazy;

/** Společné rozhraní všech herních příkazů. */
public interface IPrikaz {
    String getNazev();
    String getPopis();
    int getPocetParametru();

    /** Provede příkaz s argumenty bez samotného názvu příkazu. */
    void proved(String[] parametry);

    default String getPouziti() {
        return getNazev();
    }
}
