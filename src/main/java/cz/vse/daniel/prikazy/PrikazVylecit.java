package cz.vse.daniel.prikazy;

import cz.vse.daniel.logika.Hra;
import cz.vse.daniel.model.TypPredmetu;

/**
 * Bojový příkaz "vylecit" – vypiješ pivo a vyléčíš se (nestojí akční body).
 */
public class PrikazVylecit implements Prikaz {

    private final Hra hra;

    public PrikazVylecit(Hra hra) {
        this.hra = hra;
    }

    @Override
    public String getNazev() {
        return "vylecit";
    }

    @Override
    public String getPopis() {
        return "vypiješ pivo a vyléčíš se (nestojí akční body)";
    }

    /** Nabízí se jen tehdy, když má hráč pivo. */
    @Override
    public boolean jeDostupny() {
        return hra.getHrac().getInventar().obsahuje(TypPredmetu.PIVO);
    }

    @Override
    public String proved(String[] parametry) {
        return hra.getSouboj().vylecit();
    }
}
