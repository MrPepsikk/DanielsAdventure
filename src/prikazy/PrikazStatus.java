package prikazy;

import postavy.Hrac;

public class PrikazStatus extends PrikazBezParametru {
    public PrikazStatus(Hrac hrac) {
        super("status", "Zobrazí zdraví, lokaci a sektor.",
                () -> System.out.println(hrac.vypisStatus()));
    }
}
