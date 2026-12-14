package cz.vse.daniel.model;

import java.util.List;

/** Nomád nebo renegát – vyměňuje předměty a dá se okrást. */
public class Obchodnik extends Npc {

    private final int sanceKradeze;

    public Obchodnik(String id, String jmeno, int zdravi, int utok, int dosah,
                     List<TypPredmetu> zbozi, String dialog, int sanceKradeze) {
        super(id, jmeno, zdravi, utok, dosah, zbozi, dialog);
        if (zbozi.size() < 2) {
            throw new IllegalArgumentException("Obchodník " + id + " potřebuje aspoň 2 druhy zboží.");
        }
        this.sanceKradeze = sanceKradeze;
    }

    public int getSanceKradeze() {
        return sanceKradeze;
    }

    @Override
    public Npc kopie() {
        return new Obchodnik(getId(), getJmeno(), getMaxZdravi(), getUtok(), getDosah(), getPredmety(), getDialog(), sanceKradeze);
    }

    @Override
    public String getDruh() {
        return "neutrální, obchoduje";
    }
}
