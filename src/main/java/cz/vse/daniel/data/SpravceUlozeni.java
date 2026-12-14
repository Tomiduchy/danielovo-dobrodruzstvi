package cz.vse.daniel.data;

import cz.vse.daniel.model.Hrac;
import cz.vse.daniel.model.Lokalita;
import cz.vse.daniel.model.TypPredmetu;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Ukládá a načítá zdraví, polohu a inventář hráče. */
public class SpravceUlozeni {

    private final Path soubor;

    public SpravceUlozeni() {
        this(Path.of("ulozena_hra.txt"));
    }

    public SpravceUlozeni(Path soubor) {
        this.soubor = soubor;
    }

    public Path getSoubor() {
        return soubor;
    }

    public boolean existuje() {
        return Files.exists(soubor);
    }

    public void uloz(Hrac hrac) throws IOException {
        String inventar = hrac.getInventar().getPolozky().entrySet().stream()
                .map(e -> e.getKey().name() + ":" + e.getValue())
                .collect(Collectors.joining(","));
        Files.write(soubor, List.of(
                "zdravi=" + hrac.getZdravi(),
                "lokalita=" + hrac.getLokalita().getId(),
                "sektor=" + hrac.getSektor(),
                "inventar=" + inventar), StandardCharsets.UTF_8);
    }

    /** Hráče změní, jen když je celý soubor v pořádku. */
    public void nacti(Hrac hrac, Map<String, Lokalita> lokality) throws IOException {
        if (!existuje()) {
            throw new IOException("Žádná uložená hra zatím neexistuje.");
        }
        Map<String, String> hodnoty = Files.readAllLines(soubor, StandardCharsets.UTF_8).stream()
                .filter(r -> r.contains("="))
                .collect(Collectors.toMap(r -> r.substring(0, r.indexOf('=')).trim(),
                        r -> r.substring(r.indexOf('=') + 1).trim(), (prvni, druha) -> druha));
        try {
            int zdravi = Integer.parseInt(hodnota(hodnoty, "zdravi"));
            Lokalita lokalita = lokality.get(hodnota(hodnoty, "lokalita"));
            if (zdravi < 1 || zdravi > Hrac.MAX_ZDRAVI || lokalita == null) {
                throw new IllegalArgumentException("neplatné zdraví nebo lokalita");
            }
            Map<TypPredmetu, Integer> inventar = new EnumMap<>(TypPredmetu.class);
            for (String polozka : hodnota(hodnoty, "inventar").split(",")) {
                if (!polozka.isBlank()) {
                    String[] casti = polozka.split(":");
                    int pocet = Integer.parseInt(casti[1].trim());
                    if (pocet < 1) {
                        throw new IllegalArgumentException("záporný počet předmětu");
                    }
                    inventar.put(TypPredmetu.valueOf(casti[0].trim()), pocet);
                }
            }
            hrac.nastavPolohu(lokalita, Integer.parseInt(hodnota(hodnoty, "sektor")));
            hrac.setZdravi(zdravi);
            hrac.getInventar().vyprazdni();
            inventar.forEach(hrac.getInventar()::pridej);
        } catch (IllegalArgumentException | IndexOutOfBoundsException e) {
            throw new IllegalArgumentException("Uložená hra je poškozená (" + e.getMessage() + ").", e);
        }
    }

    private static String hodnota(Map<String, String> hodnoty, String klic) {
        String hodnota = hodnoty.get(klic);
        if (hodnota == null) {
            throw new IllegalArgumentException("chybí " + klic);
        }
        return hodnota;
    }
}
