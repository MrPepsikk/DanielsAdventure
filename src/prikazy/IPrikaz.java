package prikazy;

public interface IPrikaz {
    String getNazev();
    String getPopis();
    int getPocetParametru();

    void proved(String[] parametry);

    default String getPouziti() {
        return getNazev();
    }
}
