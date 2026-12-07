package cz.vse.daniel.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testy třídy {@link Mapa}.
 */
class MapaTest {

    @Test
    void vychoziMapaMaPetLokalit() {
        Mapa mapa = Mapa.vytvorVychoziMapu();

        assertEquals(5, mapa.getLokality().size());
    }

    @Test
    void hraZacinaNaDanielovePozemku() {
        Mapa mapa = Mapa.vytvorVychoziMapu();

        assertEquals("pozemek", mapa.getStartovniLokalita().getId());
    }

    @Test
    void zObchoduNejdeZpetDoLesa() {
        Mapa mapa = Mapa.vytvorVychoziMapu();
        Lokalita obchod = mapa.getLokalita("obchod").orElseThrow();

        // Podle GDD vstup do obchodu zablokuje cestu zpět do lesa
        assertTrue(obchod.getVychodyZpet().isEmpty());
    }

    @Test
    void zHustehoLesaVedeRogaloDomu() {
        Mapa mapa = Mapa.vytvorVychoziMapu();
        Lokalita hustyLes = mapa.getLokalita("husty_les").orElseThrow();

        assertTrue(hustyLes.getVychodyVpred().contains(mapa.getStartovniLokalita()));
    }

    @Test
    void neexistujiciLokalitaVraciPrazdnyOptional() {
        Mapa mapa = Mapa.vytvorVychoziMapu();

        assertTrue(mapa.getLokalita("mesic").isEmpty());
    }

    @Test
    void dveLokalitySeStejnymIdNejdePridat() {
        Mapa mapa = new Mapa();
        mapa.pridejLokalitu(new Lokalita("les", "Les", 4));

        assertThrows(IllegalArgumentException.class, () -> mapa.pridejLokalitu(new Lokalita("les", "Jiný les", 2)));
    }
}
