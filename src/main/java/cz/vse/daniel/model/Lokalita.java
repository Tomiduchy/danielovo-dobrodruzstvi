package cz.vse.daniel.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Jedna lokalita mapy rozdělená na sektory. */
public class Lokalita {

    private final String id;
    private final String nazev;
    private final int pocetSektoru;
    private final String textPrechodu;
    private final String popis;
    private final List<TypPredmetu> predmety;
    private final List<String> npc;
    private final List<String> pevnaSetkani;
    private final List<Lokalita> vychodyVpred = new ArrayList<>();
    private final List<Lokalita> vychodyZpet = new ArrayList<>();

    public Lokalita(String id, String nazev, int pocetSektoru, String textPrechodu, String popis,
                    List<TypPredmetu> predmety, List<String> npc, List<String> pevnaSetkani) {
        if (pocetSektoru < 1) {
            throw new IllegalArgumentException("Lokalita " + id + " musí mít aspoň jeden sektor.");
        }
        this.id = id;
        this.nazev = nazev;
        this.pocetSektoru = pocetSektoru;
        this.textPrechodu = textPrechodu;
        this.popis = popis;
        this.predmety = List.copyOf(predmety);
        this.npc = List.copyOf(npc);
        this.pevnaSetkani = List.copyOf(pevnaSetkani);
    }

    /** Vpřed se odchází z posledního sektoru, zpět z prvního. */
    public void pridejVychod(Lokalita cil, boolean vpred) {
        (vpred ? vychodyVpred : vychodyZpet).add(cil);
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

    public List<TypPredmetu> getPredmety() {
        return predmety;
    }

    public List<String> getNpc() {
        return npc;
    }

    public List<String> getPevnaSetkani() {
        return pevnaSetkani;
    }

    public List<Lokalita> getVychodyVpred() {
        return Collections.unmodifiableList(vychodyVpred);
    }

    public List<Lokalita> getVychodyZpet() {
        return Collections.unmodifiableList(vychodyZpet);
    }
}
