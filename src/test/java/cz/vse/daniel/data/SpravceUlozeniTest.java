package cz.vse.daniel.data;

import cz.vse.daniel.logika.Hra;
import cz.vse.daniel.logika.PevnaNahoda;
import cz.vse.daniel.model.Hrac;
import cz.vse.daniel.model.Mapa;
import cz.vse.daniel.model.TypPredmetu;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testy třídy {@link SpravceUlozeni}.
 *
 * Anotace @TempDir zajistí, že JUnit pro test vytvoří dočasnou složku
 * a po testu ji smaže – testy tak nezanechají žádné soubory.
 */
class SpravceUlozeniTest {

    @TempDir
    Path docasnaSlozka;

    private Mapa mapa;
    private SpravceUlozeni spravce;

    @BeforeEach
    void priprav() throws Exception {
        mapa = NacitacMapy.nactiVychoziMapu();
        spravce = new SpravceUlozeni(docasnaSlozka.resolve("test_ulozeni.txt"));
    }

    /** Pomocná metoda – zapíše do souboru uložené hry zadaný text. */
    private void zapisSoubor(String obsah) throws Exception {
        Files.writeString(spravce.getSoubor(), obsah, StandardCharsets.UTF_8);
    }

    @Test
    void ulozeniANacteniVratiStejnyStav() throws Exception {
        Hrac hrac = new Hrac(mapa.getStartovniLokalita());
        hrac.setZdravi(12);
        hrac.nastavPolohu(mapa.getLokalita("les").orElseThrow(), 3);
        hrac.getInventar().pridej(TypPredmetu.PIVO, 2);

        spravce.uloz(hrac);
        assertTrue(spravce.existujeUlozenaHra());

        // Načteme do úplně nového hráče
        Hrac nactenyHrac = new Hrac(mapa.getStartovniLokalita());
        spravce.nacti(nactenyHrac, mapa);

        assertEquals(12, nactenyHrac.getZdravi());
        assertEquals("les", nactenyHrac.getLokalita().getId());
        assertEquals(3, nactenyHrac.getSektor());
        assertEquals(2, nactenyHrac.getInventar().getPocet(TypPredmetu.PIVO));
        assertTrue(nactenyHrac.getInventar().obsahuje(TypPredmetu.KUKRI));
    }

    @Test
    void nacteniNeexistujicihoSouboru() {
        Hrac hrac = new Hrac(mapa.getStartovniLokalita());
        assertFalse(spravce.existujeUlozenaHra());
        assertThrows(ChybaDatException.class, () -> spravce.nacti(hrac, mapa));
    }

    @Test
    void neznamaLokalita() throws Exception {
        zapisSoubor("zdravi=10\nlokalita=mesic\nsektor=1\ninventar=KUKRI:1\n");
        Hrac hrac = new Hrac(mapa.getStartovniLokalita());

        ChybaDatException chyba = assertThrows(ChybaDatException.class, () -> spravce.nacti(hrac, mapa));
        assertTrue(chyba.getMessage().contains("mesic"));
    }

    @Test
    void sektorMimoLokalitu() throws Exception {
        zapisSoubor("zdravi=10\nlokalita=obchod\nsektor=9\ninventar=KUKRI:1\n");
        Hrac hrac = new Hrac(mapa.getStartovniLokalita());

        assertThrows(ChybaDatException.class, () -> spravce.nacti(hrac, mapa));
    }

    @Test
    void zdraviNeniCislo() throws Exception {
        zapisSoubor("zdravi=hodně\nlokalita=les\nsektor=1\ninventar=\n");
        Hrac hrac = new Hrac(mapa.getStartovniLokalita());

        assertThrows(ChybaDatException.class, () -> spravce.nacti(hrac, mapa));
    }

    @Test
    void neznamyPredmet() throws Exception {
        zapisSoubor("zdravi=10\nlokalita=les\nsektor=1\ninventar=KUKRI:1,LASER:3\n");
        Hrac hrac = new Hrac(mapa.getStartovniLokalita());

        assertThrows(ChybaDatException.class, () -> spravce.nacti(hrac, mapa));
    }

    @Test
    void priChybeZustaneHracBezeZmeny() throws Exception {
        // sektor je špatně, ale zdraví by se jinak stihlo načíst
        zapisSoubor("zdravi=3\nlokalita=les\nsektor=99\ninventar=\n");
        Hrac hrac = new Hrac(mapa.getStartovniLokalita());

        assertThrows(ChybaDatException.class, () -> spravce.nacti(hrac, mapa));
        assertEquals(Hrac.MAX_ZDRAVI, hrac.getZdravi());
        assertEquals("pozemek", hrac.getLokalita().getId());
    }

    @Test
    void ulozeniANacteniPresPrikazyHry() throws Exception {
        // náhoda 99: žádná náhodná setkání, aby test nepřerušil souboj
        Hra hra = new Hra(mapa, NacitacNpc.nactiVychoziKatalog(), spravce, new PevnaNahoda(99));
        hra.zpracujPrikaz("akce");
        hra.zpracujPrikaz("jit_dal");                    // sektor 2
        String odpoved = hra.zpracujPrikaz("ulozit");
        assertTrue(odpoved.contains("Hra byla uložena"));

        hra.zpracujPrikaz("akce");
        hra.zpracujPrikaz("jit_dal");                    // sektor 3
        odpoved = hra.zpracujPrikaz("nacist");

        assertTrue(odpoved.contains("Hra byla načtena"));
        assertEquals(2, hra.getHrac().getSektor());
    }
}
