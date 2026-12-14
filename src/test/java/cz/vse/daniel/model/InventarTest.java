package cz.vse.daniel.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InventarTest {

    private final Inventar inventar = new Inventar();

    @Test
    void pridaniAOdebrani() {
        inventar.pridej(TypPredmetu.PIVO, 2);
        assertTrue(inventar.odeber(TypPredmetu.PIVO));
        assertEquals(1, inventar.getPocet(TypPredmetu.PIVO));
        assertTrue(inventar.odeber(TypPredmetu.PIVO));
        assertFalse(inventar.ma(TypPredmetu.PIVO));
        assertFalse(inventar.odeber(TypPredmetu.PIVO));
    }

    @Test
    void kukriJenJednou() {
        inventar.pridej(TypPredmetu.KUKRI, 3);
        assertEquals(1, inventar.getPocet(TypPredmetu.KUKRI));
    }

    @Test
    void vypis() {
        assertEquals("nic", inventar.toString());
        inventar.pridej(TypPredmetu.PIVO, 2);
        inventar.pridej(TypPredmetu.KUKRI, 1);
        assertEquals("Kukri, 2x pivo", inventar.toString());
    }

    @Test
    void zapornyPocetNejde() {
        assertThrows(IllegalArgumentException.class, () -> inventar.pridej(TypPredmetu.PIVO, 0));
    }

    @Test
    void polozkyJsouJenProCteni() {
        assertThrows(UnsupportedOperationException.class, () -> inventar.getPolozky().put(TypPredmetu.PIVO, 5));
    }
}
