package cz.vse.daniel.prikazy;

import cz.vse.daniel.logika.Hra;
import cz.vse.daniel.model.Hrac;

/**
 * Příkaz "status" – vypíše hráči jeho zdraví, lokalitu a sektor, ve kterém se nachází.
 */
public class PrikazStatus implements Prikaz {

    private final Hra hra;

    public PrikazStatus(Hra hra) {
        this.hra = hra;
    }

    @Override
    public String getNazev() {
        return "status";
    }

    @Override
    public String getPopis() {
        return "vypíše tvé zdraví, lokalitu a sektor";
    }

    @Override
    public String proved(String[] parametry) {
        Hrac hrac = hra.getHrac();
        // Formát výpisu podle ukázky v GDD
        return "Zdraví: " + hrac.getZdravi() + "/" + Hrac.MAX_ZDRAVI + "\n"
                + "Lokace: " + hrac.getLokalita().getNazev() + "\n"
                + "Sektor: " + hrac.getSektor() + " z " + hrac.getLokalita().getPocetSektoru()
                + popisLokality(hrac);
    }

    /** Vrátí popis lokality na novém řádku, nebo prázdný text, když lokalita popis nemá. */
    private String popisLokality(Hrac hrac) {
        String popis = hrac.getLokalita().getPopis();
        return popis.isEmpty() ? "" : "\n" + popis;
    }
}
