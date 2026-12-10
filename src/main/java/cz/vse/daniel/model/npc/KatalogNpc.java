package cz.vse.daniel.model.npc;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Katalog všech postav ve hře – drží jejich "šablony" načtené ze souboru npc.csv.
 *
 * Šablona se nikdy nepoužívá přímo ve hře. Když hráč na postavu narazí,
 * katalog vytvoří novou kopii ({@link #vytvor(String)}) s plným zdravím.
 */
public class KatalogNpc {

    /** Šablony postav podle id (LinkedHashMap zachová pořadí ze souboru). */
    private final Map<String, Npc> sablony = new LinkedHashMap<>();

    /**
     * Přidá šablonu postavy.
     *
     * @throws IllegalArgumentException když už postava se stejným id v katalogu je
     */
    public void pridej(Npc sablona) {
        if (sablony.containsKey(sablona.getId())) {
            throw new IllegalArgumentException("NPC s id '" + sablona.getId() + "' už v katalogu je.");
        }
        sablony.put(sablona.getId(), sablona);
    }

    /**
     * Vytvoří novou postavu podle šablony.
     *
     * @param id identifikátor postavy, např. "vojak"
     * @return nová postava s plným zdravím, nebo prázdný Optional, když id neexistuje
     */
    public Optional<Npc> vytvor(String id) {
        return Optional.ofNullable(sablony.get(id)).map(Npc::vytvorKopii);
    }

    /** @return true, když katalog postavu s tímto id zná */
    public boolean obsahuje(String id) {
        return sablony.containsKey(id);
    }

    /** @return všechny šablony (jen pro čtení) */
    public Collection<Npc> getSablony() {
        return Collections.unmodifiableCollection(sablony.values());
    }

    /**
     * Vrátí šablony jednoho druhu – použití Stream API (filter + collect).
     *
     * @param druh hledaný druh postavy
     * @return seznam postav daného druhu v pořadí ze souboru
     */
    public List<Npc> podleDruhu(DruhNpc druh) {
        return sablony.values().stream()
                .filter(npc -> npc.getDruh() == druh)
                .collect(Collectors.toList());
    }
}
