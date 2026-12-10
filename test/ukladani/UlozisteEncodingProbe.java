package ukladani;

import mapa.Lokace;
import mapa.Sektor;
import postavy.Hrac;
import predmety.Predmet;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class UlozisteEncodingProbe {
    public static void main(String[] args) {
        Lokace lokace = new Lokace("Český les", new ArrayList<>(
                List.of(new Sektor(new HashMap<>(), new ArrayList<>()))));
        Hrac hrac = new Hrac("Daniel", 20, 20, new HashMap<>(), lokace, 1);
        new Uloziste(Path.of(args[0])).uloz(hrac, new HashMap<Predmet, Integer>());
    }
}
