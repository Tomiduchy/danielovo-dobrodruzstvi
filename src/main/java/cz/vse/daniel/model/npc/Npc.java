package cz.vse.daniel.model.npc;

/**
 * Společný předek všech postav (NPC) ve hře.
 *
 * Třída je abstraktní – samotné "Npc" ve hře neexistuje, vždy jde o konkrétní druh:
 * {@link Nepritel}, {@link Zebrak} nebo {@link Obchodnik}. Tady je jen to, co mají
 * všechny postavy společné: jméno, zdraví, sílu útoku, dosah a úvodní větu (dialog).
 *
 * Postavy se načítají ze souboru npc.csv jako "šablony". Při každém setkání
 * se ze šablony vytvoří nová kopie ({@link #vytvorKopii()}) s plným zdravím,
 * aby souboj s jedním vojákem neubral zdraví všem vojákům ve hře.
 */
public abstract class Npc {

    /** Identifikátor ze souboru npc.csv, např. "vojak". */
    private final String id;

    /** Jméno, které vidí hráč, např. "Voják". */
    private final String jmeno;

    /** Plné zdraví postavy. */
    private final int maxZdravi;

    /** Kolik zdraví postava ubere hráči jedním útokem. */
    private final int utok;

    /** Na jakou vzdálenost může v souboji útočit (1 = jen zblízka). */
    private final int dosah;

    /** Věta, kterou postava řekne při setkání. */
    private final String dialog;

    /** Aktuální zdraví. */
    private int zdravi;

    /** Vzdálenost od hráče během souboje (nastavuje ji třída Souboj). */
    private int vzdalenost;

    /** Značka v souboji (A, B, C, ...), kterou hráč píše za příkaz, např. "uderit A". */
    private String znacka = "";

    /**
     * Konstruktor je protected – volají ho jen potomci.
     *
     * @throws IllegalArgumentException když jsou hodnoty neplatné
     */
    protected Npc(String id, String jmeno, int maxZdravi, int utok, int dosah, String dialog) {
        if (id == null || id.isBlank() || jmeno == null || jmeno.isBlank()) {
            throw new IllegalArgumentException("NPC musí mít id i jméno.");
        }
        if (maxZdravi < 1 || utok < 0 || dosah < 1) {
            throw new IllegalArgumentException("NPC '" + id + "' má neplatné zdraví, útok nebo dosah.");
        }
        this.id = id;
        this.jmeno = jmeno;
        this.maxZdravi = maxZdravi;
        this.utok = utok;
        this.dosah = dosah;
        this.dialog = dialog == null ? "" : dialog;
        this.zdravi = maxZdravi;
    }

    /**
     * @return druh postavy (nepřítel, boss, žebrák, obchodník)
     */
    public abstract DruhNpc getDruh();

    /**
     * @return true, když postava na hráče útočí. Neutrální postava se může rozzlobit
     *         a stát se nepřátelskou (viz {@link NeutralniNpc#rozzlob()}).
     */
    public abstract boolean jeNepratelske();

    /**
     * Vytvoří novou postavu stejného druhu se stejnými vlastnostmi a plným zdravím.
     * Každý potomek ví, jak vytvořit kopii sám sebe (polymorfismus).
     */
    public abstract Npc vytvorKopii();

    /**
     * Ubere postavě zdraví (nikdy ne pod nulu).
     *
     * @param body kolik zdraví ubrat
     */
    public void utrpZraneni(int body) {
        zdravi = Math.max(0, zdravi - Math.max(0, body));
    }

    /** @return true, dokud má postava nějaké zdraví */
    public boolean jeZiva() {
        return zdravi > 0;
    }

    /** @return text pro hráče, např. "Voják (nepřátelské)" */
    public String getPopis() {
        return jmeno + " (" + getDruh().getPopis() + ")";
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

    public String getDialog() {
        return dialog;
    }

    public int getVzdalenost() {
        return vzdalenost;
    }

    /** Nastaví vzdálenost od hráče (nikdy ne zápornou). */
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
        return getPopis();
    }
}
