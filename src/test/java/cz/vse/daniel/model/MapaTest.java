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

    @Test
    void vsechnyLokalityHryJsouDosazitelne() {
        assertEquals(5, mapa.getDosazitelneLokality().size());
        assertTrue(mapa.getNedosazitelneLokality().isEmpty());
    }

    @Test
    void odpojenaLokalitaJeNedosazitelna() {
        Mapa novaMapa = new Mapa();
        Lokalita a = new Lokalita("a", "A", 1);
        Lokalita b = new Lokalita("b", "B", 1);
        Lokalita ostrov = new Lokalita("ostrov", "Ostrov", 1);
        a.pridejVychodVpred(b);
        novaMapa.pridejLokalitu(a);
        novaMapa.pridejLokalitu(b);
        novaMapa.pridejLokalitu(ostrov);

        assertEquals(1, novaMapa.getNedosazitelneLokality().size());
        assertSame(ostrov, novaMapa.getNedosazitelneLokality().get(0));
    }

    @Test
    void bossoveJsouVObchoduAHustemLese() {
        assertTrue(mapa.getLokalita("obchod").orElseThrow().getPevnaSetkani().contains("manazer"));
        assertTrue(mapa.getLokalita("husty_les").orElseThrow().getPevnaSetkani().contains("predator"));
    }

    @Test
    void lysohlavkyJenVLesich() {
        // GDD: lysohlávky jsou jen v Lese a Hustém lese
        long pocet = mapa.getLokality().stream()
                .filter(l -> l.getPredmety().contains(TypPredmetu.LYSOHLAVKY))
                .count();
        assertEquals(2L, pocet);
    }
}
