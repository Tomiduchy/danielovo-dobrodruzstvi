package cz.vse.daniel.logika;

/**
 * Nabídky (úrovně menu), ve kterých se hráč může nacházet.
 *
 * Podle GDD hráč začíná v hlavní nabídce (status, inventar, akce).
 * Příkazy "akce" a "inventar" ho přepnou do podnabídky, ve které
 * jsou k dispozici jiné příkazy (např. jit_dal nebo leceni).
 */
public enum Menu {

    HLAVNI("Dostupné činnosti"),
    AKCE("Zvol akci"),
    INVENTAR("Zvol činnost");

    /** Text, kterým začíná výpis nabídky, např. "Zvol akci: jit_dal, vratit". */
    private final String vyzva;

    Menu(String vyzva) {
        this.vyzva = vyzva;
    }

    public String getVyzva() {
        return vyzva;
    }
}
