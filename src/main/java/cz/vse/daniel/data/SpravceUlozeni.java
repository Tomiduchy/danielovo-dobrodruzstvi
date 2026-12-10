package cz.vse.daniel.data;

import cz.vse.daniel.model.Hrac;
import cz.vse.daniel.model.Lokalita;
import cz.vse.daniel.model.Mapa;
import cz.vse.daniel.model.TypPredmetu;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Ukládá a načítá rozehranou hru do/z textového souboru.
 *
 * Podle GDD (kapitola 8) se ukládá zdraví hráče, jeho lokalita a sektor
 * a položky v inventáři. Soubor má jednoduchý formát "klíč=hodnota", např.:
 * <pre>
 * zdravi=15
 * lokalita=les
 * sektor=2
 * inventar=KUKRI:1,PIVO:2
 * </pre>
 */
public class SpravceUlozeni {

    /** Výchozí soubor – vytvoří se ve složce, ze které je hra spuštěná. */
    public static final Path VYCHOZI_SOUBOR = Path.of("ulozena_hra.txt");

    private static final String KLIC_ZDRAVI = "zdravi";
    private static final String KLIC_LOKALITA = "lokalita";
    private static final String KLIC_SEKTOR = "sektor";
    private static final String KLIC_INVENTAR = "inventar";

    private final Path soubor;

    /** Správce, který ukládá do výchozího souboru. */
    public SpravceUlozeni() {
        this(VYCHOZI_SOUBOR);
    }

    /**
     * @param soubor soubor, do kterého se bude ukládat (testy si tak mohou zvolit dočasný soubor)
     */
    public SpravceUlozeni(Path soubor) {
        this.soubor = soubor;
    }

    public Path getSoubor() {
        return soubor;
    }

    /** @return true, když uložená hra existuje */
    public boolean existujeUlozenaHra() {
        return Files.exists(soubor);
    }

    /**
     * Uloží stav hráče do souboru (případný starší soubor přepíše).
     *
     * @param hrac hráč, jehož stav se ukládá
     * @throws IOException když zápis do souboru selže (např. chybí práva)
     */
    public void uloz(Hrac hrac) throws IOException {
        // Inventář převedeme streamem na text "KUKRI:1,PIVO:2"
        String inventar = hrac.getInventar().getPolozky().entrySet().stream()
                .map(polozka -> polozka.getKey().name() + ":" + polozka.getValue())
                .collect(Collectors.joining(","));

        List<String> radky = new ArrayList<>();
        radky.add("# Uložená hra – Danielovo Dobrodružství");
        radky.add(KLIC_ZDRAVI + "=" + hrac.getZdravi());
        radky.add(KLIC_LOKALITA + "=" + hrac.getLokalita().getId());
        radky.add(KLIC_SEKTOR + "=" + hrac.getSektor());
        radky.add(KLIC_INVENTAR + "=" + inventar);

        Files.write(soubor, radky, StandardCharsets.UTF_8);
    }

