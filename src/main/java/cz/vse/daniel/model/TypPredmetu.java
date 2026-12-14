package cz.vse.daniel.model;

/** Druhy předmětů ve hře. */
public enum TypPredmetu {
    KUKRI("Kukri"),
    VRHACI_NUZ("vrhací nože"),
    TRUBKOVA_BOMBA("trubkové bomby"),
    PIVO("pivo"),
    LYSOHLAVKY("lysohlávky"),
    POTRAVINY("potraviny");

    private final String nazev;

    TypPredmetu(String nazev) {
        this.nazev = nazev;
    }

    public String getNazev() {
        return nazev;
    }
}
