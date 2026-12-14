package cz.vse.daniel.model;

import java.util.ArrayList;
import java.util.List;

/** Daniel – zdraví, poloha a inventář. */
public class Hrac {

    public static final int MAX_ZDRAVI = 20;
    public static final int LECENI_PIVEM = 5;

    private final Inventar inventar = new Inventar();
    private int zdravi = MAX_ZDRAVI;
    private Lokalita lokalita;
    private int sektor = 1;

    public Hrac(Lokalita start) {
        this.lokalita = start;
        inventar.pridej(TypPredmetu.KUKRI, 1);
    }

    public int getZdravi() {
        return zdravi;
    }

    public void setZdravi(int zdravi) {
        this.zdravi = Math.max(0, Math.min(MAX_ZDRAVI, zdravi));
    }

    public String vypijPivo() {
        if (zdravi == MAX_ZDRAVI) {
            return "Už máš plné zdraví.";
        }
        if (!inventar.odeber(TypPredmetu.PIVO)) {
            return "Nemáš žádné pivo.";
        }
        setZdravi(zdravi + LECENI_PIVEM);
        return "Vypil jsi pivo. Zdraví: " + zdravi + "/" + MAX_ZDRAVI;
    }

    public boolean jeNaKonci() {
        return sektor == lokalita.getPocetSektoru();
    }

    public boolean jeNaZacatku() {
        return sektor == 1;
    }

    public boolean jdiDal() {
        if (jeNaKonci()) {
            return false;
        }
        sektor++;
        return true;
    }

    public boolean jdiZpet() {
        if (jeNaZacatku()) {
            return false;
        }
        sektor--;
        return true;
    }

    public List<Lokalita> getDostupneLokality() {
        List<Lokalita> dostupne = new ArrayList<>();
        if (jeNaKonci()) {
            dostupne.addAll(lokalita.getVychodyVpred());
        }
        if (jeNaZacatku()) {
            dostupne.addAll(lokalita.getVychodyZpet());
        }
        return dostupne;
    }

    /** Přejde do sousední lokality, vrací true při cestě vpřed. */
    public boolean prejdi(Lokalita cil) {
        if (!getDostupneLokality().contains(cil)) {
            throw new IllegalArgumentException("Do lokality " + cil.getNazev() + " se odsud nedostaneš.");
        }
        boolean vpred = jeNaKonci() && lokalita.getVychodyVpred().contains(cil);
        lokalita = cil;
        sektor = vpred ? 1 : cil.getPocetSektoru();
        return vpred;
    }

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
