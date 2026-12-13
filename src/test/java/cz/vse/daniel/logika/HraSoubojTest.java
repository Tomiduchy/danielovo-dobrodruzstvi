package cz.vse.daniel.logika;

import cz.vse.daniel.data.NacitacMapy;
import cz.vse.daniel.data.NacitacNpc;
import cz.vse.daniel.data.SpravceUlozeni;
import cz.vse.daniel.model.Hrac;
import cz.vse.daniel.model.npc.Nepritel;
import cz.vse.daniel.model.npc.Npc;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Souboj ovládaný textovými příkazy přes {@link Hra}, jak ho hraje hráč.
 */
class HraSoubojTest {

    private Hra hra;

    @BeforeEach
    void pripravHru() throws Exception {
        // náhoda 0: nepřátelé začínají u hráče a každá šance vyjde
        hra = new Hra(NacitacMapy.nactiVychoziMapu(), NacitacNpc.nactiVychoziKatalog(),
                new SpravceUlozeni(Path.of("neexistuje.txt")), new PevnaNahoda(0));
    }

    private Npc slabyNepritel() {
        return new Nepritel("vyberci_dani", "Výběrčí daní", 6, 2, 1, "", false);
    }

    @Test
    void zahajeniSoubojePrepneNabidku() {
        hra.zahajSouboj(List.of(slabyNepritel()));

        assertEquals(Menu.SOUBOJ, hra.getMenu());
        String nabidka = hra.getNabidka();
        assertTrue(nabidka.contains("A) Výběrčí daní"));
        assertTrue(nabidka.contains("uderit"));
    }

    @Test
    void bezNozeSeVrhnutiNenabizi() {
        hra.zahajSouboj(List.of(slabyNepritel()));

        assertFalse(hra.getNabidka().contains("vrhnout"));
    }

    @Test
    void vSoubojiNejdeUkladat() {
        hra.zahajSouboj(List.of(slabyNepritel()));

        String odpoved = hra.zpracujPrikaz("ulozit");

        assertTrue(odpoved.startsWith("Tomuhle příkazu nerozumím."));
    }

    @Test
    void vyhraVratiHraceDoHlavniNabidky() {
        hra.zahajSouboj(List.of(slabyNepritel()));

        hra.zpracujPrikaz("uderit a");       // 6 → 2 zdraví, zbývá 1 bod
        hra.zpracujPrikaz("tah");             // výběrčí zaútočí
        String odpoved = hra.zpracujPrikaz("uderit");   // jediný nepřítel – značka není potřeba

        assertTrue(odpoved.contains("Vyhrál jsi souboj!"));
        assertEquals(Menu.HLAVNI, hra.getMenu());
        assertNull(hra.getSouboj());
        assertEquals(Hrac.MAX_ZDRAVI - 2, hra.getHrac().getZdravi());
    }

    @Test
    void prohraUkonciHru() {
        hra.getHrac().setZdravi(1);
        hra.zahajSouboj(List.of(slabyNepritel()));

        String odpoved = hra.zpracujPrikaz("tah");

        assertTrue(odpoved.contains("Daniel padl"));
        assertTrue(hra.isKonec());
    }

    @Test
    void spatnaZnacka() {
        hra.zahajSouboj(List.of(slabyNepritel()));

        String odpoved = hra.zpracujPrikaz("uderit z");

        assertTrue(odpoved.startsWith("Na koho?"));
        assertEquals(Menu.SOUBOJ, hra.getMenu());
    }
}
