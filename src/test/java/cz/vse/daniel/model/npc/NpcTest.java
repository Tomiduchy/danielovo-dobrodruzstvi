package cz.vse.daniel.model.npc;

import cz.vse.daniel.model.TypPredmetu;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testy hierarchie postav: {@link Npc}, {@link Nepritel}, {@link Zebrak}, {@link Obchodnik}.
 */
class NpcTest {

    private Nepritel vojak() {
        return new Nepritel("vojak", "Voják", 14, 4, 3, "Palte!", false);
    }

    @Test
    void nepritelJeVzdyNepratelsky() {
        Nepritel vojak = vojak();

        assertTrue(vojak.jeNepratelske());
        assertEquals(DruhNpc.NEPRITEL, vojak.getDruh());
        assertFalse(vojak.isBoss());
    }

    @Test
    void bossMaDruhBoss() {
        Nepritel manazer = new Nepritel("manazer", "Manažer", 20, 4, 1, "", true);
        assertEquals(DruhNpc.BOSS, manazer.getDruh());
    }

    @Test
    void zraneniNesnizujeZdraviPodNulu() {
        Nepritel vojak = vojak();

        vojak.utrpZraneni(5);
        assertEquals(9, vojak.getZdravi());
        vojak.utrpZraneni(100);
        assertEquals(0, vojak.getZdravi());
        assertFalse(vojak.jeZiva());
    }

    @Test
    void kopieMaPlneZdraviASvouVlastniInstanci() {
        Nepritel vojak = vojak();
        vojak.utrpZraneni(10);

        Npc kopie = vojak.vytvorKopii();

        assertNotSame(vojak, kopie);
        assertEquals(14, kopie.getZdravi());
        assertTrue(kopie instanceof Nepritel);
    }

    @Test
    void neutralniPostavaSeMuzeRozzlobit() {
        Zebrak bezdomovec = new Zebrak("bezdomovec", "Bezdomovec", 10, 3, 1, "",
                List.of(TypPredmetu.PIVO, TypPredmetu.LYSOHLAVKY));

        assertFalse(bezdomovec.jeNepratelske());
        bezdomovec.rozzlob();
        assertTrue(bezdomovec.jeNepratelske());
    }

    @Test
    void kopieRozzlobenePostavyJeZaseKlidna() {
        Zebrak bezdomovec = new Zebrak("bezdomovec", "Bezdomovec", 10, 3, 1, "", List.of(TypPredmetu.PIVO));
        bezdomovec.rozzlob();

        assertFalse(bezdomovec.vytvorKopii().jeNepratelske());
    }

    @Test
    void obchodnikPotrebujeAsponDvaDruhyZbozi() {
        assertThrows(IllegalArgumentException.class, () -> new Obchodnik("nomad", "Nomád", 10, 3, 1, "",
                List.of(TypPredmetu.PIVO), 50));
    }

    @Test
    void sanceKradezeMusiBytVProcentech() {
        assertThrows(IllegalArgumentException.class, () -> new Obchodnik("nomad", "Nomád", 10, 3, 1, "",
                List.of(TypPredmetu.PIVO, TypPredmetu.LYSOHLAVKY), 150));
    }

    @Test
    void neplatnyDosah() {
        assertThrows(IllegalArgumentException.class, () -> new Nepritel("x", "X", 5, 1, 0, "", false));
    }

    @Test
    void zboziObchodnikaNejdeMenitZvenku() {
        Obchodnik nomad = new Obchodnik("nomad", "Nomád", 10, 3, 1, "",
                List.of(TypPredmetu.PIVO, TypPredmetu.LYSOHLAVKY), 50);

        assertThrows(UnsupportedOperationException.class, () -> nomad.getZbozi().add(TypPredmetu.KUKRI));
    }
}
