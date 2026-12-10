package cz.vse.daniel.model.npc;

/**
 * Neutrální postava – sama neútočí, ale může se rozzlobit.
 *
 * Podle GDD se bezdomovec rozzlobí, když mu hráč nic nedá, a obchodník,
 * když ho hráč zkusí okrást a nepovede se to. Pak jde do boje jako nepřítel.
 *
 * Třída je abstraktní: konkrétní neutrální postavy jsou {@link Zebrak} a {@link Obchodnik}.
 */
public abstract class NeutralniNpc extends Npc {

    /** Rozzlobená postava se chová jako nepřítel. */
    private boolean rozzlobena = false;

    protected NeutralniNpc(String id, String jmeno, int maxZdravi, int utok, int dosah, String dialog) {
        super(id, jmeno, maxZdravi, utok, dosah, dialog);
    }

    /** Postava se rozzlobí a od teď je nepřátelská. */
    public void rozzlob() {
        rozzlobena = true;
    }

    @Override
    public boolean jeNepratelske() {
        return rozzlobena;
    }
}
