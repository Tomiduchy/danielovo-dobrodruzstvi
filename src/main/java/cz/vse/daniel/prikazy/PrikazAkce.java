package cz.vse.daniel.prikazy;

import cz.vse.daniel.logika.Hra;
import cz.vse.daniel.logika.Menu;

/**
 * Příkaz "akce" – přepne hráče do nabídky akcí (pohyb, průzkum, ...).
 * Samotný seznam akcí vypíše hra, protože ho vypisuje po každém příkazu.
 */
public class PrikazAkce implements Prikaz {

    private final Hra hra;

    public PrikazAkce(Hra hra) {
        this.hra = hra;
    }

    @Override
    public String getNazev() {
        return "akce";
    }

    @Override
    public String getPopis() {
        return "zobrazí možné akce (pohyb mezi sektory a lokalitami)";
    }

    @Override
    public String proved(String[] parametry) {
        hra.setMenu(Menu.AKCE);
        return "";  // nic dalšího nevypisujeme, hra hned ukáže nabídku akcí
    }
}
