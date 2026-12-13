package cz.vse.daniel.data;

import cz.vse.daniel.model.Lokalita;
import cz.vse.daniel.model.Mapa;
import cz.vse.daniel.model.TypPredmetu;
import cz.vse.daniel.model.npc.KatalogNpc;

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
import java.util.stream.Stream;

/**
 * Načítá mapu hry z textového souboru ve formátu CSV (hodnoty oddělené středníkem).
 *
 * Díky tomu nejsou lokality "natvrdo" v kódu – mapu jde upravit
 * jen změnou souboru src/main/resources/lokality.csv.
 *
 * Formát jednoho řádku:
 * <pre>id;název;počet sektorů;východy vpřed;východy zpět;text při odchodu vpřed;popis;předměty;NPC;pevná setkání</pre>
 * Prvních pět sloupců je povinných, ostatní ne.
 * Prázdné řádky a řádky začínající znakem # se přeskakují.
 */
public class NacitacMapy {

    /** Cesta k souboru s mapou uvnitř resources (lomítko na začátku = kořen classpath). */
    public static final String VYCHOZI_SOUBOR = "/lokality.csv";

    private static final String ODDELOVAC_SLOUPCU = ";";
    private static final String ODDELOVAC_VYCHODU = ",";
    private static final int MIN_POCET_SLOUPCU = 5;

    /**
     * Pohodlná zkratka – načte výchozí mapu hry z resources.
     *
     * @return načtená mapa
     * @throws ChybaDatException když soubor chybí nebo je poškozený
     */
    public static Mapa nactiVychoziMapu() throws ChybaDatException {
        return new NacitacMapy().nactiZeZdroje(VYCHOZI_SOUBOR);
    }

