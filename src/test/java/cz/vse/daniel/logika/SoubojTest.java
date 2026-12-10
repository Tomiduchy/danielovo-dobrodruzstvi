package cz.vse.daniel.logika;

import cz.vse.daniel.model.Hrac;
import cz.vse.daniel.model.Lokalita;
import cz.vse.daniel.model.TypPredmetu;
import cz.vse.daniel.model.npc.Nepritel;
import cz.vse.daniel.model.npc.Npc;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testy třídy {@link Souboj}. Náhodu nahrazuje {@link PevnaNahoda}, takže výsledky jsou vždy stejné.
 */
class SoubojTest {

    private Hrac hrac;

    @BeforeEach
    void priprav() {
        hrac = new Hrac(new Lokalita("pozemek", "Danielův pozemek", 5));
    }

    private Nepritel ochranka() {
        return new Nepritel("ochranka", "Ochranka", 10, 3, 1, "", false);
    }

    private Nepritel vojak() {
        return new Nepritel("vojak", "Voják", 14, 4, 3, "", false);
    }

    @Test
    void nepratelePriZacatkuDostanouZnackuAVzdalenost() {
        Npc a = ochranka();
        Npc b = vojak();

        new Souboj(hrac, List.of(a, b), new PevnaNahoda(0));

        assertEquals("A", a.getZnacka());
        assertEquals("B", b.getZnacka());
        assertEquals(1, a.getVzdalenost());
    }

    @Test
    void uderZblizkaStojiDvaBody() {
        Npc ochranka = ochranka();
        Souboj souboj = new Souboj(hrac, List.of(ochranka), new PevnaNahoda(0));   // vzdálenost 1

        souboj.uderit(ochranka);

        assertEquals(10 - Souboj.ZRANENI_KUKRI_ZBLIZKA, ochranka.getZdravi());
        assertEquals(Souboj.AKCNI_BODY_ZA_TAH - Souboj.CENA_UDERU, souboj.getAkcniBody());
    }

    @Test
    void kukriNaDalkuJeMaloUcinna() {
        Npc ochranka = ochranka();
        Souboj souboj = new Souboj(hrac, List.of(ochranka), new PevnaNahoda(99));  // vzdálenost 4

        String odpoved = souboj.uderit(ochranka);

        assertEquals(10 - Souboj.ZRANENI_KUKRI_NA_DALKU, ochranka.getZdravi());
        assertTrue(odpoved.contains("málo účinná"));
    }

    @Test
    void vrhaciNuzBezNozeNejde() {
        Npc ochranka = ochranka();
        Souboj souboj = new Souboj(hrac, List.of(ochranka), new PevnaNahoda(99));

        String odpoved = souboj.vrhnout(ochranka);

        assertEquals("Nemáš žádný vrhací nůž.", odpoved);
        assertEquals(Souboj.AKCNI_BODY_ZA_TAH, souboj.getAkcniBody());
    }

    @Test
    void vrhaciNuzZasahneNaDalkuASpotrebujeSe() {
        hrac.getInventar().pridej(TypPredmetu.VRHACI_NUZ, 1);
        Npc ochranka = ochranka();
        Souboj souboj = new Souboj(hrac, List.of(ochranka), new PevnaNahoda(99));  // vzdálenost 4

        souboj.vrhnout(ochranka);

        assertEquals(10 - Souboj.ZRANENI_NOZE, ochranka.getZdravi());
        assertFalse(hrac.getInventar().obsahuje(TypPredmetu.VRHACI_NUZ));
    }

    @Test
    void bombaZasahneVsechny() {
        hrac.getInventar().pridej(TypPredmetu.TRUBKOVA_BOMBA, 1);
        Npc a = ochranka();
        Npc b = vojak();
        Souboj souboj = new Souboj(hrac, List.of(a, b), new PevnaNahoda(99));

        souboj.bum();

        assertEquals(10 - Souboj.ZRANENI_BOMBY, a.getZdravi());
        assertEquals(14 - Souboj.ZRANENI_BOMBY, b.getZdravi());
    }

    @Test
    void nepritelVDosahuPoTahuZautoci() {
        Npc vojak = vojak();
        Souboj souboj = new Souboj(hrac, List.of(vojak), new PevnaNahoda(0));      // vzdálenost 1

        souboj.ukoncitTah();

        assertEquals(Hrac.MAX_ZDRAVI - 4, hrac.getZdravi());
        assertEquals(Souboj.AKCNI_BODY_ZA_TAH, souboj.getAkcniBody());           // nový tah hráče
    }

