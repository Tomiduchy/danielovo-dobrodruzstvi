package cz.vse.daniel.logika;

import cz.vse.daniel.model.Mapa;
import cz.vse.daniel.model.TypPredmetu;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testy třídy {@link Hra} – zkoušíme hru tak, jak ji ovládá hráč, tedy přes textové příkazy.
 */
class HraTest {

    private Hra hra;

    @BeforeEach
    void pripravHru() {
        hra = new Hra(Mapa.vytvorVychoziMapu());
    }

    @Test
    void statusVypiseZdraviLokaciASektor() {
        String odpoved = hra.zpracujPrikaz("status");

        assertTrue(odpoved.contains("Zdraví: 20/20"));
        assertTrue(odpoved.contains("Lokace: Danielův pozemek"));
        assertTrue(odpoved.contains("Sektor: 1 z 5"));
    }

    @Test
    void prikazAkcePrepneDoNabidkyAkci() {
        hra.zpracujPrikaz("akce");
        assertEquals(Menu.AKCE, hra.getMenu());

        hra.zpracujPrikaz("vratit");
        assertEquals(Menu.HLAVNI, hra.getMenu());
    }

    @Test
    void inventarVypiseKukri() {
        String odpoved = hra.zpracujPrikaz("inventar");

        assertTrue(odpoved.contains("Kukri"));
        assertEquals(Menu.INVENTAR, hra.getMenu());
    }

    @Test
    void leceniSPlnymZdravim() {
        hra.zpracujPrikaz("inventar");
        String odpoved = hra.zpracujPrikaz("leceni");

        assertTrue(odpoved.contains("Už máš plné zdraví."));
        // po podpříkazu se hráč vrátí do hlavní nabídky
        assertEquals(Menu.HLAVNI, hra.getMenu());
    }

    @Test
    void leceniPivem() {
        hra.getHrac().setZdravi(10);
        hra.getHrac().getInventar().pridej(TypPredmetu.PIVO, 1);

        hra.zpracujPrikaz("inventar");
        hra.zpracujPrikaz("leceni");

        assertEquals(15, hra.getHrac().getZdravi());
        assertFalse(hra.getHrac().getInventar().obsahuje(TypPredmetu.PIVO));
    }

    @Test
    void neznamyPrikaz() {
        String odpoved = hra.zpracujPrikaz("letat");
        assertTrue(odpoved.startsWith("Tomuhle příkazu nerozumím."));
    }

    @Test
    void prazdnyVstup() {
        String odpoved = hra.zpracujPrikaz("   ");
        assertTrue(odpoved.startsWith("Nezadal jsi žádný příkaz."));
    }

    @Test
    void velkaPismenaNevadi() {
        String odpoved = hra.zpracujPrikaz("  STATUS ");
        assertTrue(odpoved.contains("Zdraví: 20/20"));
    }

    @Test
    void konecUkonciHru() {
        hra.zpracujPrikaz("konec");
        assertTrue(hra.isKonec());
    }

    @Test
    void jitDalPosuneHraceDoDalsihoSektoru() {
        hra.zpracujPrikaz("akce");
        String odpoved = hra.zpracujPrikaz("jit_dal");

        assertTrue(odpoved.contains("Vstoupil jsi do sektoru 2 z 5."));
        assertEquals(2, hra.getHrac().getSektor());
        assertEquals(Menu.HLAVNI, hra.getMenu());
    }

    @Test
    void vPrvnimSektoruSeJitZpetNenabizi() {
        String nabidka = hra.zpracujPrikaz("akce");

        assertTrue(nabidka.contains("jit_dal"));
        assertFalse(nabidka.contains("jit_zpet"));
    }

    @Test
    void nedostupnouAkciNejdeProvest() {
        hra.zpracujPrikaz("akce");
        String odpoved = hra.zpracujPrikaz("jit_zpet");

        assertTrue(odpoved.startsWith("Tohle teď udělat nemůžeš."));
        assertEquals(1, hra.getHrac().getSektor());
    }
}
