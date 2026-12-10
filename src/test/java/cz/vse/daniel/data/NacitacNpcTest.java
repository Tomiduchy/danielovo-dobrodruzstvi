package cz.vse.daniel.data;

import cz.vse.daniel.model.TypPredmetu;
import cz.vse.daniel.model.npc.DruhNpc;
import cz.vse.daniel.model.npc.KatalogNpc;
import cz.vse.daniel.model.npc.Nepritel;
import cz.vse.daniel.model.npc.Npc;
import cz.vse.daniel.model.npc.Obchodnik;
import cz.vse.daniel.model.npc.Zebrak;
import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.StringReader;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testy načítání postav ({@link NacitacNpc}) a katalogu ({@link KatalogNpc}).
 */
class NacitacNpcTest {

    private final NacitacNpc nacitac = new NacitacNpc();

    private KatalogNpc nactiZTextu(String text) throws ChybaDatException {
        return nacitac.nacti(new BufferedReader(new StringReader(text)));
    }

    @Test
    void vychoziKatalogObsahujeVsechnyPostavyZGdd() throws ChybaDatException {
        KatalogNpc katalog = NacitacNpc.nactiVychoziKatalog();

        assertEquals(8, katalog.getSablony().size());
        assertEquals(2, katalog.podleDruhu(DruhNpc.BOSS).size());
        assertEquals(2, katalog.podleDruhu(DruhNpc.OBCHODNIK).size());
    }

    @Test
    void druhUrcujeTriduPostavy() throws ChybaDatException {
        KatalogNpc katalog = NacitacNpc.nactiVychoziKatalog();

        assertTrue(katalog.vytvor("vojak").orElseThrow() instanceof Nepritel);
        assertTrue(katalog.vytvor("bezdomovec").orElseThrow() instanceof Zebrak);
        assertTrue(katalog.vytvor("renegat").orElseThrow() instanceof Obchodnik);
    }

    @Test
    void vojakARenegatUtociZDalky() throws ChybaDatException {
        KatalogNpc katalog = NacitacNpc.nactiVychoziKatalog();

        // Podle GDD používají vrhací nože, takže mají větší dosah než ostatní
        assertTrue(katalog.vytvor("vojak").orElseThrow().getDosah() > 1);
        assertTrue(katalog.vytvor("renegat").orElseThrow().getDosah() > 1);
        assertEquals(1, katalog.vytvor("ochranka").orElseThrow().getDosah());
    }

    @Test
    void obchodniciMajiZboziPodleGdd() throws ChybaDatException {
        KatalogNpc katalog = NacitacNpc.nactiVychoziKatalog();
        Obchodnik nomad = (Obchodnik) katalog.vytvor("nomad").orElseThrow();
        Obchodnik renegat = (Obchodnik) katalog.vytvor("renegat").orElseThrow();

        assertFalse(nomad.getZbozi().contains(TypPredmetu.TRUBKOVA_BOMBA));
        assertTrue(renegat.getZbozi().contains(TypPredmetu.TRUBKOVA_BOMBA));
    }

    @Test
    void kazdeVytvoreniJeNovaPostava() throws ChybaDatException {
        KatalogNpc katalog = NacitacNpc.nactiVychoziKatalog();
        Npc prvni = katalog.vytvor("vojak").orElseThrow();
        prvni.utrpZraneni(5);

        Npc druhy = katalog.vytvor("vojak").orElseThrow();

        assertNotSame(prvni, druhy);
        assertEquals(druhy.getMaxZdravi(), druhy.getZdravi());
    }

    @Test
    void neznameIdVraciPrazdnyOptional() throws ChybaDatException {
        assertTrue(NacitacNpc.nactiVychoziKatalog().vytvor("drak").isEmpty());
    }

    @Test
    void neznamyDruh() {
        assertThrows(ChybaDatException.class, () -> nactiZTextu("x;X;DRAK;5;1;1;;0;Ahoj\n"));
    }

    @Test
    void zdraviNeniCislo() {
        assertThrows(ChybaDatException.class, () -> nactiZTextu("x;X;NEPRITEL;hodně;1;1;;0;Ahoj\n"));
    }

    @Test
    void neznamyPredmet() {
        assertThrows(ChybaDatException.class, () -> nactiZTextu("x;X;ZEBRAK;5;1;1;LASER;0;Ahoj\n"));
    }

    @Test
    void zebrakBezPredmetu() {
        assertThrows(ChybaDatException.class, () -> nactiZTextu("x;X;ZEBRAK;5;1;1;;0;Ahoj\n"));
    }

    @Test
    void duplicitniId() {
        assertThrows(ChybaDatException.class,
                () -> nactiZTextu("x;X;NEPRITEL;5;1;1;;0;A\nx;Y;NEPRITEL;5;1;1;;0;B\n"));
    }

    @Test
    void maloSloupcu() {
        assertThrows(ChybaDatException.class, () -> nactiZTextu("x;X;NEPRITEL;5\n"));
    }
}