    @Test
    void nepritelMimoDosahSePriblizi() {
        Npc ochranka = ochranka();
        Souboj souboj = new Souboj(hrac, List.of(ochranka), new PevnaNahoda(99));  // vzdálenost 4, dosah 1

        souboj.ukoncitTah();

        assertEquals(3, ochranka.getVzdalenost());
        assertEquals(Hrac.MAX_ZDRAVI, hrac.getZdravi());
    }

    @Test
    void kdyzDojdouBodyHrajiNepratele() {
        Npc vojak = vojak();
        Souboj souboj = new Souboj(hrac, List.of(vojak), new PevnaNahoda(0));

        souboj.uderit(vojak);                 // 3 → 1 bod
        String odpoved = souboj.vyhnout();    // 1 → 0 bodů, tah končí

        assertTrue(odpoved.contains("Tah nepřátel"));
    }

    @Test
    void uspesnyUhyb() {
        Npc vojak = vojak();
        Souboj souboj = new Souboj(hrac, List.of(vojak), new PevnaNahoda(0));      // každá šance vyjde

        String odpoved = souboj.vyhnout();

        assertTrue(odpoved.contains("uhnul jsi"));
        assertEquals(Hrac.MAX_ZDRAVI, hrac.getZdravi());
    }

    @Test
    void nedostatekAkcnichBodu() {
        Npc ochranka = ochranka();
        Souboj souboj = new Souboj(hrac, List.of(ochranka), new PevnaNahoda(99));
        souboj.uderit(ochranka);              // zbývá 1 bod

        String odpoved = souboj.uderit(ochranka);

        assertTrue(odpoved.startsWith("Na to potřebuješ"));
        assertEquals(1, souboj.getAkcniBody());
    }

    @Test
    void lysohlavkyPridajiAkcniBody() {
        hrac.getInventar().pridej(TypPredmetu.LYSOHLAVKY, 1);
        Souboj souboj = new Souboj(hrac, List.of(ochranka()), new PevnaNahoda(99));

        souboj.posilit();

        assertEquals(Souboj.AKCNI_BODY_ZA_TAH + Souboj.AKCNI_BODY_Z_LYSOHLAVEK, souboj.getAkcniBody());
    }

    @Test
    void leceniVSoubojiNestojiBody() {
        hrac.setZdravi(10);
        hrac.getInventar().pridej(TypPredmetu.PIVO, 1);
        Souboj souboj = new Souboj(hrac, List.of(ochranka()), new PevnaNahoda(99));

        souboj.vylecit();

        assertEquals(15, hrac.getZdravi());
        assertEquals(Souboj.AKCNI_BODY_ZA_TAH, souboj.getAkcniBody());
    }

    @Test
    void vyhraARozdaniKoristi() {
        Npc vyberci = new Nepritel("vyberci_dani", "Výběrčí daní", 4, 2, 1, "", false);
        Souboj souboj = new Souboj(hrac, List.of(vyberci), new PevnaNahoda(0));    // kořist vždy, první = pivo

        String odpoved = souboj.uderit(vyberci);

        assertTrue(souboj.jeVyhrany());
        assertTrue(odpoved.contains("Vyhrál jsi souboj!"));
        assertEquals(1, hrac.getInventar().getPocet(TypPredmetu.PIVO));
    }

    @Test
    void prohra() {
        hrac.setZdravi(3);
        Souboj souboj = new Souboj(hrac, List.of(vojak()), new PevnaNahoda(0));

        String odpoved = souboj.ukoncitTah();

        assertTrue(souboj.jeProhrany());
        assertTrue(odpoved.contains("Konec hry"));
    }

    @Test
    void cilPodleZnacky() {
        Npc a = ochranka();
        Npc b = vojak();
        Souboj souboj = new Souboj(hrac, List.of(a, b), new PevnaNahoda(0));

        assertSame(b, souboj.najdiCil(new String[]{"b"}).orElseThrow());
        assertTrue(souboj.najdiCil(new String[0]).isEmpty());   // dva nepřátelé → musí napsat značku
    }

    @Test
    void tvarSlovaAkcniBody() {
        assertEquals("1 akční bod", Souboj.textBodu(1));
        assertEquals("3 akční body", Souboj.textBodu(3));
        assertEquals("5 akčních bodů", Souboj.textBodu(5));
    }
}
