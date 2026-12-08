package cz.vse.daniel.model;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Mapa herního světa – drží všechny lokality a ví, ve které hra začíná.
 *
 * Lokality jsou uložené v mapě (HashMap), kde klíčem je id lokality.
 * Díky tomu jde lokalitu rychle najít podle id.
 * Používáme LinkedHashMap, aby lokality zůstaly v pořadí, v jakém byly přidány.
 *
 * Samotná data mapy se načítají ze souboru – viz {@code cz.vse.daniel.data.NacitacMapy}.
 */
public class Mapa {

    /** Všechny lokality podle svého id. */
    private final Map<String, Lokalita> lokality = new LinkedHashMap<>();

    /** Lokalita, ve které hráč začíná (první přidaná lokalita). */
    private Lokalita startovniLokalita;

    /**
     * Přidá lokalitu do mapy. První přidaná lokalita se stane startovní.
     *
     * @param lokalita lokalita k přidání
     * @throws IllegalArgumentException když už lokalita se stejným id v mapě je
     */
    public void pridejLokalitu(Lokalita lokalita) {
        if (lokality.containsKey(lokalita.getId())) {
            throw new IllegalArgumentException("Lokalita s id '" + lokalita.getId() + "' už v mapě je.");
        }
        lokality.put(lokalita.getId(), lokalita);
        if (startovniLokalita == null) {
            startovniLokalita = lokalita;
        }
    }

    /**
     * Najde lokalitu podle id.
     *
     * @param id identifikátor lokality
     * @return Optional s lokalitou, nebo prázdný Optional, když taková lokalita není
     */
    public Optional<Lokalita> getLokalita(String id) {
        return Optional.ofNullable(lokality.get(id));
    }

    /** Vrací všechny lokality (jen pro čtení). */
    public Collection<Lokalita> getLokality() {
        return Collections.unmodifiableCollection(lokality.values());
    }

    public Lokalita getStartovniLokalita() {
        return startovniLokalita;
    }
}
