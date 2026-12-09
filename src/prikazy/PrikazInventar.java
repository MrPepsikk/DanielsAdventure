package prikazy;

import hra.HerniLogika;

/** Otevře nabídku inventáře. */
public class PrikazInventar extends PrikazBezParametru {
    public PrikazInventar(HerniLogika hra) {
        super("inventar", "Zobrazí inventář a možnost léčení.", hra::inventar);
    }
}
