package cz.vse.daniel.prikazy;

import cz.vse.daniel.logika.Hra;
import cz.vse.daniel.model.Hrac;

/**
 * Podpříkaz akcí "jit_zpet" – hráč se vrátí o jeden sektor.
 */
public class PrikazJitZpet implements Prikaz {

    private final Hra hra;

    public PrikazJitZpet(Hra hra) {
        this.hra = hra;
    }

    @Override
    public String getNazev() {
        return "jit_zpet";
    }

    @Override
    public String getPopis() {
        return "vrátíš se o jeden sektor zpět";
    }

    /** Zpět jde jít jen tehdy, když hráč není v prvním sektoru. */
    @Override
    public boolean jeDostupny() {
        return !hra.getHrac().jeNaZacatkuLokality();
    }

    @Override
    public String proved(String[] parametry) {
        Hrac hrac = hra.getHrac();
        if (!hrac.jdiDoPredchozihoSektoru()) {
            return "Jsi na začátku lokality, zpět už to nejde.";
        }
        return "Vrátil ses do sektoru " + hrac.getSektor() + " z "
                + hrac.getLokalita().getPocetSektoru() + ".";
    }
}
