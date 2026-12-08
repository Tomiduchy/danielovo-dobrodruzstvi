package cz.vse.daniel.model;

import cz.vse.daniel.data.NacitacMapy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testy třídy {@link Mapa} – zkoušíme je na skutečné mapě hry načtené ze souboru lokality.csv.
 */
class MapaTest {

    private Mapa mapa;

    @BeforeEach
    void nactiMapu() throws Exception {
        mapa = NacitacMapy.nactiVychoziMapu();
    }

    @Test
    void mapaMaPetLokalit() {
        assertEquals(5, mapa.getLokality().size());
    }

    @Test
    void hraZacinaNaDanielovePozemku() {
        assertEquals("pozemek", mapa.getStartovniLokalita().getId());
    }

    @Test
    void zObchoduNejdeZpetDoLesa() {
        Lokalita obchod = mapa.getLokalita("obchod").orElseThrow();

        // Podle GDD vstup do obchodu zablokuje cestu zpět do lesa
        assertTrue(obchod.getVychodyZpet().isEmpty());
    }

    @Test
    void zHustehoLesaVedeRogaloDomu() {
        Lokalita hustyLes = mapa.getLokalita("husty_les").orElseThrow();

        assertTrue(hustyLes.getVychodyVpred().contains(mapa.getStartovniLokalita()));
        assertTrue(hustyLes.getTextPrechodu().contains("rogalo"));
    }

    @Test
    void neexistujiciLokalitaVraciPrazdnyOptional() {
        assertTrue(mapa.getLokalita("mesic").isEmpty());
    }

    @Test
    void dveLokalitySeStejnymIdNejdePridat() {
        Mapa novaMapa = new Mapa();
        novaMapa.pridejLokalitu(new Lokalita("les", "Les", 4));

        assertThrows(IllegalArgumentException.class, () -> novaMapa.pridejLokalitu(new Lokalita("les", "Jiný les", 2)));
    }
}
