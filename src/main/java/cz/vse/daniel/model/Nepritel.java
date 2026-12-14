package cz.vse.daniel.model;

import java.util.List;

/** Nepřítel – útočí hned po setkání. */
public class Nepritel extends Npc {

    private final boolean boss;

    public Nepritel(String id, String jmeno, int zdravi, int utok, int dosah,
                    List<TypPredmetu> korist, String dialog, boolean boss) {
        super(id, jmeno, zdravi, utok, dosah, korist, dialog);
        this.boss = boss;
        this.nepratelske = true;
    }

    public boolean jeBoss() {
        return boss;
    }

    @Override
    public Npc kopie() {
        return new Nepritel(getId(), getJmeno(), getMaxZdravi(), getUtok(), getDosah(), getPredmety(), getDialog(), boss);
    }

    @Override
    public String getDruh() {
        return boss ? "boss" : "nepřátelské";
    }
}
