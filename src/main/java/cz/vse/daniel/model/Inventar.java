package cz.vse.daniel.model;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.stream.Collectors;

/** Kolik kusů kterého předmětu hráč má. */
public class Inventar {

    private final Map<TypPredmetu, Integer> polozky = new EnumMap<>(TypPredmetu.class);

    public void pridej(TypPredmetu typ, int pocet) {
        if (pocet < 1) {
            throw new IllegalArgumentException("Počet musí být kladný.");
        }
        polozky.merge(typ, pocet, Integer::sum);
        if (typ == TypPredmetu.KUKRI) {
            polozky.put(typ, 1); // kukri má hráč jen jednu
        }
    }

    public boolean odeber(TypPredmetu typ) {
        int pocet = getPocet(typ);
        if (pocet == 0) {
            return false;
        }
        if (pocet == 1) {
            polozky.remove(typ);
        } else {
            polozky.put(typ, pocet - 1);
        }
        return true;
    }

    public int getPocet(TypPredmetu typ) {
        return polozky.getOrDefault(typ, 0);
    }

    public boolean ma(TypPredmetu typ) {
        return getPocet(typ) > 0;
    }

    public void vyprazdni() {
        polozky.clear();
    }

    public Map<TypPredmetu, Integer> getPolozky() {
        return Collections.unmodifiableMap(polozky);
    }

    @Override
    public String toString() {
        if (polozky.isEmpty()) {
            return "nic";
        }
        return polozky.entrySet().stream()
                .map(e -> e.getKey() == TypPredmetu.KUKRI ? e.getKey().getNazev()
                        : e.getValue() + "x " + e.getKey().getNazev())
                .collect(Collectors.joining(", "));
    }
}
