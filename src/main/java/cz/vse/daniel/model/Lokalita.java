package cz.vse.daniel.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Jedna lokalita herního světa (např. Danielův pozemek, Les, Obchod).
 *
 * Každá lokalita je rozdělená na několik sektorů, kterými hráč prochází
 * (sektory jsou číslované od 1 do {@link #getPocetSektoru()}).
 *
 * Lokality jsou propojené východy. Rozlišujeme dva druhy:
 * <ul>
 *     <li><b>východy vpřed</b> – kam se dá jít z posledního sektoru lokality,</li>
 *     <li><b>východy zpět</b> – kam se dá vrátit z prvního sektoru lokality.</li>
 * </ul>
 * Díky tomu jde snadno udělat i jednosměrné cesty z mapy v GDD
 * (např. z Lesa do Obchodu se dá jít, ale z Obchodu zpět do Lesa už ne).
 */
public class Lokalita {

    /** Krátký identifikátor bez mezer a diakritiky, např. "husty_les". */
    private final String id;

    /** Název, který se ukazuje hráči, např. "Hustý les". */
    private final String nazev;

    /** Kolik sektorů lokalita má (vždy alespoň 1). */
    private final int pocetSektoru;

    /** Text, který se vypíše, když hráč z lokality odchází východem vpřed (může být prázdný). */
    private final String textPrechodu;

    /** Popis lokality, který se vypíše, když do ní hráč vstoupí (může být prázdný). */
    private final String popis;

    /** Lokality, do kterých se dá jít z posledního sektoru. */
    private final List<Lokalita> vychodyVpred = new ArrayList<>();

    /** Lokality, do kterých se dá vrátit z prvního sektoru. */
    private final List<Lokalita> vychodyZpet = new ArrayList<>();

    /** Předměty, které tu hráč může najít příkazem prozkoumat. */
    private List<TypPredmetu> predmety = List.of();

    /** Id postav, na které tu hráč může náhodně narazit. */
    private List<String> npc = List.of();

    /** Id postav, se kterými se hráč vždy utká v posledním sektoru (např. boss). */
    private List<String> pevnaSetkani = List.of();

    /**
     * Vytvoří novou lokalitu bez textu přechodu a zatím bez východů.
     *
     * @param id           identifikátor lokality (nesmí být prázdný)
     * @param nazev        název zobrazovaný hráči (nesmí být prázdný)
     * @param pocetSektoru počet sektorů (musí být alespoň 1)
     * @throws IllegalArgumentException když jsou parametry neplatné
     */
    public Lokalita(String id, String nazev, int pocetSektoru) {
        this(id, nazev, pocetSektoru, "");   // zavolá druhý konstruktor s prázdným textem
    }

    /**
     * Vytvoří novou lokalitu zatím bez východů.
     *
     * @param id           identifikátor lokality (nesmí být prázdný)
     * @param nazev        název zobrazovaný hráči (nesmí být prázdný)
     * @param pocetSektoru počet sektorů (musí být alespoň 1)
     * @param textPrechodu text při odchodu vpřed (null se bere jako prázdný text)
     * @throws IllegalArgumentException když jsou parametry neplatné
     */
    public Lokalita(String id, String nazev, int pocetSektoru, String textPrechodu) {
        this(id, nazev, pocetSektoru, textPrechodu, "");
    }

    /**
     * Vytvoří novou lokalitu se všemi texty, zatím bez východů.
     *
     * @param id           identifikátor lokality (nesmí být prázdný)
     * @param nazev        název zobrazovaný hráči (nesmí být prázdný)
     * @param pocetSektoru počet sektorů (musí být alespoň 1)
     * @param textPrechodu text při odchodu vpřed (null se bere jako prázdný text)
     * @param popis        popis lokality při vstupu (null se bere jako prázdný text)
     * @throws IllegalArgumentException když jsou parametry neplatné
     */
    public Lokalita(String id, String nazev, int pocetSektoru, String textPrechodu, String popis) {
        // Kontrola vstupů – lokalita bez jména nebo bez sektorů nedává smysl
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Id lokality nesmí být prázdné.");
        }
        if (nazev == null || nazev.isBlank()) {
            throw new IllegalArgumentException("Název lokality nesmí být prázdný.");
        }
        if (pocetSektoru < 1) {
            throw new IllegalArgumentException("Lokalita musí mít alespoň 1 sektor.");
        }
        this.id = id;
        this.nazev = nazev;
        this.pocetSektoru = pocetSektoru;
        this.textPrechodu = textPrechodu == null ? "" : textPrechodu;
        this.popis = popis == null ? "" : popis;
    }

    /**
     * Přidá východ vpřed – lokalitu, kam se dá jít z posledního sektoru.
     *
     * @param cil cílová lokalita
     */
    public void pridejVychodVpred(Lokalita cil) {
        vychodyVpred.add(Objects.requireNonNull(cil));
    }

    /**
     * Přidá východ zpět – lokalitu, kam se dá vrátit z prvního sektoru.
     *
     * @param cil cílová lokalita
     */
    public void pridejVychodZpet(Lokalita cil) {
        vychodyZpet.add(Objects.requireNonNull(cil));
    }

    /**
     * Nastaví, co v lokalitě je: předměty k nalezení a postavy (podle kapitoly 3 v GDD).
     *
     * @param predmety     předměty, které jde najít průzkumem
     * @param npc          id postav pro náhodná setkání
     * @param pevnaSetkani id postav, se kterými se hráč utká v posledním sektoru
     */
    public void nastavObsah(List<TypPredmetu> predmety, List<String> npc, List<String> pevnaSetkani) {
        this.predmety = List.copyOf(predmety);
        this.npc = List.copyOf(npc);
        this.pevnaSetkani = List.copyOf(pevnaSetkani);
    }

    /** @return předměty k nalezení (jen pro čtení) */
    public List<TypPredmetu> getPredmety() {
        return predmety;
    }

    /** @return id postav pro náhodná setkání (jen pro čtení) */
    public List<String> getNpc() {
        return npc;
    }

    /** @return id postav pro pevné setkání v posledním sektoru (jen pro čtení) */
    public List<String> getPevnaSetkani() {
        return pevnaSetkani;
    }

    public String getId() {
        return id;
    }

    public String getNazev() {
        return nazev;
    }

    public int getPocetSektoru() {
        return pocetSektoru;
    }

    public String getTextPrechodu() {
        return textPrechodu;
    }

    public String getPopis() {
        return popis;
    }

    /**
     * Vrací východy vpřed. Seznam nejde měnit zvenku (zapouzdření) –
     * nové východy se přidávají jen metodou {@link #pridejVychodVpred(Lokalita)}.
     */
    public List<Lokalita> getVychodyVpred() {
        return Collections.unmodifiableList(vychodyVpred);
    }

    /** Vrací východy zpět (jen pro čtení). */
    public List<Lokalita> getVychodyZpet() {
        return Collections.unmodifiableList(vychodyZpet);
    }

    /**
     * Dvě lokality jsou stejné, pokud mají stejné id.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Lokalita)) {
            return false;
        }
        return id.equals(((Lokalita) o).id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return nazev;
    }
}
