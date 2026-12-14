package cz.vse.daniel.model;

import cz.vse.daniel.Data;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HracTest {

    private final Map<String, Lokalita> mapa = Data.mapa();
    private final Hrac hrac = new Hrac(mapa.get("pozemek"));

    @Test
    void zacatekHry() {
        assertEquals(Hrac.MAX_ZDRAVI, hrac.getZdravi());
        assertEquals(1, hrac.getSektor());
        assertTrue(hrac.getInventar().ma(TypPredmetu.KUKRI));
    }

    @Test
    void pohybMeziSektory() {
        assertFalse(hrac.jdiZpet());
        for (int i = 0; i < 4; i++) {
            assertTrue(hrac.jdiDal());
        }
        assertTrue(hrac.jeNaKonci());
        assertFalse(hrac.jdiDal());
    }

    @Test
    void prechodVpredAZpet() {
        assertTrue(hrac.getDostupneLokality().isEmpty());
        hrac.nastavPolohu(mapa.get("pozemek"), 5);
        assertEquals(List.of(mapa.get("les")), hrac.getDostupneLokality());
        assertTrue(hrac.prejdi(mapa.get("les")));
        assertEquals(1, hrac.getSektor());
        assertFalse(hrac.prejdi(mapa.get("pozemek")));
        assertEquals(5, hrac.getSektor());
    }

    @Test
    void nedostupnaLokalitaNejde() {
        assertThrows(IllegalArgumentException.class, () -> hrac.prejdi(mapa.get("obchod")));
        assertThrows(IllegalArgumentException.class, () -> hrac.nastavPolohu(mapa.get("obchod"), 9));
    }

    @Test
    void pivoLeci() {
        assertEquals("Už máš plné zdraví.", hrac.vypijPivo());
        hrac.setZdravi(10);
        assertEquals("Nemáš žádné pivo.", hrac.vypijPivo());
        hrac.getInventar().pridej(TypPredmetu.PIVO, 1);
        hrac.vypijPivo();
        assertEquals(10 + Hrac.LECENI_PIVEM, hrac.getZdravi());
    }

    @Test
    void zdraviZustaneVMezich() {
        hrac.setZdravi(-5);
        assertEquals(0, hrac.getZdravi());
        hrac.setZdravi(99);
        assertEquals(Hrac.MAX_ZDRAVI, hrac.getZdravi());
    }
}
