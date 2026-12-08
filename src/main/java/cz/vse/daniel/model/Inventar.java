package cz.vse.daniel.model;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Inventář hráče – eviduje, kolik kusů kterého předmětu hráč má.
 *
 * Data jsou v mapě "druh předmětu -&gt; počet kusů". EnumMap je speciální
 * mapa pro klíče typu enum – je rychlá a drží předměty v pořadí,
 * v jakém jsou definované v {@link TypPredmetu}, takže výpis je vždy stejně seřazený.
 */
public class Inventar {

    /** Počty kusů jednotlivých předmětů. Předmět, který hráč nemá, v mapě vůbec není. */
    private final Map<TypPredmetu, Integer> polozky = new EnumMap<>(TypPredmetu.class);

    /**
     * Přidá do inventáře zadaný počet kusů předmětu.
     * Jedinečný předmět (kukri) může mít hráč nejvýš jeden.
     *
     * @param typ   druh předmětu
     * @param pocet kolik kusů přidat (musí být kladné)
     * @throws IllegalArgumentException když je počet menší než 1
     */
    public void pridej(TypPredmetu typ, int pocet) {
        if (pocet < 1) {
            throw new IllegalArgumentException("Počet přidávaných předmětů musí být kladný.");
        }
        if (typ.isJedinecny()) {
            polozky.put(typ, 1);
        } else {
            // merge: když předmět v mapě není, vloží "pocet", jinak k původní hodnotě přičte "pocet"
            polozky.merge(typ, pocet, Integer::sum);
        }
    }

    /**
     * Odebere z inventáře jeden kus předmětu (např. když hráč vypije pivo).
     *
     * @param typ druh předmětu
     * @return true, když se předmět podařilo odebrat; false, když ho hráč neměl
     */
    public boolean odeber(TypPredmetu typ) {
        int pocet = getPocet(typ);
        if (pocet == 0) {
            return false;
        }
        if (pocet == 1) {
            polozky.remove(typ);      // poslední kus – předmět z inventáře zmizí úplně
        } else {
            polozky.put(typ, pocet - 1);
        }
        return true;
    }

    /**
     * @param typ druh předmětu
     * @return kolik kusů předmětu hráč má (0, když žádný)
     */
    public int getPocet(TypPredmetu typ) {
        return polozky.getOrDefault(typ, 0);
    }

    /** @return true, když hráč má alespoň jeden kus předmětu */
    public boolean obsahuje(TypPredmetu typ) {
        return getPocet(typ) > 0;
    }

    /** Vyprázdní inventář. */
    public void vyprazdni() {
        polozky.clear();
    }

    /** @return kopie obsahu inventáře jen pro čtení */
    public Map<TypPredmetu, Integer> getPolozky() {
        return Collections.unmodifiableMap(polozky);
    }

    /**
     * Vrátí obsah inventáře jako text pro hráče, např. "Kukri, 2x pivo, 1x vrhací nože".
     *
     * Používá Stream API: každou položku mapy převede (map) na text
     * a výsledky spojí čárkou (Collectors.joining).
     */
    public String getPopis() {
        if (polozky.isEmpty()) {
            return "nic";
        }
        return polozky.entrySet().stream()
                .map(polozka -> polozka.getKey().isJedinecny()
                        ? polozka.getKey().getNazev()                              // kukri bez počtu
                        : polozka.getValue() + "x " + polozka.getKey().getNazev()) // ostatní s počtem
                .collect(Collectors.joining(", "));
    }
}
