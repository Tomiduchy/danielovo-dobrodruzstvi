package cz.vse.daniel.logika;

import cz.vse.daniel.Data;
import cz.vse.daniel.model.Hrac;
import cz.vse.daniel.model.Npc;
import cz.vse.daniel.model.TypPredmetu;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SoubojTest {

    private final Hrac hrac = new Hrac(Data.mapa().get("pozemek"));
    private final Npc a = Data.postava("vyberci_dani");
    private final Npc b = Data.postava("vyberci_dani");

    @Test
    void znackyAVzdalenost() {
        Souboj souboj = new Souboj(hrac, List.of(a, b), Data.vzdy(0));
        assertEquals("A", a.getZnacka());
        assertEquals("B", b.getZnacka());
        assertEquals(1, a.getVzdalenost());
        assertTrue(souboj.najdiCil(new String[0]).isEmpty());
        assertEquals(b, souboj.najdiCil(new String[]{"b"}).get());
    }

    @Test
    void kukriZblizkaANaDalku() {
        new Souboj(hrac, List.of(a), Data.vzdy(0)).uderit(a);
        assertEquals(2, a.getZdravi());
        new Souboj(hrac, List.of(b), Data.vzdy(3)).uderit(b);
        assertEquals(5, b.getZdravi());
    }

    @Test
    void akcniBodyDojdou() {
        Souboj souboj = new Souboj(hrac, List.of(Data.postava("vojak")), Data.vzdy(3));
        souboj.uderit(souboj.getZivi().get(0));
        assertEquals(1, souboj.getAkcniBody());
        assertTrue(souboj.uderit(souboj.getZivi().get(0)).startsWith("Na to potřebuješ 2 akční body"));
    }

    @Test
    void nozeABomby() {
        Souboj souboj = new Souboj(hrac, List.of(a, b), Data.vzdy(3));
        assertEquals("Nemáš žádný vrhací nůž.", souboj.vrhnout(a));
        hrac.getInventar().pridej(TypPredmetu.VRHACI_NUZ, 1);
        hrac.getInventar().pridej(TypPredmetu.TRUBKOVA_BOMBA, 1);
        souboj.vrhnout(a);
        souboj.bum();
        assertEquals(0, a.getZdravi());
        assertEquals(3, b.getZdravi());
        assertEquals(0, hrac.getInventar().getPocet(TypPredmetu.VRHACI_NUZ));
    }

    @Test
    void nepritelSePriblizi() {
        new Souboj(hrac, List.of(a), Data.vzdy(3)).ukoncitTah();
        assertEquals(3, a.getVzdalenost());
        assertEquals(Hrac.MAX_ZDRAVI, hrac.getZdravi());
    }

    @Test
    void nepritelVDosahuUtoci() {
        Souboj souboj = new Souboj(hrac, List.of(a), Data.vzdy(0));
        souboj.ukoncitTah();
        assertEquals(Hrac.MAX_ZDRAVI - a.getUtok(), hrac.getZdravi());
        assertEquals(Souboj.AKCNI_BODY, souboj.getAkcniBody());
    }

    @Test
    void uhybaniVyjde() {
        new Souboj(hrac, List.of(a), Data.vzdy(0)).vyhnout();
        assertEquals(Hrac.MAX_ZDRAVI, hrac.getZdravi());
    }

    @Test
    void posileniLysohlavkami() {
        Souboj souboj = new Souboj(hrac, List.of(a), Data.vzdy(0));
        assertEquals("Nemáš žádné lysohlávky.", souboj.posilit());
        hrac.getInventar().pridej(TypPredmetu.LYSOHLAVKY, 1);
        souboj.posilit();
        assertEquals(5, souboj.getAkcniBody());
    }

    @Test
    void manazerUpustiPotraviny() {
        Npc manazer = Data.postava("manazer");
        Souboj souboj = new Souboj(hrac, List.of(manazer), Data.vzdy(0));
        manazer.zran(manazer.getZdravi() - 1);
        souboj.uderit(manazer);
        assertTrue(souboj.jeVyhrany());
        assertTrue(hrac.getInventar().ma(TypPredmetu.POTRAVINY));
        assertTrue(hrac.getInventar().ma(TypPredmetu.PIVO));
    }

    @Test
    void prohra() {
        hrac.setZdravi(1);
        Souboj souboj = new Souboj(hrac, List.of(a), Data.vzdy(0));
        souboj.ukoncitTah();
        assertTrue(souboj.jeProhrany());
    }

    @Test
    void tvarSlovaBody() {
        assertEquals("1 akční bod", Souboj.textBodu(1));
        assertEquals("3 akční body", Souboj.textBodu(3));
        assertEquals("5 akčních bodů", Souboj.textBodu(5));
    }
}
