package cz.vse.daniel.prikazy;

import cz.vse.daniel.logika.Hra;

/**
 * Bojový příkaz "vyhnout" – 50% šance uhnout útokům v tahu nepřátel (1 akční bod, ukončí tah).
 */
public class PrikazVyhnout implements Prikaz {

    private final Hra hra;

    public PrikazVyhnout(Hra hra) {
        this.hra = hra;
    }

    @Override
    public String getNazev() {
        return "vyhnout";
    }

    @Override
    public String getPopis() {
        return "50% šance uhnout útokům v tahu nepřátel (1 akční bod, ukončí tah)";
    }

    @Override
    public String proved(String[] parametry) {
        return hra.getSouboj().vyhnout();
    }
}
