package cz.vse.daniel.model;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Deque;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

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

    /**
     * Zjistí, do kterých lokalit se dá ze startovní lokality vůbec dostat.
     *
     * Používá algoritmus prohledávání do šířky (BFS): začneme ve startovní lokalitě,
     * postupně procházíme všechny její východy, pak východy sousedů atd.
     * Množina (HashSet) navštívených lokalit zajistí, že žádnou nenavštívíme dvakrát.
     *
     * @return množina dosažitelných lokalit (včetně startovní)
     */
    public Set<Lokalita> getDosazitelneLokality() {
        Set<Lokalita> navstivene = new HashSet<>();
        if (startovniLokalita == null) {
            return navstivene;
        }
        Deque<Lokalita> fronta = new ArrayDeque<>();   // lokality, které ještě musíme projít
        fronta.add(startovniLokalita);
        navstivene.add(startovniLokalita);

        while (!fronta.isEmpty()) {
            Lokalita aktualni = fronta.poll();
            // Sousedé jsou všechny lokality, kam vede východ vpřed nebo zpět
            List<Lokalita> sousede = new ArrayList<>(aktualni.getVychodyVpred());
            sousede.addAll(aktualni.getVychodyZpet());
            for (Lokalita soused : sousede) {
                if (navstivene.add(soused)) {   // add vrátí true, jen když tam lokalita ještě nebyla
                    fronta.add(soused);
                }
            }
        }
        return navstivene;
    }

    /**
     * @return lokality, do kterých se ze startu nedá dostat, seřazené podle názvu
     *         (v dobře navržené mapě je seznam prázdný)
     */
    public List<Lokalita> getNedosazitelneLokality() {
        Set<Lokalita> dosazitelne = getDosazitelneLokality();
        return lokality.values().stream()
                .filter(lokalita -> !dosazitelne.contains(lokalita))
                .sorted((a, b) -> a.getNazev().compareTo(b.getNazev()))
                .collect(Collectors.toList());
    }
}
