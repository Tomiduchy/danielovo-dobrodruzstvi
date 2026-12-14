package cz.vse.daniel.model;

import java.util.List;

/** Společný předek všech postav. */
public abstract class Npc {

    private final String id;
    private final String jmeno;
    private final int maxZdravi;
    private final int utok;
    private final int dosah;
    private final List<TypPredmetu> predmety;
    private final String dialog;
    private int zdravi;
    private int vzdalenost;
    private String znacka = "";
    protected boolean nepratelske;

    protected Npc(String id, String jmeno, int maxZdravi, int utok, int dosah,
                  List<TypPredmetu> predmety, String dialog) {
        if (maxZdravi < 1 || utok < 0 || dosah < 1) {
            throw new IllegalArgumentException("Postava " + id + " má špatné zdraví, útok nebo dosah.");
        }
        this.id = id;
        this.jmeno = jmeno;
        this.maxZdravi = maxZdravi;
        this.utok = utok;
        this.dosah = dosah;
        this.predmety = List.copyOf(predmety);
        this.dialog = dialog;
        this.zdravi = maxZdravi;
    }

    /** Nová postava se stejnými vlastnostmi a plným zdravím. */
    public abstract Npc kopie();

    public abstract String getDruh();

    public boolean jeNepratelske() {
        return nepratelske;
    }

    public void rozzlob() {
        nepratelske = true;
    }

    public void zran(int body) {
        zdravi = Math.max(0, zdravi - body);
    }

    public boolean jeZiva() {
        return zdravi > 0;
    }

    public String getId() {
        return id;
    }

    public String getJmeno() {
        return jmeno;
    }

    public int getMaxZdravi() {
        return maxZdravi;
    }

    public int getZdravi() {
        return zdravi;
    }

    public int getUtok() {
        return utok;
    }

    public int getDosah() {
        return dosah;
    }

    /** Žebrák: co chce, obchodník: co nabízí, nepřítel: co vždy upustí. */
    public List<TypPredmetu> getPredmety() {
        return predmety;
    }

    public String getDialog() {
        return dialog;
    }

    public int getVzdalenost() {
        return vzdalenost;
    }

    public void setVzdalenost(int vzdalenost) {
        this.vzdalenost = Math.max(0, vzdalenost);
    }

    public String getZnacka() {
        return znacka;
    }

    public void setZnacka(String znacka) {
        this.znacka = znacka;
    }

    @Override
    public String toString() {
        return jmeno + " (" + getDruh() + ")";
    }
}
