package cz.vse.daniel;

import cz.vse.daniel.data.NacitacDat;
import cz.vse.daniel.logika.Hra;
import cz.vse.daniel.model.Npc;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Scanner;

/** Spouští hru v konzoli. */
public class Main {

    public static void main(String[] args) {
        Hra hra;
        try (BufferedReader npc = NacitacDat.otevri("/npc.csv");
             BufferedReader mapa = NacitacDat.otevri("/lokality.csv")) {
            Map<String, Npc> postavy = NacitacDat.nactiNpc(npc);
            hra = new Hra(NacitacDat.nactiMapu(mapa, postavy), postavy);
        } catch (IOException | IllegalArgumentException e) {
            System.err.println("Hru nejde spustit – chyba v herních datech: " + e.getMessage());
            return;
        }

        System.out.println(hra.getUvod());
        Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);
        while (!hra.isKonec()) {
            System.out.print("> ");
            if (!scanner.hasNextLine()) {
                break;
            }
            System.out.println(hra.zpracujPrikaz(scanner.nextLine()));
        }
    }
}
