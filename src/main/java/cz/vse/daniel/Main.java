package cz.vse.daniel;

import cz.vse.daniel.data.ChybaDatException;
import cz.vse.daniel.data.NacitacMapy;
import cz.vse.daniel.data.NacitacNpc;
import cz.vse.daniel.logika.Hra;
import cz.vse.daniel.model.Mapa;
import cz.vse.daniel.model.npc.KatalogNpc;

import java.nio.charset.StandardCharsets;
import java.util.Scanner;

/**
 * Vstupní bod aplikace – odsud se hra spouští.
 *
 * Main se stará jen o komunikaci s konzolí: čte příkazy z klávesnice,
 * posílá je hře a vypisuje její odpovědi. Veškerá logika je ve třídě {@link Hra}.
 */
public class Main {

    /**
     * Metoda main se zavolá jako první po spuštění programu.
     *
     * @param args argumenty z příkazové řádky (hra je nepoužívá)
     */
    public static void main(String[] args) {
        // Nejdřív načteme mapu a postavy ze souborů. Když se to nepovede, hra nemůže běžet.
        Mapa mapa;
        KatalogNpc katalog;
        try {
            mapa = NacitacMapy.nactiVychoziMapu();
            katalog = NacitacNpc.nactiVychoziKatalog();
            NacitacMapy.zkontrolujNpc(mapa, katalog);
        } catch (ChybaDatException e) {
            System.err.println("Hru nejde spustit – chyba v herních datech: " + e.getMessage());
            return;
        }

        Hra hra = new Hra(mapa, katalog);
        System.out.println(hra.getUvod());

        // try-with-resources: Scanner se po skončení bloku sám zavře
        try (Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8)) {
            // Herní smyčka – běží, dokud hráč hru neukončí
            while (!hra.isKonec()) {
                System.out.print("> ");
                if (!scanner.hasNextLine()) {
                    break;  // vstup skončil (např. Ctrl+D) – ukončíme hru
                }
                String radek = scanner.nextLine();
                System.out.println(hra.zpracujPrikaz(radek));
            }
        }
    }
}
