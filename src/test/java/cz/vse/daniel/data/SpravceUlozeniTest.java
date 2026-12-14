package cz.vse.daniel.data;

import cz.vse.daniel.Data;
import cz.vse.daniel.model.Hrac;
import cz.vse.daniel.model.Lokalita;
import cz.vse.daniel.model.TypPredmetu;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SpravceUlozeniTest {

    @TempDir
    Path slozka;

    private final Map<String, Lokalita> mapa = Data.mapa();

    @Test
    void ulozeniANacteni() throws IOException {
        SpravceUlozeni spravce = new SpravceUlozeni(slozka.resolve("hra.txt"));
        Hrac hrac = new Hrac(mapa.get("pozemek"));
        hrac.setZdravi(12);
        hrac.nastavPolohu(mapa.get("les"), 3);
        hrac.getInventar().pridej(TypPredmetu.PIVO, 2);
        spravce.uloz(hrac);

        Hrac novy = new Hrac(mapa.get("pozemek"));
        spravce.nacti(novy, mapa);
        assertEquals(12, novy.getZdravi());
        assertEquals(mapa.get("les"), novy.getLokalita());
        assertEquals(3, novy.getSektor());
        assertEquals("Kukri, 2x pivo", novy.getInventar().toString());
    }

    @Test
    void chybejiciSoubor() {
        SpravceUlozeni spravce = new SpravceUlozeni(slozka.resolve("neni.txt"));
        assertThrows(IOException.class, () -> spravce.nacti(new Hrac(mapa.get("pozemek")), mapa));
    }

    @Test
    void poskozenySouborHraceNezmeni() throws IOException {
        Path soubor = slozka.resolve("hra.txt");
        Files.writeString(soubor, "zdravi=5\nlokalita=les\nsektor=99\ninventar=PIVO:1");
        Hrac hrac = new Hrac(mapa.get("pozemek"));
        assertThrows(IllegalArgumentException.class, () -> new SpravceUlozeni(soubor).nacti(hrac, mapa));
        assertEquals(Hrac.MAX_ZDRAVI, hrac.getZdravi());
        assertEquals(mapa.get("pozemek"), hrac.getLokalita());
    }
}
