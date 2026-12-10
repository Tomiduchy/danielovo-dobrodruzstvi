package cz.vse.daniel.prikazy;

import cz.vse.daniel.logika.Hra;
import cz.vse.daniel.model.TypPredmetu;

/**
 * Bojový příkaz "posilit" – sníš lysohlávky a získáš 2 akční body navíc.
 */
public class PrikazPosilit implements Prikaz {

    private final Hra hra;

    public PrikazPosilit(Hra hra) {
        this.hra = hra;
    }

    @Override
    public String getNazev() {
        return "posilit";
    }

    @Override
    public String getPopis() {
        return "sníš lysohlávky a získáš 2 akční body navíc";
    }

    /** Nabízí se jen tehdy, když má hráč lysohlávky. */
    @Override
    public boolean jeDostupny() {
        return hra.getHrac().getInventar().obsahuje(TypPredmetu.LYSOHLAVKY);
    }

    @Override
    public String proved(String[] parametry) {
        return hra.getSouboj().posilit();
    }
}
