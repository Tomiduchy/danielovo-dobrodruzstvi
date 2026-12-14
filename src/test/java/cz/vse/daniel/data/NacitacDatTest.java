package cz.vse.daniel.data;

import cz.vse.daniel.Data;
import cz.vse.daniel.model.Lokalita;
import cz.vse.daniel.model.Nepritel;
import cz.vse.daniel.model.Npc;
import cz.vse.daniel.model.Obchodnik;
import cz.vse.daniel.model.TypPredmetu;
import cz.vse.daniel.model.Zebrak;
import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.StringReader;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NacitacDatTest {

    private static BufferedReader text(String obsah) {
        return new BufferedReader(new StringReader(obsah));
    }

    @Test
    void nactePostavy() {
        Map<String, Npc> postavy = Data.postavy();
        assertEquals(8, postavy.size());
        assertTrue(postavy.get("bezdomovec") instanceof Zebrak);
        assertTrue(postavy.get("nomad") instanceof Obchodnik);
        Nepritel manazer = (Nepritel) postavy.get("manazer");
        assertTrue(manazer.jeBoss());
        assertEquals(List.of(TypPredmetu.POTRAVINY), manazer.getPredmety());
    }

    @Test
    void nacteMapuPodleGdd() {
        Map<String, Lokalita> mapa = Data.mapa();
        assertEquals(List.of("pozemek", "les", "obchod", "tabor", "husty_les"), List.copyOf(mapa.keySet()));
        assertTrue(mapa.get("obchod").getVychodyZpet().isEmpty());
        assertEquals(List.of(mapa.get("pozemek")), mapa.get("husty_les").getVychodyVpred());
        assertEquals(List.of("ochranka", "manazer"), mapa.get("obchod").getPevnaSetkani());
    }

    @Test
    void komentareAPrazdneRadkySePreskoci() {
        Map<String, Npc> postavy = NacitacDat.nactiNpc(text("# komentář\n\nx;X;NEPRITEL;5;1;1;;0;Ahoj\n"));
        assertEquals(1, postavy.size());
    }

    @Test
    void chybyVDatech() {
        assertThrows(IllegalArgumentException.class, () -> NacitacDat.nactiNpc(text("x;X;NEPRITEL;abc;1;1;;0;Ahoj")));
        assertThrows(IllegalArgumentException.class, () -> NacitacDat.nactiNpc(text("x;X;DRAK;5;1;1;;0;Ahoj")));
        assertThrows(IllegalArgumentException.class, () -> NacitacDat.nactiNpc(text("x;X")));
        assertThrows(IllegalArgumentException.class,
                () -> NacitacDat.nactiMapu(text("a;A;2;;;;;;duch;"), Data.postavy()));
        assertThrows(IllegalArgumentException.class,
                () -> NacitacDat.nactiMapu(text("a;A;2;nikam;;;;;;"), Data.postavy()));
    }
}
