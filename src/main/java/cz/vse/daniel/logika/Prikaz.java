package cz.vse.daniel.logika;

import java.util.function.BooleanSupplier;
import java.util.function.Function;

/** Příkaz hráče – název, popis do nápovědy, kdy jde použít a co udělá. */
public record Prikaz(String nazev, String popis, BooleanSupplier dostupny, Function<String[], String> akce) {
}
