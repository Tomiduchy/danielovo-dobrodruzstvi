package cz.vse.daniel.logika;

import cz.vse.daniel.Data;
import cz.vse.daniel.data.SpravceUlozeni;
import cz.vse.daniel.model.Hrac;
import cz.vse.daniel.model.Lokalita;
import cz.vse.daniel.model.TypPredmetu;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Hra ovládaná textovými příkazy jako v konzoli. */
class HraTest {

    @TempDir
    Path slozka;

    private final Map<String, Lokalita> mapa = Data.mapa();

    /** Náhoda 99 = žádná náhodná setkání a nálezy. */
    private Hra hra(int nahoda) {
        return new Hra(mapa, Data.postavy(), new SpravceUlozeni(slozka.resolve("hra.txt")), Data.vzdy(nahoda));
    }

    @Test
    void uvodANabidka() {
        Hra hra = hra(99);
        assertTrue(hra.getUvod().contains("Danielovo Dobrodružství"));
        assertEquals("Dostupné činnosti: status, inventar, akce, ulozit, nacist, napoveda, konec", hra.getNabidka());
        assertTrue(hra.zpracujPrikaz("blbost").startsWith("Tomuhle příkazu nerozumím"));
        assertTrue(hra.zpracujPrikaz("status").contains("Lokace: Danielův pozemek"));
    }

    @Test
    void podnabidkaPlatiNaJedenPrikaz() {
        Hra hra = hra(99);
        hra.zpracujPrikaz("akce");
        assertEquals(Hra.Menu.AKCE, hra.getMenu());
        hra.zpracujPrikaz("jit_dal");
        assertEquals(Hra.Menu.HLAVNI, hra.getMenu());
        assertEquals(2, hra.getHrac().getSektor());
        hra.zpracujPrikaz("inventar");
        hra.zpracujPrikaz("vratit");
        assertEquals(Hra.Menu.HLAVNI, hra.getMenu());
    }

    @Test
    void pevneSetkaniNaKonciPozemku() {
        Hra hra = hra(99);
        for (int i = 0; i < 4; i++) {
            hra.zpracujPrikaz("akce");
            hra.zpracujPrikaz("jit_dal");
        }
        assertEquals(Hra.Menu.SOUBOJ, hra.getMenu());
        assertEquals("Výběrčí daní", hra.getSouboj().getZivi().get(0).getJmeno());
    }

    @Test
    void soubojPresPrikazy() {
        Hra hra = hra(0);
        hra.zahajSouboj(List.of(Data.postava("vyberci_dani")));
        assertTrue(hra.getNabidka().contains("uderit, vyhnout, tah, konec"));
        hra.zpracujPrikaz("uderit");
        hra.zpracujPrikaz("tah");
        hra.zpracujPrikaz("uderit a");
        assertNull(hra.getSouboj());
        assertEquals(Hra.Menu.HLAVNI, hra.getMenu());
        assertFalse(hra.isKonec());
    }

    @Test
    void setkaniPresPrikazy() {
        Hra hra = hra(99);
        hra.zahajSetkani(Data.postava("bezdomovec"));
        assertTrue(hra.getNabidka().contains("odmitnout, konec"));
        hra.zpracujPrikaz("odmitnout");
        assertEquals(Hra.Menu.HLAVNI, hra.getMenu());
        assertNull(hra.getSetkani());
    }

    @Test
    void obchodZablokujeCestuZpet() {
        Hra hra = hra(99);
        hra.getHrac().nastavPolohu(mapa.get("les"), 4);
        hra.zpracujPrikaz("akce");
        assertTrue(hra.zpracujPrikaz("prejit").contains("zpátky do lesa už to nepůjde"));
        hra.zpracujPrikaz("akce");
        assertTrue(hra.zpracujPrikaz("prejit").startsWith("Tohle teď udělat nemůžeš"));
    }

    @Test
    void prozkoumaniJenJednou() {
        Hra hra = hra(1);
        hra.zpracujPrikaz("akce");
        assertTrue(hra.zpracujPrikaz("prozkoumat").startsWith("Našel jsi: 2x vrhací nože"));
        hra.zpracujPrikaz("akce");
        assertTrue(hra.zpracujPrikaz("prozkoumat").startsWith("Tohle teď udělat nemůžeš"));
    }

    @Test
    void navratDomuSPotravinamiJeVyhra() {
        Hra hra = hra(99);
        hra.getHrac().nastavPolohu(mapa.get("husty_les"), 5);
        hra.getHrac().getInventar().pridej(TypPredmetu.POTRAVINY, 1);
        hra.zpracujPrikaz("akce");
        assertTrue(hra.zpracujPrikaz("prejit").contains("VYHRÁL JSI"));
        assertTrue(hra.isKonec());
        assertTrue(hra.isVyhra());
    }

    @Test
    void navratDomuBezPotravinNeniVyhra() {
        Hra hra = hra(99);
        hra.getHrac().nastavPolohu(mapa.get("husty_les"), 5);
        hra.zpracujPrikaz("akce");
        assertTrue(hra.zpracujPrikaz("prejit").contains("lednice pořád prázdná"));
        assertFalse(hra.isKonec());
    }

    @Test
    void ulozitANacist() {
        Hra hra = hra(99);
        hra.getHrac().setZdravi(7);
        hra.zpracujPrikaz("ulozit");
        hra.getHrac().setZdravi(Hrac.MAX_ZDRAVI);
        assertTrue(hra.zpracujPrikaz("nacist").startsWith("Hra byla načtena"));
        assertEquals(7, hra.getHrac().getZdravi());
    }

    @Test
    void napovedaAKonec() {
        Hra hra = hra(99);
        String napoveda = hra.zpracujPrikaz("napoveda");
        assertTrue(napoveda.contains("V souboji:") && napoveda.contains("uderit – "));
        hra.zpracujPrikaz("konec");
        assertTrue(hra.isKonec());
    }
}
