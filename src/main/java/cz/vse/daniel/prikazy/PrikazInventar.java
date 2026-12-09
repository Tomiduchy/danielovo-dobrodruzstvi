package cz.vse.daniel.prikazy;

import cz.vse.daniel.logika.Hra;
import cz.vse.daniel.logika.Menu;

/**
 * Příkaz "inventar" – vypíše položky v inventáři a přepne hráče
 * do nabídky inventáře (podpříkazy leceni a vratit).
 */
public class PrikazInventar implements Prikaz {

    private final Hra hra;

    public PrikazInventar(Hra hra) {
        this.hra = hra;
    }

    @Override
    public String getNazev() {
        return "inventar";
    }

    @Override
    public String getPopis() {
        return "vypíše, co máš v inventáři";
    }

    @Override
    public String proved(String[] parametry) {
        hra.setMenu(Menu.INVENTAR);
        return "V inventáři máš: " + hra.getHrac().getInventar().getPopis();
    }
}
