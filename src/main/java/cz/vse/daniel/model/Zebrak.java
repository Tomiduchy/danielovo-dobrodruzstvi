package cz.vse.daniel.model;

import java.util.List;

/** Bezdomovec – žebrá a po odmítnutí může zaútočit. */
public class Zebrak extends Npc {

    public Zebrak(String id, String jmeno, int zdravi, int utok, int dosah,
                  List<TypPredmetu> coChce, String dialog) {
        super(id, jmeno, zdravi, utok, dosah, coChce, dialog);
    }

    @Override
    public Npc kopie() {
        return new Zebrak(getId(), getJmeno(), getMaxZdravi(), getUtok(), getDosah(), getPredmety(), getDialog());
    }

    @Override
    public String getDruh() {
        return "neutrální, žebrá";
    }
}
