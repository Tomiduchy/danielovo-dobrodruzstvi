package cz.vse.daniel.model;

import cz.vse.daniel.Data;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NpcTest {

    @Test
    void zraneniNejdePodNulu() {
        Npc vyberci = Data.postava("vyberci_dani");
        vyberci.zran(100);
        assertEquals(0, vyberci.getZdravi());
        assertFalse(vyberci.jeZiva());
    }

    @Test
    void kopieMaPlneZdravi() {
        Npc vojak = Data.postava("vojak");
        vojak.zran(5);
        Npc kopie = vojak.kopie();
        assertNotSame(vojak, kopie);
        assertEquals(kopie.getMaxZdravi(), kopie.getZdravi());
        assertTrue(kopie instanceof Nepritel);
    }

    @Test
    void neutralniSeMuzeRozzlobit() {
        Npc bezdomovec = Data.postava("bezdomovec");
        assertFalse(bezdomovec.jeNepratelske());
        bezdomovec.rozzlob();
        assertTrue(bezdomovec.jeNepratelske());
        assertEquals("Bezdomovec (neutrální, žebrá)", bezdomovec.toString());
    }

    @Test
    void spatneHodnotyNejdou() {
        assertThrows(IllegalArgumentException.class,
                () -> new Zebrak("x", "X", 0, 1, 1, java.util.List.of(), ""));
    }
}
