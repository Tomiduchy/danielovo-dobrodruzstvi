package cz.vse.daniel.prikazy;

import cz.vse.daniel.logika.Hra;
import cz.vse.daniel.model.Hrac;

/**
 * Podpříkaz akcí "jit_dal" – hráč postoupí o jeden sektor dál.
 */
public class PrikazJitDal implements Prikaz {

    private final Hra hra;

    public PrikazJitDal(Hra hra) {
        this.hra = hra;
    }

    @Override
    public String getNazev() {
        return "jit_dal";
    }

    @Override
    public String getPopis() {
        return "postoupíš o jeden sektor dál";
    }

    /** Dál jde jít jen tehdy, když hráč ještě není v posledním sektoru. */
    @Override
    public boolean jeDostupny() {
        return !hra.getHrac().jeNaKonciLokality();
    }

    @Override
    public String proved(String[] parametry) {
        Hrac hrac = hra.getHrac();
        if (!hrac.jdiDoDalsihoSektoru()) {
            return "Jsi na konci lokality, dál už to nejde.";
        }
        // Co se v novém sektoru stane (setkání, souboj), řeší SpravceSetkani
        return "Vstoupil jsi do sektoru " + hrac.getSektor() + " z "
                + hrac.getLokalita().getPocetSektoru() + ". "
                + hra.getSpravceSetkani().vstupDoSektoru(hra);
    }
}
