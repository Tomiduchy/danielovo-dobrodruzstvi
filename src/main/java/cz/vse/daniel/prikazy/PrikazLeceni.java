package cz.vse.daniel.prikazy;

import cz.vse.daniel.logika.Hra;
import cz.vse.daniel.model.Hrac;
import cz.vse.daniel.model.TypPredmetu;

/**
 * Podpříkaz inventáře "leceni" – hráč vypije jedno pivo a vyléčí se.
 */
public class PrikazLeceni implements Prikaz {

    private final Hra hra;

    public PrikazLeceni(Hra hra) {
        this.hra = hra;
    }

    @Override
    public String getNazev() {
        return "leceni";
    }

    @Override
    public String getPopis() {
        return "vypiješ jedno pivo a vyléčíš se";
    }

    @Override
    public String proved(String[] parametry) {
        Hrac hrac = hra.getHrac();

        // Nejdřív zkontrolujeme, jestli léčení vůbec dává smysl
        if (hrac.maPlneZdravi()) {
            return "Už máš plné zdraví.";
        }
        if (!hrac.getInventar().odeber(TypPredmetu.PIVO)) {
            return "Nemáš žádné pivo, kterým by ses vyléčil.";
        }

        hrac.vylec(Hrac.LECENI_PIVEM);
        return "Vypil jsi pivo. Zdraví: " + hrac.getZdravi() + "/" + Hrac.MAX_ZDRAVI;
    }
}
