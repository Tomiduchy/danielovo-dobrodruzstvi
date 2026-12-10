package cz.vse.daniel.model.npc;

/**
 * Druhy postav (NPC) podle kapitoly 5 a 6 v GDD.
 *
 * GDD rozlišuje nepřátelská a neutrální NPC. Nepřátelská rovnou útočí (a dva z nich
 * jsou bossové), neutrální buď žebrají, nebo obchodují.
 */
public enum DruhNpc {

    NEPRITEL("nepřátelské"),
    BOSS("boss"),
    ZEBRAK("neutrální, žebrá"),
    OBCHODNIK("neutrální, obchoduje");

    /** Popis druhu pro hráče. */
    private final String popis;

    DruhNpc(String popis) {
        this.popis = popis;
    }

    public String getPopis() {
        return popis;
    }
}
