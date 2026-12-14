package cz.vse.daniel.logika;

/** Zdroj náhody – v testech ho nahradí lambda s pevným číslem. */
@FunctionalInterface
public interface Nahoda {

    /** Náhodné číslo od 0 do hranice - 1. */
    int cislo(int hranice);

    default boolean sance(int procent) {
        return cislo(100) < procent;
    }
}