    /**
     * Načte mapu ze souboru uloženého v resources (je přibalený přímo v JAR souboru).
     *
     * @param cesta cesta k souboru, např. "/lokality.csv"
     * @return načtená mapa
     * @throws ChybaDatException když soubor neexistuje, nejde přečíst nebo má špatný obsah
     */
    public Mapa nactiZeZdroje(String cesta) throws ChybaDatException {
        InputStream vstup = NacitacMapy.class.getResourceAsStream(cesta);
        if (vstup == null) {
            throw new ChybaDatException("Soubor s mapou '" + cesta + "' nebyl nalezen.");
        }
        // try-with-resources zaručí, že se soubor zavře i v případě chyby
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(vstup, StandardCharsets.UTF_8))) {
            return nacti(reader);
        } catch (IOException | UncheckedIOException e) {
            throw new ChybaDatException("Soubor s mapou se nepodařilo přečíst: " + e.getMessage(), e);
        }
    }

    /**
     * Načte mapu z libovolného zdroje textu (soubor, řetězec v testu, ...).
     *
     * @param reader zdroj řádků CSV
     * @return načtená mapa
     * @throws ChybaDatException když data nejsou ve správném formátu
     */
    public Mapa nacti(BufferedReader reader) throws ChybaDatException {
        // 1) Přečteme všechny řádky a pomocí streamu vyhodíme prázdné řádky a komentáře
        List<String> radky = reader.lines()
                .map(String::trim)
                .filter(radek -> !radek.isEmpty())
                .filter(radek -> !radek.startsWith("#"))
                .collect(Collectors.toList());

        if (radky.isEmpty()) {
            throw new ChybaDatException("Soubor s mapou neobsahuje žádné lokality.");
        }

        // 2) Z každého řádku vytvoříme lokalitu a vložíme ji do mapy.
        //    Rozdělené sloupce si schováme – východy můžeme propojit až ve 3. kroku.
        Mapa mapa = new Mapa();
        List<String[]> vsechnyRadky = new ArrayList<>();
        for (String radek : radky) {
            // limit -1 zajistí, že se nezahodí prázdné sloupce na konci řádku
            String[] sloupce = radek.split(ODDELOVAC_SLOUPCU, -1);
            if (sloupce.length < MIN_POCET_SLOUPCU) {
                throw new ChybaDatException("Řádek '" + radek + "' má málo sloupců (očekává se alespoň "
                        + MIN_POCET_SLOUPCU + ").");
            }
            Lokalita lokalita = vytvorLokalitu(sloupce, radek);
            try {
                mapa.pridejLokalitu(lokalita);
            } catch (IllegalArgumentException e) {
                throw new ChybaDatException(e.getMessage(), e);   // např. dvě lokality se stejným id
            }
            vsechnyRadky.add(sloupce);
        }

        // 3) Propojíme východy. Až teď známe všechny lokality, takže východ může vést
        //    i do lokality, která je v souboru až níž.
        for (String[] sloupce : vsechnyRadky) {
            Lokalita lokalita = mapa.getLokalita(sloupce[0].trim()).orElseThrow();
            for (Lokalita cil : najdiLokality(mapa, sloupce[3])) {
                lokalita.pridejVychodVpred(cil);
            }
            for (Lokalita cil : najdiLokality(mapa, sloupce[4])) {
                lokalita.pridejVychodZpet(cil);
            }
        }

        // 4) Zkontrolujeme, že se hráč dostane do všech lokalit – jinak je v datech chyba
        List<Lokalita> nedosazitelne = mapa.getNedosazitelneLokality();
        if (!nedosazitelne.isEmpty()) {
            String nazvy = nedosazitelne.stream()
                    .map(Lokalita::getNazev)
                    .collect(Collectors.joining(", "));
            throw new ChybaDatException("Do těchto lokalit se nedá dostat: " + nazvy);
        }
        return mapa;
    }

    /**
     * Vytvoří lokalitu ze sloupců jednoho řádku a zkontroluje jejich hodnoty.
     */
    private Lokalita vytvorLokalitu(String[] sloupce, String radek) throws ChybaDatException {
        String id = sloupce[0].trim();
        String nazev = sloupce[1].trim();
        // nepovinné sloupce – když v řádku chybí, použije se prázdný text
        String textPrechodu = sloupce.length > 5 ? sloupce[5].trim() : "";
        String popis = sloupce.length > 6 ? sloupce[6].trim() : "";

        int pocetSektoru;
        try {
            pocetSektoru = Integer.parseInt(sloupce[2].trim());
        } catch (NumberFormatException e) {
            throw new ChybaDatException("Počet sektorů '" + sloupce[2] + "' u lokality '" + id + "' není číslo.", e);
        }

        Lokalita lokalita;
        try {
            lokalita = new Lokalita(id, nazev, pocetSektoru, textPrechodu, popis);
        } catch (IllegalArgumentException e) {
            // konstruktor Lokalita sám kontroluje hodnoty – jeho chybu převedeme na chybu dat
            throw new ChybaDatException("Chybná lokalita na řádku '" + radek + "': " + e.getMessage(), e);
        }

        // Obsah lokality: předměty, náhodná NPC a pevná setkání (nepovinné sloupce 8–10)
        List<TypPredmetu> predmety = nactiPredmety(sloupce.length > 7 ? sloupce[7] : "", id);
        List<String> npc = rozdelSeznam(sloupce.length > 8 ? sloupce[8] : "");
        List<String> pevnaSetkani = rozdelSeznam(sloupce.length > 9 ? sloupce[9] : "");
        lokalita.nastavObsah(predmety, npc, pevnaSetkani);
        return lokalita;
    }

    /** Rozdělí text "a, b,c" na seznam ["a", "b", "c"] (prázdný text = prázdný seznam). */
    private List<String> rozdelSeznam(String text) {
        return Arrays.stream(text.split(ODDELOVAC_VYCHODU))
                .map(String::trim)
                .filter(hodnota -> !hodnota.isEmpty())
                .collect(Collectors.toList());
    }

    /** Převede názvy předmětů (např. "PIVO,VRHACI_NUZ") na hodnoty výčtu TypPredmetu. */
    private List<TypPredmetu> nactiPredmety(String text, String idLokality) throws ChybaDatException {
        List<TypPredmetu> predmety = new ArrayList<>();
        for (String nazev : rozdelSeznam(text)) {
            try {
                predmety.add(TypPredmetu.valueOf(nazev));
            } catch (IllegalArgumentException e) {
                throw new ChybaDatException("Lokalita '" + idLokality + "' má neznámý předmět '" + nazev + "'.", e);
            }
        }
        return predmety;
    }

    /**
     * Zkontroluje, že všechny postavy uvedené v mapě existují v katalogu postav.
     * Mapa a postavy jsou ve dvou souborech, takže překlep v id by se jinak projevil až při hraní.
     *
     * @throws ChybaDatException když mapa odkazuje na neznámou postavu
     */
    public static void zkontrolujNpc(Mapa mapa, KatalogNpc katalog) throws ChybaDatException {
        List<String> nezname = mapa.getLokality().stream()
                .flatMap(lokalita -> Stream.concat(
                        lokalita.getNpc().stream(), lokalita.getPevnaSetkani().stream()))
                .filter(id -> !katalog.obsahuje(id))
                .distinct()
                .collect(Collectors.toList());
        if (!nezname.isEmpty()) {
            throw new ChybaDatException("Mapa odkazuje na neznámé postavy: " + String.join(", ", nezname));
        }
    }

    /**
     * Převede text se seznamem id (např. "les,obchod") na seznam lokalit.
     *
     * @throws ChybaDatException když některé id neodpovídá žádné lokalitě
     */
    private List<Lokalita> najdiLokality(Mapa mapa, String seznamId) throws ChybaDatException {
        List<String> idLokalit = Arrays.stream(seznamId.split(ODDELOVAC_VYCHODU))
                .map(String::trim)
                .filter(id -> !id.isEmpty())
                .collect(Collectors.toList());

        List<Lokalita> vysledek = new ArrayList<>();
        for (String id : idLokalit) {
            Lokalita cil = mapa.getLokalita(id)
                    .orElseThrow(() -> new ChybaDatException("Východ vede do neznámé lokality '" + id + "'."));
            vysledek.add(cil);
        }
        return vysledek;
    }
}
