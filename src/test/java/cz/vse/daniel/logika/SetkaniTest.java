package cz.vse.daniel.logika;

import cz.vse.daniel.Data;
import cz.vse.daniel.model.Hrac;
import cz.vse.daniel.model.TypPredmetu;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SetkaniTest {

    private final Hrac hrac = new Hrac(Data.mapa().get("les"));

    @Test
    void zebrakDostanePivo() {
        Setkani setkani = new Setkani(hrac, Data.postava("bezdomovec"), Data.vzdy(0));
        assertTrue(setkani.coMuzeHracDat().isEmpty());
        hrac.getInventar().pridej(TypPredmetu.PIVO, 1);
        assertEquals(List.of(TypPredmetu.PIVO), setkani.coMuzeHracDat());
        setkani.dat(new String[0]);
        assertTrue(setkani.jeUkonceno());
        assertFalse(hrac.getInventar().ma(TypPredmetu.PIVO));
    }

    @Test
    void odmitnutyZebrakMuzeZautocit() {
        Setkani zly = new Setkani(hrac, Data.postava("bezdomovec"), Data.vzdy(0));
        zly.odmitnout();
        assertTrue(zly.zacinaSouboj());
        assertTrue(zly.getPostava().jeNepratelske());

        Setkani klidny = new Setkani(hrac, Data.postava("bezdomovec"), Data.vzdy(99));
        klidny.odmitnout();
        assertFalse(klidny.zacinaSouboj());
    }

    @Test
    void obchod() {
        Setkani setkani = new Setkani(hrac, Data.postava("nomad"), Data.vzdy(0));
        assertEquals(TypPredmetu.PIVO, setkani.getNabizi());
        assertEquals(TypPredmetu.VRHACI_NUZ, setkani.getChce());
        assertFalse(setkani.lzeObchodovat());
        hrac.getInventar().pridej(TypPredmetu.VRHACI_NUZ, 1);
        setkani.obchodovat();
        assertTrue(hrac.getInventar().ma(TypPredmetu.PIVO));
        assertFalse(hrac.getInventar().ma(TypPredmetu.VRHACI_NUZ));
    }

    @Test
    void kradez() {
        Setkani povedena = new Setkani(hrac, Data.postava("nomad"), Data.vzdy(0));
        povedena.okrast();
        assertTrue(hrac.getInventar().ma(TypPredmetu.PIVO));
        assertFalse(povedena.zacinaSouboj());

        Setkani nepovedena = new Setkani(hrac, Data.postava("nomad"), Data.vzdy(99));
        nepovedena.okrast();
        assertTrue(nepovedena.zacinaSouboj());
    }
}
