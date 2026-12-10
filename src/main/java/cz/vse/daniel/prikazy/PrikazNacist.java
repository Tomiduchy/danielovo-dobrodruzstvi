package cz.vse.daniel.prikazy;

import cz.vse.daniel.data.ChybaDatException;
import cz.vse.daniel.logika.Hra;
import cz.vse.daniel.model.Hrac;

/**
 * Příkaz "nacist" – načte dříve uloženou hru ze souboru.
 */
public class PrikazNacist implements Prikaz {

    private final Hra hra;

    public PrikazNacist(Hra hra) {
        this.hra = hra;
    }

    @Override
    public String getNazev() {
        return "nacist";
    }

    @Override
    public String getPopis() {
        return "načte uloženou hru ze souboru";
    }

    @Override
    public String proved(String[] parametry) {
        try {
            hra.getSpravceUlozeni().nacti(hra.getHrac(), hra.getMapa());
        } catch (ChybaDatException e) {
            return "Hru se nepodařilo načíst: " + e.getMessage();
        }
        Hrac hrac = hra.getHrac();
        return "Hra byla načtena. Jsi v lokalitě " + hrac.getLokalita().getNazev()
                + ", sektor " + hrac.getSektor() + " z " + hrac.getLokalita().getPocetSektoru() + ".";
    }
}
