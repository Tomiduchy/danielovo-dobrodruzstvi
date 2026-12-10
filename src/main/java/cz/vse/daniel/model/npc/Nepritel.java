package cz.vse.daniel.model.npc;

/**
 * Nepřátelská postava – po setkání hned útočí.
 *
 * Patří sem výběrčí daní, ochranka a voják. Bossové (manažer a predátor)
 * jsou také nepřátelé, jen mají příznak {@code boss}.
 */
public class Nepritel extends Npc {

    /** true pro bosse (manažer, predátor). */
    private final boolean boss;

    public Nepritel(String id, String jmeno, int maxZdravi, int utok, int dosah, String dialog, boolean boss) {
        super(id, jmeno, maxZdravi, utok, dosah, dialog);
        this.boss = boss;
    }

    public boolean isBoss() {
        return boss;
    }

    @Override
    public DruhNpc getDruh() {
        return boss ? DruhNpc.BOSS : DruhNpc.NEPRITEL;
    }

    /** Nepřítel útočí vždy. */
    @Override
    public boolean jeNepratelske() {
        return true;
    }

    @Override
    public Npc vytvorKopii() {
        return new Nepritel(getId(), getJmeno(), getMaxZdravi(), getUtok(), getDosah(), getDialog(), boss);
    }
}