    /**
     * Načte uloženou hru a nastaví podle ní hráče.
     *
     * Všechny hodnoty se nejdřív přečtou a zkontrolují a teprve potom se změní hráč.
     * Když je soubor poškozený, hráč tak zůstane přesně ve stavu před načítáním.
     *
     * @param hrac hráč, kterému se nastaví načtený stav
     * @param mapa mapa hry (potřebujeme ji, abychom podle id našli lokalitu)
     * @throws ChybaDatException když soubor chybí, nejde přečíst nebo obsahuje neplatná data
     */
    public void nacti(Hrac hrac, Mapa mapa) throws ChybaDatException {
        List<String> radky;
        try {
            radky = Files.readAllLines(soubor, StandardCharsets.UTF_8);
        } catch (NoSuchFileException e) {
            throw new ChybaDatException("Žádná uložená hra zatím neexistuje.", e);
        } catch (IOException e) {
            throw new ChybaDatException("Uloženou hru se nepodařilo přečíst: " + e.getMessage(), e);
        }

        // Řádky "klíč=hodnota" převedeme streamem na mapu klíč -> hodnota
        Map<String, String> hodnoty = radky.stream()
                .map(String::trim)
                .filter(radek -> !radek.isEmpty() && !radek.startsWith("#"))
                .filter(radek -> radek.contains("="))
                .collect(Collectors.toMap(
                        radek -> radek.substring(0, radek.indexOf('=')).trim(),   // klíč = text před '='
                        radek -> radek.substring(radek.indexOf('=') + 1).trim(),  // hodnota = text za '='
                        (prvni, druha) -> druha));                                // stejný klíč 2x -> platí poslední

        // --- Kontrola všech hodnot ---
        int zdravi = nactiCislo(hodnoty, KLIC_ZDRAVI);
        if (zdravi < 1 || zdravi > Hrac.MAX_ZDRAVI) {
            throw new ChybaDatException("Zdraví v uložené hře musí být mezi 1 a " + Hrac.MAX_ZDRAVI + ".");
        }

        String idLokality = nactiText(hodnoty, KLIC_LOKALITA);
        Lokalita lokalita = mapa.getLokalita(idLokality)
                .orElseThrow(() -> new ChybaDatException("Uložená hra odkazuje na neznámou lokalitu '" + idLokality + "'."));

        int sektor = nactiCislo(hodnoty, KLIC_SEKTOR);
        if (sektor < 1 || sektor > lokalita.getPocetSektoru()) {
            throw new ChybaDatException("Sektor " + sektor + " v lokalitě " + lokalita.getNazev() + " neexistuje.");
        }

        Map<TypPredmetu, Integer> inventar = nactiInventar(nactiText(hodnoty, KLIC_INVENTAR));

        // --- Všechno je v pořádku, nastavíme hráče ---
        hrac.setZdravi(zdravi);
        hrac.nastavPolohu(lokalita, sektor);
        hrac.getInventar().vyprazdni();
        inventar.forEach((typ, pocet) -> hrac.getInventar().pridej(typ, pocet));
    }

    /** Vrátí hodnotu klíče, nebo vyhodí výjimku, když v souboru chybí. */
    private String nactiText(Map<String, String> hodnoty, String klic) throws ChybaDatException {
        String hodnota = hodnoty.get(klic);
        if (hodnota == null) {
            throw new ChybaDatException("V uložené hře chybí údaj '" + klic + "'.");
        }
        return hodnota;
    }

    /** Vrátí hodnotu klíče převedenou na číslo. */
    private int nactiCislo(Map<String, String> hodnoty, String klic) throws ChybaDatException {
        String hodnota = nactiText(hodnoty, klic);
        try {
            return Integer.parseInt(hodnota);
        } catch (NumberFormatException e) {
            throw new ChybaDatException("Údaj '" + klic + "' v uložené hře není číslo: " + hodnota, e);
        }
    }

    /**
     * Převede text "KUKRI:1,PIVO:2" na mapu předmětů a jejich počtů.
     * Prázdný text znamená prázdný inventář.
     */
    private Map<TypPredmetu, Integer> nactiInventar(String text) throws ChybaDatException {
        Map<TypPredmetu, Integer> vysledek = new EnumMap<>(TypPredmetu.class);
        if (text.isEmpty()) {
            return vysledek;
        }
        for (String polozka : text.split(",")) {
            String[] casti = polozka.trim().split(":");
            if (casti.length != 2) {
                throw new ChybaDatException("Neplatná položka inventáře: " + polozka);
            }
            try {
                TypPredmetu typ = TypPredmetu.valueOf(casti[0].trim());   // vyhodí výjimku pro neznámý předmět
                int pocet = Integer.parseInt(casti[1].trim());
                if (pocet < 1) {
                    throw new ChybaDatException("Počet předmětu " + typ.getNazev() + " musí být kladný.");
                }
                vysledek.put(typ, pocet);
            } catch (IllegalArgumentException e) {
                // NumberFormatException je potomkem IllegalArgumentException, takže chytíme obě chyby najednou
                throw new ChybaDatException("Neplatná položka inventáře: " + polozka, e);
            }
        }
        return vysledek;
    }
}
