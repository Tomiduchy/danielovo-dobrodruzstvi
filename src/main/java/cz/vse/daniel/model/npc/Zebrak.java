package cz.vse.daniel.model.npc;

import cz.vse.daniel.model.TypPredmetu;

import java.util.Collections;
import java.util.List;

/**
 * Žebrák – v GDD bezdomovec. Bude po hráči žebrat pivo nebo lysohlávky.
 * Když mu hráč nic nedá, je šance, že na něj zaútočí.
 */
public class Zebrak extends NeutralniNpc {

    /** Předměty, o které žebrák žebrá. */
    private final List<TypPredmetu> coChce;

    public Zebrak(String id, String jmeno, int maxZdravi, int utok, int dosah, String dialog,
                  List<TypPredmetu> coChce) {
        super(id, jmeno, maxZdravi, utok, dosah, dialog);
        if (coChce == null || coChce.isEmpty()) {
            throw new IllegalArgumentException("Žebrák '" + id + "' musí o něco žebrat.");
        }
        this.coChce = List.copyOf(coChce);   // nezměnitelná kopie
    }

    /** @return předměty, o které žebrá (jen pro čtení) */
    public List<TypPredmetu> getCoChce() {
        return Collections.unmodifiableList(coChce);
    }

    @Override
    public DruhNpc getDruh() {
        return DruhNpc.ZEBRAK;
    }

    @Override
    public Npc vytvorKopii() {
        return new Zebrak(getId(), getJmeno(), getMaxZdravi(), getUtok(), getDosah(), getDialog(), coChce);
    }
}
