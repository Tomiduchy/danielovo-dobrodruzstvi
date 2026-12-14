package cz.vse.daniel;

import cz.vse.daniel.data.NacitacDat;
import cz.vse.daniel.logika.Nahoda;
import cz.vse.daniel.model.Lokalita;
import cz.vse.daniel.model.Npc;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Map;

/** Skutečná data hry a pevná náhoda pro testy. */
public final class Data {

    private Data() {
    }

    public static Map<String, Npc> postavy() {
        try (BufferedReader r = NacitacDat.otevri("/npc.csv")) {
            return NacitacDat.nactiNpc(r);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public static Map<String, Lokalita> mapa() {
        try (BufferedReader r = NacitacDat.otevri("/lokality.csv")) {
            return NacitacDat.nactiMapu(r, postavy());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public static Npc postava(String id) {
        return postavy().get(id).kopie();
    }

    /** Náhoda, která vždy vrátí zadané číslo (nejvýš hranice - 1). */
    public static Nahoda vzdy(int cislo) {
        return hranice -> Math.min(cislo, hranice - 1);
    }
}
