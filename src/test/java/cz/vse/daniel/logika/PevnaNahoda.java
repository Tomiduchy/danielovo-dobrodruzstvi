package cz.vse.daniel.logika;

/**
 * Předvídatelná "náhoda" pro testy. Vrací zadaná čísla pořád dokola.
 *
 * <ul>
 *     <li>{@code new PevnaNahoda(0)} – vždy nejmenší číslo: nepřátelé hned u hráče,
 *         každá šance vyjde (úhyb, kořist ...),</li>
 *     <li>{@code new PevnaNahoda(99)} – vždy největší číslo: nepřátelé co nejdál,
 *         žádná šance nevyjde.</li>
 * </ul>
 */
public class PevnaNahoda implements Nahoda {

    private final int[] hodnoty;
    private int index = 0;

    public PevnaNahoda(int... hodnoty) {
        this.hodnoty = hodnoty;
    }

    @Override
    public int cislo(int hranice) {
        int hodnota = hodnoty[index % hodnoty.length];
        index++;
        return Math.min(hodnota, hranice - 1);   // nikdy mimo povolený rozsah
    }
}
