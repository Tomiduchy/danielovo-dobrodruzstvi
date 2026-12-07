package cz.vse.daniel.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testy třídy {@link Inventar}.
 */
class InventarTest {

    private Inventar inventar;

    /** Před každým testem vytvoříme nový prázdný inventář. */
    @BeforeEach
    void pripravInventar() {
        inventar = new Inventar();
    }

    @Test
    void novyInventarJePrazdny() {
        assertEquals(0, inventar.getPocet(TypPredmetu.PIVO));
        assertEquals("nic", inventar.getPopis());
    }

    @Test
    void pridaniPredmetuSeScita() {
        inventar.pridej(TypPredmetu.PIVO, 2);
        inventar.pridej(TypPredmetu.PIVO, 1);

        assertEquals(3, inventar.getPocet(TypPredmetu.PIVO));
    }

    @Test
    void kukriMaHracJenJednou() {
        inventar.pridej(TypPredmetu.KUKRI, 1);
        inventar.pridej(TypPredmetu.KUKRI, 1);

        assertEquals(1, inventar.getPocet(TypPredmetu.KUKRI));
    }

    @Test
    void odebraniPredmetu() {
        inventar.pridej(TypPredmetu.PIVO, 2);

        assertTrue(inventar.odeber(TypPredmetu.PIVO));
        assertEquals(1, inventar.getPocet(TypPredmetu.PIVO));
        assertTrue(inventar.odeber(TypPredmetu.PIVO));
        assertFalse(inventar.obsahuje(TypPredmetu.PIVO));
    }

    @Test
    void odebraniPredmetuKteryHracNemaVratiFalse() {
        assertFalse(inventar.odeber(TypPredmetu.TRUBKOVA_BOMBA));
    }

    @Test
    void nekladnyPocetNejdePridat() {
        assertThrows(IllegalArgumentException.class, () -> inventar.pridej(TypPredmetu.PIVO, 0));
    }

    @Test
    void popisInventareJakoVGdd() {
        inventar.pridej(TypPredmetu.KUKRI, 1);
        inventar.pridej(TypPredmetu.PIVO, 2);
        inventar.pridej(TypPredmetu.VRHACI_NUZ, 1);

        // Pořadí je dané pořadím ve výčtu TypPredmetu
        assertEquals("Kukri, 1x vrhací nože, 2x pivo", inventar.getPopis());
    }
}
