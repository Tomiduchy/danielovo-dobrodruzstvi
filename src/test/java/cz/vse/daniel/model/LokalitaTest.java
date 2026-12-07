package cz.vse.daniel.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testy třídy {@link Lokalita}.
 */
class LokalitaTest {

    @Test
    void vytvoreniLokality() {
        Lokalita les = new Lokalita("les", "Les", 4);

        assertEquals("les", les.getId());
        assertEquals("Les", les.getNazev());
        assertEquals(4, les.getPocetSektoru());
        assertTrue(les.getVychodyVpred().isEmpty());
        assertTrue(les.getVychodyZpet().isEmpty());
    }

    @Test
    void lokalitaMusiMitAlesponJedenSektor() {
        // Lokalita s 0 sektory je neplatná – konstruktor musí vyhodit výjimku
        assertThrows(IllegalArgumentException.class, () -> new Lokalita("les", "Les", 0));
    }

    @Test
    void lokalitaMusiMitNazev() {
        assertThrows(IllegalArgumentException.class, () -> new Lokalita("les", " ", 3));
        assertThrows(IllegalArgumentException.class, () -> new Lokalita("", "Les", 3));
    }

    @Test
    void pridaniVychodu() {
        Lokalita pozemek = new Lokalita("pozemek", "Danielův pozemek", 5);
        Lokalita les = new Lokalita("les", "Les", 4);

        pozemek.pridejVychodVpred(les);
        les.pridejVychodZpet(pozemek);

        assertTrue(pozemek.getVychodyVpred().contains(les));
        assertTrue(les.getVychodyZpet().contains(pozemek));
    }

    @Test
    void seznamVychoduNejdeMenitZvenku() {
        Lokalita les = new Lokalita("les", "Les", 4);
        Lokalita obchod = new Lokalita("obchod", "Obchod", 3);

        // Zapouzdření – vrácený seznam je jen pro čtení
        assertThrows(UnsupportedOperationException.class, () -> les.getVychodyVpred().add(obchod));
    }
}
