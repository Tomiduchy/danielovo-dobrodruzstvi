package cz.vse.daniel;

/**
 * Vstupní bod aplikace – odsud se hra spouští.
 *
 * V této první verzi jen vypíše úvodní text hry. Herní logika
 * (lokality, hráč, příkazy) přibude v dalších verzích.
 */
public class Main {

    /**
     * Metoda main se zavolá jako první po spuštění programu.
     *
     * @param args argumenty z příkazové řádky (hra je nepoužívá)
     */
    public static void main(String[] args) {
        // Úvodní text podle ukázky průběhu hry v GDD
        System.out.println("=== Danielovo Dobrodružství ===");
        System.out.println();
        System.out.println("Probudíš se a abys zahnal hlad, skočíš pro jídlo do lednice.");
        System.out.println("Zjistíš, že lednice je kompletně prázdná, tudíž popadneš svoji nabroušenou kukri");
        System.out.println("a vydáš se do obchodu jídlo nakrást.");
    }
}
