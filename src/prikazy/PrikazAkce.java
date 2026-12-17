package prikazy;

import hra.HerniLogika;

public class PrikazAkce extends PrikazBezParametru {
    public PrikazAkce(HerniLogika hra) {
        super("akce", "Zobrazí dostupné herní akce.", hra::akce);
    }
}
