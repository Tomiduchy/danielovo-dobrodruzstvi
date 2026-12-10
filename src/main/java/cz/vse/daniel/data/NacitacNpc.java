package cz.vse.daniel.data;

import cz.vse.daniel.model.TypPredmetu;
import cz.vse.daniel.model.npc.DruhNpc;
import cz.vse.daniel.model.npc.KatalogNpc;
import cz.vse.daniel.model.npc.Nepritel;
import cz.vse.daniel.model.npc.Npc;
import cz.vse.daniel.model.npc.Obchodnik;
import cz.vse.daniel.model.npc.Zebrak;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Načítá postavy (NPC) ze souboru npc.csv a skládá z nich {@link KatalogNpc}.
 *
 * Formát řádku:
 * <pre>id;jméno;druh;zdraví;útok;dosah;předměty;šance krádeže;dialog</pre>
 * Podle sloupce "druh" se vytvoří objekt správné třídy:
 * NEPRITEL a BOSS → {@link Nepritel}, ZEBRAK → {@link Zebrak}, OBCHODNIK → {@link Obchodnik}.
 */
public class NacitacNpc {

    /** Cesta k souboru s postavami uvnitř resources. */
    public static final String VYCHOZI_SOUBOR = "/npc.csv";

    private static final int POCET_SLOUPCU = 9;

    /**
     * Načte výchozí katalog postav z resources.
     *
     * @throws ChybaDatException když soubor chybí nebo je poškozený
     */
    public static KatalogNpc nactiVychoziKatalog() throws ChybaDatException {
        return new NacitacNpc().nactiZeZdroje(VYCHOZI_SOUBOR);
    }

    /**
     * Načte katalog ze souboru v resources.
     *
     * @param cesta cesta k souboru, např. "/npc.csv"
     * @throws ChybaDatException když soubor neexistuje, nejde přečíst nebo má špatný obsah
     */
    public KatalogNpc nactiZeZdroje(String cesta) throws ChybaDatException {
        InputStream vstup = NacitacNpc.class.getResourceAsStream(cesta);
        if (vstup == null) {
            throw new ChybaDatException("Soubor s postavami '" + cesta + "' nebyl nalezen.");
        }
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(vstup, StandardCharsets.UTF_8))) {
            return nacti(reader);
        } catch (IOException | UncheckedIOException e) {
            throw new ChybaDatException("Soubor s postavami se nepodařilo přečíst: " + e.getMessage(), e);
        }
    }

    /**
     * Načte katalog z libovolného zdroje textu (soubor, řetězec v testu, ...).
     *
     * @throws ChybaDatException když data nejsou ve správném formátu
     */
    public KatalogNpc nacti(BufferedReader reader) throws ChybaDatException {
        // Stream: oříznout řádky, vynechat prázdné a komentáře
        List<String> radky = reader.lines()
                .map(String::trim)
                .filter(radek -> !radek.isEmpty() && !radek.startsWith("#"))
                .collect(Collectors.toList());

        if (radky.isEmpty()) {
            throw new ChybaDatException("Soubor s postavami neobsahuje žádné NPC.");
        }

        KatalogNpc katalog = new KatalogNpc();
        for (String radek : radky) {
            String[] sloupce = radek.split(";", -1);
            if (sloupce.length < POCET_SLOUPCU) {
                throw new ChybaDatException("Řádek '" + radek + "' má málo sloupců (očekává se "
                        + POCET_SLOUPCU + ").");
            }
            try {
                katalog.pridej(vytvorNpc(sloupce));
            } catch (IllegalArgumentException e) {
                // chyba z konstruktoru NPC nebo duplicitní id → chyba dat
                throw new ChybaDatException("Chybná postava na řádku '" + radek + "': " + e.getMessage(), e);
            }
        }
        return katalog;
    }

    /**
     * Vytvoří postavu správné třídy podle sloupce "druh".
     *
     * @throws ChybaDatException když druh, čísla nebo předměty nejsou platné
     */
    private Npc vytvorNpc(String[] s) throws ChybaDatException {
        String id = s[0].trim();
        String jmeno = s[1].trim();
        DruhNpc druh = nactiDruh(s[2].trim(), id);
        int zdravi = nactiCislo(s[3], "zdraví", id);
        int utok = nactiCislo(s[4], "útok", id);
        int dosah = nactiCislo(s[5], "dosah", id);
        List<TypPredmetu> predmety = nactiPredmety(s[6], id);
        int sanceKradeze = nactiCislo(s[7], "šance krádeže", id);
        String dialog = s[8].trim();

        // Podle druhu vybereme třídu – tady vzniká konkrétní potomek abstraktní třídy Npc
        switch (druh) {
            case NEPRITEL:
                return new Nepritel(id, jmeno, zdravi, utok, dosah, dialog, false);
            case BOSS:
                return new Nepritel(id, jmeno, zdravi, utok, dosah, dialog, true);
            case ZEBRAK:
                return new Zebrak(id, jmeno, zdravi, utok, dosah, dialog, predmety);
            case OBCHODNIK:
                return new Obchodnik(id, jmeno, zdravi, utok, dosah, dialog, predmety, sanceKradeze);
            default:
                throw new ChybaDatException("Neznámý druh postavy: " + druh);
        }
    }

    private DruhNpc nactiDruh(String text, String id) throws ChybaDatException {
        try {
            return DruhNpc.valueOf(text);
        } catch (IllegalArgumentException e) {
            throw new ChybaDatException("Postava '" + id + "' má neznámý druh '" + text + "'.", e);
        }
    }

    private int nactiCislo(String text, String nazev, String id) throws ChybaDatException {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            throw new ChybaDatException("Údaj '" + nazev + "' u postavy '" + id + "' není číslo: " + text, e);
        }
    }

    /** Převede text "PIVO,LYSOHLAVKY" na seznam předmětů (prázdný text = prázdný seznam). */
    private List<TypPredmetu> nactiPredmety(String text, String id) throws ChybaDatException {
        List<String> nazvy = Arrays.stream(text.split(","))
                .map(String::trim)
                .filter(nazev -> !nazev.isEmpty())
                .collect(Collectors.toList());
        List<TypPredmetu> predmety = new ArrayList<>();
        for (String nazev : nazvy) {
            try {
                predmety.add(TypPredmetu.valueOf(nazev));
            } catch (IllegalArgumentException e) {
                throw new ChybaDatException("Postava '" + id + "' má neznámý předmět '" + nazev + "'.", e);
            }
        }
        return predmety;
    }
}
