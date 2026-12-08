package cz.vse.daniel.model;

/**
 * Výčet všech druhů předmětů, které se ve hře vyskytují (podle kapitoly 4 v GDD).
 *
 * Používáme enum, protože druhů předmětů je pevně daný počet
 * a překladač tak sám ohlídá, že nepoužijeme neexistující předmět.
 */
public enum TypPredmetu {

    KUKRI("Kukri", true),
    VRHACI_NUZ("vrhací nože", false),
    TRUBKOVA_BOMBA("trubkové bomby", false),
    PIVO("pivo", false),
    LYSOHLAVKY("lysohlávky", false),
    POTRAVINY("potraviny", false);

    /** Název předmětu tak, jak se vypisuje hráči. */
    private final String nazev;

    /**
     * Jedinečný předmět má hráč nejvýš jednou a vypisuje se bez počtu
     * (to platí pro kukri, která má neomezené použití).
     */
    private final boolean jedinecny;

    TypPredmetu(String nazev, boolean jedinecny) {
        this.nazev = nazev;
        this.jedinecny = jedinecny;
    }

    public String getNazev() {
        return nazev;
    }

    public boolean isJedinecny() {
        return jedinecny;
    }
}
