package cz.vse.daniel.model.npc;

import cz.vse.daniel.model.TypPredmetu;

import java.util.Collections;
import java.util.List;

/**
 * Obchodník – v GDD nomád a renegát. Nabídne hráči výměnu jednoho předmětu za jiný.
 * Dá se okrást o předmět, který nabízí; když krádež selže, jde do boje.
 */
public class Obchodnik extends NeutralniNpc {

    /** Předměty, se kterými obchoduje. */
    private final List<TypPredmetu> zbozi;

    /** Pravděpodobnost (0–100 %), že se ho podaří okrást. */
    private final int sanceKradeze;

    public Obchodnik(String id, String jmeno, int maxZdravi, int utok, int dosah, String dialog,
                     List<TypPredmetu> zbozi, int sanceKradeze) {
        super(id, jmeno, maxZdravi, utok, dosah, dialog);
        if (zbozi == null || zbozi.size() < 2) {
            throw new IllegalArgumentException("Obchodník '" + id + "' musí mít alespoň dva druhy zboží.");
        }
        if (sanceKradeze < 0 || sanceKradeze > 100) {
            throw new IllegalArgumentException("Šance krádeže musí být 0 až 100 %.");
        }
        this.zbozi = List.copyOf(zbozi);
        this.sanceKradeze = sanceKradeze;
    }

    /** @return předměty, se kterými obchoduje (jen pro čtení) */
    public List<TypPredmetu> getZbozi() {
        return Collections.unmodifiableList(zbozi);
    }

    public int getSanceKradeze() {
        return sanceKradeze;
    }

    @Override
    public DruhNpc getDruh() {
        return DruhNpc.OBCHODNIK;
    }

    @Override
    public Npc vytvorKopii() {
        return new Obchodnik(getId(), getJmeno(), getMaxZdravi(), getUtok(), getDosah(), getDialog(),
                zbozi, sanceKradeze);
    }
}
