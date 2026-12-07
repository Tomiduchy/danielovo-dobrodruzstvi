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
     * Vytvoří mapu hry podle GDD:
     * <pre>
     * Danielův pozemek &lt;-&gt; Les -&gt; Obchod &lt;-&gt; Vojenský tábor &lt;-&gt; Hustý les -&gt; (rogalo) -&gt; Danielův pozemek
     * </pre>
     * Šipka "-&gt;" je cesta jen jedním směrem, "&lt;-&gt;" je cesta oběma směry.
     *
     * @return hotová mapa se všemi lokalitami a východy
     */
    public static Mapa vytvorVychoziMapu() {
        // 1) Vytvoříme lokality (id, název, počet sektorů)
        Lokalita pozemek = new Lokalita("pozemek", "Danielův pozemek", 5);
        Lokalita les = new Lokalita("les", "Les", 4);
        Lokalita obchod = new Lokalita("obchod", "Obchod", 3);
        Lokalita tabor = new Lokalita("tabor", "Vojenský tábor", 4);
        Lokalita hustyLes = new Lokalita("husty_les", "Hustý les", 5);

        // 2) Propojíme je východy
        pozemek.pridejVychodVpred(les);      // pozemek -> les
        les.pridejVychodZpet(pozemek);       // les -> zpět na pozemek
        les.pridejVychodVpred(obchod);       // les -> obchod (zpět už to nejde)
        obchod.pridejVychodVpred(tabor);     // obchod -> tábor
        tabor.pridejVychodZpet(obchod);      // tábor -> zpět do obchodu
        tabor.pridejVychodVpred(hustyLes);   // tábor -> hustý les
        hustyLes.pridejVychodZpet(tabor);    // hustý les -> zpět do tábora
        hustyLes.pridejVychodVpred(pozemek); // hustý les -> rogalem domů

        // 3) Vložíme je do mapy – pozemek první, takže je startovní
        Mapa mapa = new Mapa();
        mapa.pridejLokalitu(pozemek);
        mapa.pridejLokalitu(les);
        mapa.pridejLokalitu(obchod);
        mapa.pridejLokalitu(tabor);
        mapa.pridejLokalitu(hustyLes);
        return mapa;
    }
}
