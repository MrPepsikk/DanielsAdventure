/** Otevře nabídku pohybu, průzkumu a ukládání. */
public class PrikazAkce extends PrikazBezParametru {
    public PrikazAkce(HerniLogika hra) {
        super("akce", "Zobrazí dostupné herní akce.", hra::akce);
    }
}
