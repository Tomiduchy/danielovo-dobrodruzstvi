package cz.vse.daniel.data;

import cz.vse.daniel.model.Lokalita;
import cz.vse.daniel.model.Nepritel;
import cz.vse.daniel.model.Npc;
import cz.vse.daniel.model.Obchodnik;
import cz.vse.daniel.model.TypPredmetu;
import cz.vse.daniel.model.Zebrak;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** Načítá postavy a lokality ze souborů CSV. */
public final class NacitacDat {

    private NacitacDat() {
    }

    /** Otevře soubor z resources (je přibalený v JAR). */
    public static BufferedReader otevri(String cesta) throws IOException {
        InputStream vstup = NacitacDat.class.getResourceAsStream(cesta);
        if (vstup == null) {
            throw new IOException("Soubor " + cesta + " nebyl nalezen.");
        }
        return new BufferedReader(new InputStreamReader(vstup, StandardCharsets.UTF_8));
    }

    public static Map<String, Npc> nactiNpc(BufferedReader reader) {
        Map<String, Npc> postavy = new LinkedHashMap<>();
        for (String[] s : radky(reader, 9)) {
            int zdravi = cislo(s[3]);
            int utok = cislo(s[4]);
            int dosah = cislo(s[5]);
            List<TypPredmetu> predmety = predmety(s[6]);
            Npc npc = switch (s[2]) {
                case "NEPRITEL", "BOSS" -> new Nepritel(s[0], s[1], zdravi, utok, dosah, predmety, s[8], s[2].equals("BOSS"));
                case "ZEBRAK" -> new Zebrak(s[0], s[1], zdravi, utok, dosah, predmety, s[8]);
                case "OBCHODNIK" -> new Obchodnik(s[0], s[1], zdravi, utok, dosah, predmety, s[8], cislo(s[7]));
                default -> throw new IllegalArgumentException("Neznámý druh postavy: " + s[2]);
            };
            postavy.put(npc.getId(), npc);
        }
        return postavy;
    }

    /** První lokalita v souboru je startovní. */
    public static Map<String, Lokalita> nactiMapu(BufferedReader reader, Map<String, Npc> postavy) {
        List<String[]> radky = radky(reader, 10);
        Map<String, Lokalita> mapa = new LinkedHashMap<>();
        for (String[] s : radky) {
            List<String> npc = seznam(s[8]);
            List<String> pevna = seznam(s[9]);
            Stream.concat(npc.stream(), pevna.stream()).filter(id -> !postavy.containsKey(id)).findFirst()
                    .ifPresent(id -> {
                        throw new IllegalArgumentException("Lokalita " + s[0] + " zná neznámou postavu " + id + ".");
                    });
            mapa.put(s[0], new Lokalita(s[0], s[1], cislo(s[2]), s[5], s[6], predmety(s[7]), npc, pevna));
        }
        for (String[] s : radky) { // východy až teď, kdy existují všechny lokality
            seznam(s[3]).forEach(id -> mapa.get(s[0]).pridejVychod(najdi(mapa, id), true));
            seznam(s[4]).forEach(id -> mapa.get(s[0]).pridejVychod(najdi(mapa, id), false));
        }
        return mapa;
    }

    /** Řádky bez prázdných a komentářů, rozdělené podle středníku. */
    private static List<String[]> radky(BufferedReader reader, int sloupcu) {
        List<String[]> radky = reader.lines()
                .map(String::trim)
                .filter(r -> !r.isEmpty() && !r.startsWith("#"))
                .map(r -> Arrays.stream(r.split(";", -1)).map(String::trim).toArray(String[]::new))
                .collect(Collectors.toList());
        if (radky.isEmpty() || radky.stream().anyMatch(s -> s.length < sloupcu)) {
            throw new IllegalArgumentException("Soubor je prázdný nebo má řádek s málo sloupci (čeká se " + sloupcu + ").");
        }
        return radky;
    }

    private static Lokalita najdi(Map<String, Lokalita> mapa, String id) {
        Lokalita lokalita = mapa.get(id);
        if (lokalita == null) {
            throw new IllegalArgumentException("Východ vede do neznámé lokality " + id + ".");
        }
        return lokalita;
    }

    private static int cislo(String text) {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("'" + text + "' není číslo.");
        }
    }

    private static List<String> seznam(String text) {
        return Arrays.stream(text.split(",")).map(String::trim).filter(s -> !s.isEmpty()).collect(Collectors.toList());
    }

    private static List<TypPredmetu> predmety(String text) {
        return seznam(text).stream().map(TypPredmetu::valueOf).collect(Collectors.toList());
    }
}
