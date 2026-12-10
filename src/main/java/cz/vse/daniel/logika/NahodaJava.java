package cz.vse.daniel.logika;

import java.util.Random;

/**
 * Skutečná náhoda pro hru – používá třídu {@link Random} ze standardní knihovny Javy.
 */
public class NahodaJava implements Nahoda {

    private final Random random = new Random();

    @Override
    public int cislo(int hranice) {
        return random.nextInt(hranice);
    }
}
