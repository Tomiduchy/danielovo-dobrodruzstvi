package cz.vse.daniel.prikazy;

import cz.vse.daniel.logika.Hra;

/**
 * Příkaz "konec" – ukončí hru.
 */
public class PrikazKonec implements Prikaz {

    private final Hra hra;

    public PrikazKonec(Hra hra) {
        this.hra = hra;
    }

    @Override
    public String getNazev() {
        return "konec";
    }

    @Override
    public String getPopis() {
        return "ukončí hru";
    }

    @Override
    public String proved(String[] parametry) {
        hra.ukonci();
        return "Hra byla ukončena. Díky za hraní!";
    }
}
