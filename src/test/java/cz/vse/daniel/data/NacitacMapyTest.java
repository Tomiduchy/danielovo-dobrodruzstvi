package cz.vse.daniel.data;

import cz.vse.daniel.model.Lokalita;
import cz.vse.daniel.model.Mapa;
import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.StringReader;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testy třídy {@link NacitacMapy}. Místo souboru používáme text přímo v testu
 * (StringReader), takže si můžeme snadno vyzkoušet i chybná data.
 */
class NacitacMapyTest {

    private final NacitacMapy nacitac = new NacitacMapy();

    /** Pomocná metoda – načte mapu z textu. */
    private Mapa nactiZTextu(String text) throws ChybaDatException {
        return nacitac.nacti(new BufferedReader(new StringReader(text)));
    }

    @Test
    void nacteniSpravnychDat() throws ChybaDatException {
        Mapa mapa = nactiZTextu(
                "# komentář se přeskočí\n"
                + "a;Lokalita A;2;b;;Odcházíš z A.\n"
                + "\n"
                + "b;Lokalita B;3;;a\n");

        assertEquals(2, mapa.getLokality().size());
        Lokalita a = mapa.getLokalita("a").orElseThrow();
        Lokalita b = mapa.getLokalita("b").orElseThrow();
        assertSame(a, mapa.getStartovniLokalita());
        assertEquals(3, b.getPocetSektoru());
        assertTrue(a.getVychodyVpred().contains(b));
        assertTrue(b.getVychodyZpet().contains(a));
        assertEquals("Odcházíš z A.", a.getTextPrechodu());
        assertEquals("", b.getTextPrechodu());
    }

    @Test
    void nacteniPopisuLokality() throws ChybaDatException {
        Mapa mapa = nactiZTextu("a;A;2;;;;Krásná louka.\n");

        assertEquals("Krásná louka.", mapa.getLokalita("a").orElseThrow().getPopis());
    }

    @Test
    void popisJeNepovinny() throws ChybaDatException {
        Mapa mapa = nactiZTextu("a;A;2;;\n");

        assertEquals("", mapa.getLokalita("a").orElseThrow().getPopis());
    }

    @Test
    void viceVychoduOddelenychCarkou() throws ChybaDatException {
        Mapa mapa = nactiZTextu("a;A;1;b, c;\nb;B;1;;\nc;C;1;;\n");

        assertEquals(2, mapa.getLokalita("a").orElseThrow().getVychodyVpred().size());
    }

    @Test
    void vychoziMapaHryJdeNacist() throws ChybaDatException {
        Mapa mapa = NacitacMapy.nactiVychoziMapu();
        assertEquals(5, mapa.getLokality().size());
    }

    @Test
    void pocetSektoruMusiBytCislo() {
        ChybaDatException chyba = assertThrows(ChybaDatException.class,
                () -> nactiZTextu("a;A;pět;;\n"));
        assertTrue(chyba.getMessage().contains("není číslo"));
    }

    @Test
    void maloSloupcu() {
        assertThrows(ChybaDatException.class, () -> nactiZTextu("a;A;3\n"));
    }

    @Test
    void vychodDoNeznameLokality() {
        ChybaDatException chyba = assertThrows(ChybaDatException.class,
                () -> nactiZTextu("a;A;3;mesic;\n"));
        assertTrue(chyba.getMessage().contains("mesic"));
    }

    @Test
    void duplicitniId() {
        assertThrows(ChybaDatException.class, () -> nactiZTextu("a;A;3;;\na;Znovu A;2;;\n"));
    }

    @Test
    void prazdnySoubor() {
        assertThrows(ChybaDatException.class, () -> nactiZTextu("# jen komentář\n\n"));
    }

    @Test
    void neexistujiciSoubor() {
        assertThrows(ChybaDatException.class, () -> nacitac.nactiZeZdroje("/neexistuje.csv"));
    }

    @Test
    void nedosazitelnaLokalitaJeChyba() {
        ChybaDatException chyba = assertThrows(ChybaDatException.class,
                () -> nactiZTextu("a;A;2;b;\nb;B;2;;a\nostrov;Opuštěný ostrov;1;;\n"));
        assertTrue(chyba.getMessage().contains("Opuštěný ostrov"));
    }
}
