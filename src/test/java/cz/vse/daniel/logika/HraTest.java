package cz.vse.daniel.logika;

import cz.vse.daniel.data.NacitacMapy;
import cz.vse.daniel.data.NacitacNpc;
import cz.vse.daniel.data.SpravceUlozeni;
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
    void pripravHru() throws Exception {
        // náhoda 99: žádná náhodná setkání a průzkum nic nenajde – testy pohybu jsou předvídatelné
        hra = new Hra(NacitacMapy.nactiVychoziMapu(), NacitacNpc.nactiVychoziKatalog(),
                new SpravceUlozeni(), new PevnaNahoda(99));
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

    /** Pomocná metoda – opakuje "akce" + "jit_dal", dokud hráč nedojde na konec lokality. */
    private void dojdiNaKonecLokality() {
        while (!hra.getHrac().jeNaKonciLokality()) {
            hra.zpracujPrikaz("akce");
            hra.zpracujPrikaz("jit_dal");
            vyhrajSoubojKdyzProbiha();
        }
    }

    /**
     * Pevná setkání (výběrčí daní, manažer, predátor) zahájí souboj. Testy pohybu se soubojem
     * nezabývají, proto nepřátele rovnou "porazíme" a ukončíme tah – hra souboj vyhodnotí jako výhru.
     */
    private void vyhrajSoubojKdyzProbiha() {
        if (hra.getSouboj() != null) {
            hra.getSouboj().getZiviNepratele().forEach(npc -> npc.utrpZraneni(1000));
            hra.zpracujPrikaz("tah");
        }
    }

    @Test
    void zKoncePozemkuJdeDoLesa() {
        dojdiNaKonecLokality();
        hra.zpracujPrikaz("akce");
        String odpoved = hra.zpracujPrikaz("prejit");

        assertTrue(odpoved.contains("Přešel jsi do lokality Les."));
        // text přechodu z lokality.csv
        assertTrue(odpoved.contains("Vyrazíš z pozemku"));
        // popis nové lokality
        assertTrue(odpoved.contains("Starý smíšený les."));
        assertEquals("les", hra.getHrac().getLokalita().getId());
        assertEquals(1, hra.getHrac().getSektor());
    }

    @Test
    void zLesaSeDaVratitNaPozemek() {
        dojdiNaKonecLokality();
        hra.zpracujPrikaz("akce");
        hra.zpracujPrikaz("prejit");       // jsme v lese, sektor 1

        hra.zpracujPrikaz("akce");
        hra.zpracujPrikaz("prejit pozemek");

        assertEquals("pozemek", hra.getHrac().getLokalita().getId());
        assertEquals(5, hra.getHrac().getSektor());
    }

    @Test
    void zObchoduUzNejdeZpetDoLesa() {
        dojdiNaKonecLokality();
        hra.zpracujPrikaz("akce");
        hra.zpracujPrikaz("prejit");       // les
        dojdiNaKonecLokality();
        hra.zpracujPrikaz("akce");
        hra.zpracujPrikaz("prejit");       // obchod, sektor 1

        assertEquals("obchod", hra.getHrac().getLokalita().getId());
        // v prvním sektoru obchodu se "prejit" nenabízí – cesta zpět neexistuje
        String nabidka = hra.zpracujPrikaz("akce");
        assertFalse(nabidka.contains("prejit"));
    }

    @Test
    void prejitDoNeexistujiciLokality() {
        dojdiNaKonecLokality();
        hra.zpracujPrikaz("akce");
        String odpoved = hra.zpracujPrikaz("prejit mesic");

        assertTrue(odpoved.contains("se odsud nedostaneš"));
        assertEquals("pozemek", hra.getHrac().getLokalita().getId());
    }

    @Test
    void napovedaVypiseVsechnyPrikazy() {
        String odpoved = hra.zpracujPrikaz("napoveda");

        assertTrue(odpoved.contains("status – "));
        assertTrue(odpoved.contains("jit_dal – "));
        assertTrue(odpoved.contains("prejit – "));
        assertTrue(odpoved.contains("leceni – "));
    }

    @Test
    void kazdyPrikazMaPopis() {
        // Projdeme všechny nabídky a ověříme, že žádný příkaz nemá prázdný popis
        for (Menu nabidka : Menu.values()) {
            hra.getPrikazy(nabidka).forEach(prikaz ->
                    assertFalse(prikaz.getPopis().isBlank(), "Příkaz " + prikaz.getNazev() + " nemá popis"));
        }
    }

    @Test
    void neznamyPrikazOdkazujeNaNapovedu() {
        String odpoved = hra.zpracujPrikaz("skakat");
        assertTrue(odpoved.contains("napoveda"));
    }

    /** Pomocná metoda – dojde na konec lokality a přejde do další. Vrátí odpověď hry. */
    private String prejdiDoDalsiLokality() {
        dojdiNaKonecLokality();
        hra.zpracujPrikaz("akce");
        return hra.zpracujPrikaz("prejit");
    }

    @Test
    void celaCestaPoMapeAzRogalemDomu() {
        // Pozemek -> Les -> Obchod -> Vojenský tábor -> Hustý les -> (rogalo) -> Pozemek
        prejdiDoDalsiLokality();
        assertEquals("les", hra.getHrac().getLokalita().getId());

        prejdiDoDalsiLokality();
        assertEquals("obchod", hra.getHrac().getLokalita().getId());

        prejdiDoDalsiLokality();
        assertEquals("tabor", hra.getHrac().getLokalita().getId());

        prejdiDoDalsiLokality();
        assertEquals("husty_les", hra.getHrac().getLokalita().getId());

        String odpoved = prejdiDoDalsiLokality();
        assertTrue(odpoved.contains("rogalo"));
        assertEquals("pozemek", hra.getHrac().getLokalita().getId());
        assertEquals(1, hra.getHrac().getSektor());
    }

    @Test
    void zTaboraSeDaVratitDoObchodu() {
        prejdiDoDalsiLokality();   // les
        prejdiDoDalsiLokality();   // obchod
        prejdiDoDalsiLokality();   // tábor, sektor 1

        hra.zpracujPrikaz("akce");
        hra.zpracujPrikaz("prejit obchod");

        assertEquals("obchod", hra.getHrac().getLokalita().getId());
        assertEquals(3, hra.getHrac().getSektor());   // obchod má 3 sektory, vracíme se na jeho konec
    }

    @Test
    void naKonciPozemkuCekaVyberciDani() {
        for (int i = 0; i < 3; i++) {          // sektory 2, 3, 4 – nic se nestane
            hra.zpracujPrikaz("akce");
            hra.zpracujPrikaz("jit_dal");
        }
        hra.zpracujPrikaz("akce");
        String odpoved = hra.zpracujPrikaz("jit_dal");   // sektor 5 = poslední

        assertTrue(odpoved.contains("Výběrčí daní"));
        assertEquals(Menu.SOUBOJ, hra.getMenu());
    }

    @Test
    void prozkoumatSeVSektoruNabizaJenJednou() {
        String nabidka = hra.zpracujPrikaz("akce");
        assertTrue(nabidka.contains("prozkoumat"));

        hra.zpracujPrikaz("prozkoumat");

        assertFalse(hra.zpracujPrikaz("akce").contains("prozkoumat"));
    }
}
