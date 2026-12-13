package cz.vse.daniel.logika;

import cz.vse.daniel.data.NacitacMapy;
import cz.vse.daniel.data.NacitacNpc;
import cz.vse.daniel.data.SpravceUlozeni;
import cz.vse.daniel.model.Hrac;
import cz.vse.daniel.model.Mapa;
import cz.vse.daniel.model.TypPredmetu;
import cz.vse.daniel.model.npc.KatalogNpc;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testy setkání s postavami a průzkumu ({@link SpravceSetkani}).
 */
class SpravceSetkaniTest {

    private Mapa mapa;
    private KatalogNpc katalog;

    @BeforeEach
    void nactiData() throws Exception {
        mapa = NacitacMapy.nactiVychoziMapu();
        katalog = NacitacNpc.nactiVychoziKatalog();
    }

    /** Vytvoří hru s danou náhodou a postaví hráče do zadané lokality a sektoru. */
    private Hra hraV(String idLokality, int sektor, Nahoda nahoda) {
        Hra hra = new Hra(mapa, katalog, new SpravceUlozeni(), nahoda);
        hra.getHrac().nastavPolohu(mapa.getLokalita(idLokality).orElseThrow(), sektor);
        return hra;
    }

    @Test
    void pevneSetkaniVPoslednimSektoruObchodu() {
        Hra hra = hraV("obchod", 3, new PevnaNahoda(99));

        String odpoved = hra.getSpravceSetkani().vstupDoSektoru(hra);

        assertTrue(odpoved.contains("Manažer"));
        assertTrue(odpoved.contains("Ochranka"));
        assertEquals(2, hra.getSouboj().getZiviNepratele().size());
    }

    @Test
    void pevneSetkaniProbehneJenJednou() {
        Hra hra = hraV("pozemek", 5, new PevnaNahoda(99));
        SpravceSetkani setkani = hra.getSpravceSetkani();
        setkani.vstupDoSektoru(hra);

        assertEquals("Nenarazil jsi na nikoho.", setkani.vstupDoSektoru(hra));
    }

    @Test
    void nahodnyNepritelZautoci() {
        // 0 → šance vyjde a vybere se první postava lesa (výběrčí daní), skupina o jednom
        Hra hra = hraV("les", 2, new PevnaNahoda(0));

        String odpoved = hra.getSpravceSetkani().vstupDoSektoru(hra);

        assertTrue(odpoved.contains("Výběrčí daní"));
        assertEquals(Menu.SOUBOJ, hra.getMenu());
        assertEquals(1, hra.getSouboj().getZiviNepratele().size());
    }

    @Test
    void neutralniPostavaNeutoci() {
        // první číslo 0 → setkání proběhne, druhé 1 → druhá postava lesa (bezdomovec)
        Hra hra = hraV("les", 2, new PevnaNahoda(0, 1));

        String odpoved = hra.getSpravceSetkani().vstupDoSektoru(hra);

        assertTrue(odpoved.contains("Bezdomovec"));
        assertNull(hra.getSouboj());
    }

    @Test
    void doZnamehoSektoruUzNikdoNeprijde() {
        Hra hra = hraV("les", 2, new PevnaNahoda(0, 1));    // bezdomovec
        SpravceSetkani setkani = hra.getSpravceSetkani();
        setkani.vstupDoSektoru(hra);

        assertEquals("Nenarazil jsi na nikoho.", setkani.vstupDoSektoru(hra));
    }

    @Test
    void zadneSetkaniKdyzSanceNevyjde() {
        Hra hra = hraV("les", 2, new PevnaNahoda(99));

        assertEquals("Nenarazil jsi na nikoho.", hra.getSpravceSetkani().vstupDoSektoru(hra));
    }

    @Test
    void pruzkumNajdePredmetyLokality() {
        // 1 → jeden nález, druhý předmět pozemku (vrhací nože), 2 kusy
        Hra hra = hraV("pozemek", 1, new PevnaNahoda(1));
        Hrac hrac = hra.getHrac();

        String odpoved = hra.getSpravceSetkani().prozkoumat(hrac);

        assertEquals("Našel jsi: 2x vrhací nože", odpoved);
        assertEquals(2, hrac.getInventar().getPocet(TypPredmetu.VRHACI_NUZ));
    }

    @Test
    void sektorJdeProzkoumatJenJednou() {
        Hra hra = hraV("pozemek", 1, new PevnaNahoda(1));
        SpravceSetkani setkani = hra.getSpravceSetkani();
        setkani.prozkoumat(hra.getHrac());

        assertFalse(setkani.lzeProzkoumat(hra.getHrac()));
        assertEquals("Tady už není co hledat.", setkani.prozkoumat(hra.getHrac()));
    }

    @Test
    void pruzkumBezNalezu() {
        Hra hra = hraV("pozemek", 1, new PevnaNahoda(0));    // 0 nálezů

        assertTrue(hra.getSpravceSetkani().prozkoumat(hra.getHrac()).contains("nic jsi nenašel"));
    }
}
