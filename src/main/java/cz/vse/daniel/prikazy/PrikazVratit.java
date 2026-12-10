package cz.vse.daniel.prikazy;

import cz.vse.daniel.logika.Hra;
import cz.vse.daniel.logika.Menu;

/**
 * Podpříkaz "vratit" – vrátí hráče z podnabídky (akce, inventář) zpět na výběr činností.
 * Jedna instance této třídy se používá v obou podnabídkách.
 */
public class PrikazVratit implements Prikaz {

    private final Hra hra;

    public PrikazVratit(Hra hra) {
        this.hra = hra;
    }

    @Override
    public String getNazev() {
        return "vratit";
    }

    @Override
    public String getPopis() {
        return "vrátíš se na výběr činností";
    }

    @Override
    public String proved(String[] parametry) {
        hra.setMenu(Menu.HLAVNI);
        return "";
    }
}
