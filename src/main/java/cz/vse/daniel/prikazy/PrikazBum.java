package cz.vse.daniel.prikazy;

import cz.vse.daniel.logika.Hra;
import cz.vse.daniel.model.TypPredmetu;

/**
 * Bojový příkaz "bum" – hodíš trubkovou bombu na všechny nepřátele (2 akční body).
 */
public class PrikazBum implements Prikaz {

    private final Hra hra;

    public PrikazBum(Hra hra) {
        this.hra = hra;
    }

    @Override
    public String getNazev() {
        return "bum";
    }

    @Override
    public String getPopis() {
        return "hodíš trubkovou bombu na všechny nepřátele (2 akční body)";
    }

    /** Nabízí se jen tehdy, když má hráč trubkovou bombu. */
    @Override
    public boolean jeDostupny() {
        return hra.getHrac().getInventar().obsahuje(TypPredmetu.TRUBKOVA_BOMBA);
    }

    @Override
    public String proved(String[] parametry) {
        return hra.getSouboj().bum();
    }
}
