package cz.vse.daniel.prikazy;

import cz.vse.daniel.logika.Hra;

/**
 * Podpříkaz akcí "prozkoumat" – hráč prohledá sektor a najde předměty, které se v lokalitě vyskytují.
 * Každý sektor jde prozkoumat jen jednou, pak se příkaz v nabídce neukazuje (jako v ukázce v GDD).
 */
public class PrikazProzkoumat implements Prikaz {

    private final Hra hra;

    public PrikazProzkoumat(Hra hra) {
        this.hra = hra;
    }

    @Override
    public String getNazev() {
        return "prozkoumat";
    }

    @Override
    public String getPopis() {
        return "prohledáš sektor a najdeš předměty (každý sektor jen jednou)";
    }

    @Override
    public boolean jeDostupny() {
        return hra.getSpravceSetkani().lzeProzkoumat(hra.getHrac());
    }

    @Override
    public String proved(String[] parametry) {
        return hra.getSpravceSetkani().prozkoumat(hra.getHrac());
    }
}
