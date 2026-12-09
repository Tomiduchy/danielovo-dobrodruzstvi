package cz.vse.daniel.model;

import java.util.ArrayList;
import java.util.List;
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

    /**
     * Vrátí lokality, do kterých může hráč z aktuálního místa přejít.
     * <ul>
     *     <li>z posledního sektoru se dá jít východy vpřed,</li>
     *     <li>z prvního sektoru se dá vrátit východy zpět.</li>
     * </ul>
     * Uprostřed lokality je seznam prázdný.
     *
     * @return seznam dostupných lokalit (může být prázdný)
     */
    public List<Lokalita> getDostupneLokality() {
        List<Lokalita> dostupne = new ArrayList<>();
        if (jeNaKonciLokality()) {
            dostupne.addAll(lokalita.getVychodyVpred());
        }
        if (jeNaZacatkuLokality()) {
            dostupne.addAll(lokalita.getVychodyZpet());
        }
        return dostupne;
    }

    /**
     * Přesune hráče do jiné lokality, pokud je to z aktuálního místa povolené.
     * Při cestě vpřed hráč začíná v prvním sektoru nové lokality,
     * při návratu zpět se objeví v jejím posledním sektoru (přišel přece z jejího konce).
     *
     * @param cil lokalita, kam chce hráč jít
     * @return true, když přechod proběhl; false, když tam odsud cesta nevede
     */
    public boolean prejdiDo(Lokalita cil) {
        if (jeNaKonciLokality() && lokalita.getVychodyVpred().contains(cil)) {
            lokalita = cil;
            sektor = 1;
            return true;
        }
        if (jeNaZacatkuLokality() && lokalita.getVychodyZpet().contains(cil)) {
            lokalita = cil;
            sektor = cil.getPocetSektoru();
            return true;
        }
        return false;
    }

    /**
     * Přímo nastaví polohu hráče – používá se při načítání uložené hry.
     *
     * @param lokalita nová lokalita
     * @param sektor   číslo sektoru (1 až počet sektorů lokality)
     * @throws IllegalArgumentException když sektor v lokalitě neexistuje
     */
    public void nastavPolohu(Lokalita lokalita, int sektor) {
        if (sektor < 1 || sektor > lokalita.getPocetSektoru()) {
            throw new IllegalArgumentException("Sektor " + sektor + " v lokalitě " + lokalita.getNazev() + " neexistuje.");
        }
        this.lokalita = lokalita;
        this.sektor = sektor;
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
