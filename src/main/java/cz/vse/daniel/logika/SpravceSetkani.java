package cz.vse.daniel.logika;

import cz.vse.daniel.model.Hrac;
import cz.vse.daniel.model.Lokalita;
import cz.vse.daniel.model.TypPredmetu;
import cz.vse.daniel.model.npc.KatalogNpc;
import cz.vse.daniel.model.npc.Npc;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Řeší, co se stane, když hráč vstoupí do sektoru, a průzkum sektorů (podle kapitoly 3 a 6 v GDD).
 *
 * <ul>
 *     <li><b>Pevné setkání</b> – v posledním sektoru některých lokalit se hráč vždy utká
 *         s danými postavami (výběrčí daní na pozemku, ochranka a manažer v obchodě,
 *         predátor v hustém lese). Každé proběhne jen jednou.</li>
 *     <li><b>Náhodné setkání</b> – při první návštěvě sektoru může hráč narazit
 *         na postavu, která se v lokalitě vyskytuje. Nepřítel hned zaútočí.</li>
 *     <li><b>Průzkum</b> – každý sektor jde prozkoumat jednou a najít v něm předměty lokality.</li>
 * </ul>
 *
 * Navštívené a prozkoumané sektory se neukládají – GDD chce ukládat jen zdraví, polohu a inventář.
 */
public class SpravceSetkani {

    /** Šance (v %), že hráč v novém sektoru na někoho narazí. */
    public static final int SANCE_SETKANI = 40;

    /** Nejvýš kolik různých nálezů může průzkum jednoho sektoru přinést. */
    public static final int MAX_NALEZU = 2;

    private final KatalogNpc katalog;
    private final Nahoda nahoda;

    /** Sektory, kde už hráč byl, ve tvaru "id_lokality:sektor" (HashSet – rychlé hledání). */
    private final Set<String> navstiveneSektory = new HashSet<>();

    /** Sektory, které už hráč prozkoumal. */
    private final Set<String> prozkoumaneSektory = new HashSet<>();

    /** Lokality, jejichž pevné setkání už proběhlo. */
    private final Set<String> probehlaPevnaSetkani = new HashSet<>();

    public SpravceSetkani(KatalogNpc katalog, Nahoda nahoda) {
        this.katalog = katalog;
        this.nahoda = nahoda;
    }

    /**
     * Vyhodnotí vstup hráče do sektoru, ve kterém právě stojí.
     * Když dojde k souboji, sám ho ve hře zahájí.
     *
     * @param hra hra, ve které se to děje
     * @return text pro hráče, např. "Nenarazil jsi na nikoho."
     */
    public String vstupDoSektoru(Hra hra) {
        Hrac hrac = hra.getHrac();
        Lokalita lokalita = hrac.getLokalita();
        boolean prvniNavsteva = navstiveneSektory.add(klic(hrac));   // add vrátí false, když už tam byl

        // 1) Pevné setkání v posledním sektoru lokality
        if (hrac.jeNaKonciLokality() && !lokalita.getPevnaSetkani().isEmpty()
                && probehlaPevnaSetkani.add(lokalita.getId())) {
            List<Npc> postavy = vytvorPostavy(lokalita.getPevnaSetkani());
            return predstav(postavy) + "\n" + hra.zahajSouboj(postavy);
        }

        // 2) Náhodné setkání při první návštěvě sektoru
        if (prvniNavsteva && !lokalita.getNpc().isEmpty() && nahoda.sance(SANCE_SETKANI)) {
            String id = lokalita.getNpc().get(nahoda.cislo(lokalita.getNpc().size()));
            Npc postava = katalog.vytvor(id).orElseThrow();
            if (postava.jeNepratelske()) {
                // Nepřátelé chodí ve skupinkách po jednom až dvou
                List<Npc> skupina = new ArrayList<>();
                skupina.add(postava);
                if (nahoda.cislo(2) == 1) {
                    skupina.add(postava.vytvorKopii());
                }
                return predstav(skupina) + "\n" + hra.zahajSouboj(skupina);
            }
            return predstav(List.of(postava)) + "\nChvíli si tě prohlíží a pak jde dál.";
        }
        return "Nenarazil jsi na nikoho.";
    }

    /** @return true, když jde aktuální sektor prozkoumat (ještě nebyl a lokalita má co nabídnout) */
    public boolean lzeProzkoumat(Hrac hrac) {
        return !hrac.getLokalita().getPredmety().isEmpty() && !prozkoumaneSektory.contains(klic(hrac));
    }

    /**
     * Prozkoumá aktuální sektor: najde 0 až 2 druhy předmětů lokality, každý 1–2 kusy.
     *
     * @return text pro hráče ve formátu z GDD, např. "Našel jsi: 2x pivo, 1x vrhací nože"
     */
    public String prozkoumat(Hrac hrac) {
        if (!lzeProzkoumat(hrac)) {
            return "Tady už není co hledat.";
        }
        prozkoumaneSektory.add(klic(hrac));
        List<TypPredmetu> moznosti = hrac.getLokalita().getPredmety();

        // EnumMap sečte nálezy stejného předmětu a udrží pořadí z výčtu
        Map<TypPredmetu, Integer> nalezy = new EnumMap<>(TypPredmetu.class);
        int pocetNalezu = nahoda.cislo(MAX_NALEZU + 1);
        for (int i = 0; i < pocetNalezu; i++) {
            TypPredmetu predmet = moznosti.get(nahoda.cislo(moznosti.size()));
            int kusu = nahoda.cislo(2) + 1;
            nalezy.merge(predmet, kusu, Integer::sum);
        }
        if (nalezy.isEmpty()) {
            return "Prohledal jsi celý sektor, ale nic jsi nenašel.";
        }
        nalezy.forEach((predmet, kusu) -> hrac.getInventar().pridej(predmet, kusu));
        return "Našel jsi: " + nalezy.entrySet().stream()
                .map(nalez -> nalez.getValue() + "x " + nalez.getKey().getNazev())
                .collect(Collectors.joining(", "));
    }

    /** Vytvoří postavy podle seznamu id (každá je nová kopie s plným zdravím). */
    private List<Npc> vytvorPostavy(List<String> idPostav) {
        return idPostav.stream()
                .map(id -> katalog.vytvor(id).orElseThrow())
                .collect(Collectors.toList());
    }

    /** Text "Narazil jsi na: Ochranka, Manažer" + úvodní věty postav. */
    private String predstav(List<Npc> postavy) {
        String jmena = postavy.stream().map(Npc::getPopis).collect(Collectors.joining(", "));
        String dialogy = postavy.stream()
                .map(npc -> npc.getJmeno() + ": „" + npc.getDialog() + "“")
                .distinct()
                .collect(Collectors.joining("\n"));
        return "Narazil jsi na: " + jmena + "\n" + dialogy;
    }

    private String klic(Hrac hrac) {
        return hrac.getLokalita().getId() + ":" + hrac.getSektor();
    }
}
