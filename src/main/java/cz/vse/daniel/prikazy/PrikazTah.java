package cz.vse.daniel.prikazy;

import cz.vse.daniel.logika.Hra;

/**
 * Bojový příkaz "tah" – ukončíš svůj tah, na řadě jsou nepřátelé.
 */
public class PrikazTah implements Prikaz {

    private final Hra hra;

    public PrikazTah(Hra hra) {
        this.hra = hra;
    }

    @Override
    public String getNazev() {
        return "tah";
    }

    @Override
    public String getPopis() {
        return "ukončíš svůj tah, na řadě jsou nepřátelé";
    }

    @Override
    public String proved(String[] parametry) {
        return hra.getSouboj().ukoncitTah();
    }
}
