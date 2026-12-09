package prikazy;

import java.util.function.IntConsumer;

/** Příkaz v souboji, který přijímá číselnou značku nepřítele. */
public class PrikazSCilem implements IPrikaz {
    private final String nazev;
    private final String popis;
    private final IntConsumer akce;

    public PrikazSCilem(String nazev, String popis, IntConsumer akce) {
        this.nazev = nazev;
        this.popis = popis;
        this.akce = akce;
    }

    @Override
    public String getNazev() { return nazev; }

    @Override
    public String getPopis() { return popis; }

    @Override
    public int getPocetParametru() { return 1; }

    @Override
    public String getPouziti() { return nazev + " [číslo nepřítele]"; }

    @Override
    public void proved(String[] parametry) {
        int cil;
        try {
            cil = Integer.parseInt(parametry[0]);
        } catch (NumberFormatException e) {
            System.out.println("Značka nepřítele musí být celé číslo.");
            return;
        }
        // Kontrolu existence cíle a akčních bodů nadále řeší mechaniky.Souboj.
        akce.accept(cil);
    }
}
