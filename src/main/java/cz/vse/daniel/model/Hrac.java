package cz.vse.daniel.model;

import java.util.Objects;

/**
 * Hráč – tedy Daniel. Pamatuje si své zdraví, kde se právě nachází
 * (lokalita a číslo sektoru) a co má v inventáři.
 */
public class Hrac {

    /** Maximální zdraví hráče (podle ukázky v GDD je to 20). */
    public static final int MAX_ZDRAVI = 20;

    /** O kolik zdraví se hráč vyléčí jedním pivem. */
    public static final int LECENI_PIVEM = 5;

    private int zdravi;
    private Lokalita lokalita;
    private int sektor;
    private final Inventar inventar = new Inventar();

    /**
     * Vytvoří hráče na začátku hry: plné zdraví, první sektor startovní lokality
     * a v inventáři kukri (podle GDD ji hráč dostane hned na začátku).
     *
     * @param startovniLokalita lokalita, kde hra začíná
     */
    public Hrac(Lokalita startovniLokalita) {
        this.lokalita = Objects.requireNonNull(startovniLokalita);
        this.sektor = 1;
        this.zdravi = MAX_ZDRAVI;
        this.inventar.pridej(TypPredmetu.KUKRI, 1);
    }

    public int getZdravi() {
        return zdravi;
    }

    /**
     * Nastaví zdraví. Hodnota se vždy "ořízne" do rozsahu 0 až {@link #MAX_ZDRAVI},
     * takže hráč nikdy nemůže mít víc než maximum ani záporné zdraví.
     */
    public void setZdravi(int zdravi) {
        this.zdravi = Math.max(0, Math.min(MAX_ZDRAVI, zdravi));
    }

    /** @return true, když má hráč plné zdraví */
    public boolean maPlneZdravi() {
        return zdravi == MAX_ZDRAVI;
    }

    /**
     * Vyléčí hráče o zadaný počet bodů (maximálně do plného zdraví).
     *
     * @param body kolik zdraví přidat
     */
    public void vylec(int body) {
        setZdravi(zdravi + body);
    }

    /** @return true, když je hráč v posledním sektoru své lokality */
    public boolean jeNaKonciLokality() {
        return sektor == lokalita.getPocetSektoru();
    }

    /** @return true, když je hráč v prvním sektoru své lokality */
    public boolean jeNaZacatkuLokality() {
        return sektor == 1;
    }

    /**
     * Posune hráče o jeden sektor dál.
     *
     * @return true, když se posun povedl; false, když už je hráč na konci lokality
     */
    public boolean jdiDoDalsihoSektoru() {
        if (jeNaKonciLokality()) {
            return false;
        }
        sektor++;
        return true;
    }

    /**
     * Vrátí hráče o jeden sektor zpět.
     *
     * @return true, když se posun povedl; false, když už je hráč v prvním sektoru
     */
    public boolean jdiDoPredchozihoSektoru() {
        if (jeNaZacatkuLokality()) {
            return false;
        }
        sektor--;
        return true;
    }

    public Lokalita getLokalita() {
        return lokalita;
    }

    public int getSektor() {
        return sektor;
    }

    public Inventar getInventar() {
        return inventar;
    }
}
