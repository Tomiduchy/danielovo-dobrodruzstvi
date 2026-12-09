package cz.vse.daniel.prikazy;

import cz.vse.daniel.logika.Hra;

import java.io.IOException;

/**
 * Příkaz "ulozit" – uloží rozehranou hru do souboru.
 */
public class PrikazUlozit implements Prikaz {

    private final Hra hra;

    public PrikazUlozit(Hra hra) {
        this.hra = hra;
    }

    @Override
    public String getNazev() {
        return "ulozit";
    }

    @Override
    public String getPopis() {
        return "uloží rozehranou hru do souboru";
    }

    @Override
    public String proved(String[] parametry) {
        try {
            hra.getSpravceUlozeni().uloz(hra.getHrac());
            return "Hra byla uložena do souboru " + hra.getSpravceUlozeni().getSoubor() + ".";
        } catch (IOException e) {
            // Chyba při zápisu nesmí shodit celou hru – jen hráči oznámíme, že se uložení nepovedlo
            return "Hru se nepodařilo uložit: " + e.getMessage();
        }
    }
}
