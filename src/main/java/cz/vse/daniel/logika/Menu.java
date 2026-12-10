package cz.vse.daniel.logika;

/**
 * Nabídky (úrovně menu), ve kterých se hráč může nacházet.
 *
 * Podle GDD hráč začíná v hlavní nabídce (status, inventar, akce).
 * Příkazy "akce" a "inventar" ho přepnou do podnabídky, ve které
 * jsou k dispozici jiné příkazy (např. jit_dal nebo leceni).
 * Během souboje je hráč v nabídce SOUBOJ, kde jsou jen bojové příkazy.
 */
public enum Menu {

    HLAVNI("Dostupné činnosti", "Hlavní nabídka"),
    AKCE("Zvol akci", "Po příkazu akce"),
    INVENTAR("Zvol činnost", "Po příkazu inventar"),
    SOUBOJ("Tvůj tah", "V souboji");

    /** Text, kterým začíná výpis nabídky, např. "Zvol akci: jit_dal, vratit". */
    private final String vyzva;

    /** Nadpis nabídky v nápovědě. */
    private final String nadpis;

    Menu(String vyzva, String nadpis) {
        this.vyzva = vyzva;
        this.nadpis = nadpis;
    }

    public String getVyzva() {
        return vyzva;
    }

    public String getNadpis() {
        return nadpis;
    }
}
