package cz.vse.daniel.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testy třídy {@link Hrac}.
 */
class HracTest {

    private Lokalita pozemek;
    private Hrac hrac;

    @BeforeEach
    void pripravHrace() {
        pozemek = new Lokalita("pozemek", "Danielův pozemek", 5);
        hrac = new Hrac(pozemek);
    }

    @Test
    void hracZacinaVPrvnimSektoruSPlnymZdravim() {
        assertSame(pozemek, hrac.getLokalita());
        assertEquals(1, hrac.getSektor());
        assertEquals(Hrac.MAX_ZDRAVI, hrac.getZdravi());
        assertTrue(hrac.maPlneZdravi());
    }

    @Test
    void hracZacinaSKukri() {
        assertTrue(hrac.getInventar().obsahuje(TypPredmetu.KUKRI));
    }

    @Test
    void zdraviNejdeNastavitNadMaximum() {
        hrac.setZdravi(100);
        assertEquals(Hrac.MAX_ZDRAVI, hrac.getZdravi());
    }

    @Test
    void zdraviNemuzeBytZaporne() {
        hrac.setZdravi(-5);
        assertEquals(0, hrac.getZdravi());
    }

    @Test
    void leceniNepresahneMaximum() {
        hrac.setZdravi(18);
        hrac.vylec(Hrac.LECENI_PIVEM);
        assertEquals(Hrac.MAX_ZDRAVI, hrac.getZdravi());
    }

    @Test
    void pohybMeziSektory() {
        assertTrue(hrac.jdiDoDalsihoSektoru());
        assertEquals(2, hrac.getSektor());

        assertTrue(hrac.jdiDoPredchozihoSektoru());
        assertEquals(1, hrac.getSektor());
    }

    @Test
    void zPrvnihoSektoruNejdeJitZpet() {
        assertTrue(hrac.jeNaZacatkuLokality());
        assertFalse(hrac.jdiDoPredchozihoSektoru());
        assertEquals(1, hrac.getSektor());
    }

    @Test
    void zPoslednihoSektoruNejdeJitDal() {
        // Pozemek má 5 sektorů – 4x dál se dostaneme na konec
        for (int i = 0; i < 4; i++) {
            assertTrue(hrac.jdiDoDalsihoSektoru());
        }
        assertTrue(hrac.jeNaKonciLokality());
        assertFalse(hrac.jdiDoDalsihoSektoru());
        assertEquals(5, hrac.getSektor());
    }

    @Test
    void uprostredLokalityNejdePrejitJinam() {
        Lokalita les = new Lokalita("les", "Les", 4);
        pozemek.pridejVychodVpred(les);
        hrac.jdiDoDalsihoSektoru();   // sektor 2 z 5

        assertTrue(hrac.getDostupneLokality().isEmpty());
        assertFalse(hrac.prejdiDo(les));
    }

    @Test
    void prechodVpredZacinaVPrvnimSektoru() {
        Lokalita les = new Lokalita("les", "Les", 4);
        pozemek.pridejVychodVpred(les);
        while (hrac.jdiDoDalsihoSektoru()) {
            // dojdeme na konec pozemku
        }

        assertTrue(hrac.prejdiDo(les));
        assertSame(les, hrac.getLokalita());
        assertEquals(1, hrac.getSektor());
    }

    @Test
    void navratZpetKonciVPoslednimSektoru() {
        Lokalita les = new Lokalita("les", "Les", 4);
        les.pridejVychodZpet(pozemek);
        Hrac hracVLese = new Hrac(les);

        assertTrue(hracVLese.prejdiDo(pozemek));
        assertEquals(5, hracVLese.getSektor());
    }
}
