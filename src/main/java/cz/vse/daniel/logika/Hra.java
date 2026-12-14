package cz.vse.daniel.logika;

import cz.vse.daniel.data.SpravceUlozeni;
import cz.vse.daniel.model.Hrac;
import cz.vse.daniel.model.Lokalita;
import cz.vse.daniel.model.Npc;
import cz.vse.daniel.model.TypPredmetu;

import java.io.IOException;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Hlavní logika hry – příkazy, nabídky, pohyb a setkání. */
public final class Hra {

    /** Nabídky, ve kterých může hráč být. */
    public enum Menu {
        HLAVNI("Dostupné činnosti", "Hlavní nabídka"),
        AKCE("Zvol akci", "Po příkazu akce"),
        INVENTAR("Zvol činnost", "Po příkazu inventar"),
        SOUBOJ("Tvůj tah", "V souboji"),
        SETKANI("Co uděláš", "Při setkání s postavou");

        private final String vyzva;
        private final String nadpis;

        Menu(String vyzva, String nadpis) {
            this.vyzva = vyzva;
            this.nadpis = nadpis;
        }
    }

    public static final int SANCE_SETKANI = 40;

    private final Map<String, Lokalita> lokality;
    private final Map<String, Npc> postavy;
    private final SpravceUlozeni ulozeni;
    private final Nahoda nahoda;
    private final Lokalita domov;
    private final Hrac hrac;
    private final Map<Menu, Map<String, Prikaz>> prikazy = new EnumMap<>(Menu.class);
    private final Set<String> navstivene = new HashSet<>();
    private final Set<String> prozkoumane = new HashSet<>();
    private final Set<String> pevnaHotova = new HashSet<>();
    private Menu menu = Menu.HLAVNI;
    private Souboj souboj;
    private Setkani setkani;
    private boolean konec;
    private boolean vyhra;

    public Hra(Map<String, Lokalita> lokality, Map<String, Npc> postavy) {
        this(lokality, postavy, new SpravceUlozeni(), new Random()::nextInt);
    }

    public Hra(Map<String, Lokalita> lokality, Map<String, Npc> postavy, SpravceUlozeni ulozeni, Nahoda nahoda) {
        this.lokality = lokality;
        this.postavy = postavy;
        this.ulozeni = ulozeni;
        this.nahoda = nahoda;
        this.domov = lokality.values().iterator().next(); // první lokalita v CSV
        this.hrac = new Hrac(domov);
        pridejPrikazy();
    }

    private void pridejPrikazy() {
        for (Menu m : Menu.values()) {
            prikazy.put(m, new LinkedHashMap<>());
        }
        BooleanSupplier vzdy = () -> true;
        pridej(Menu.HLAVNI, "status", "vypíše tvé zdraví, lokalitu a sektor", vzdy, p -> status());
        pridej(Menu.HLAVNI, "inventar", "vypíše, co máš v inventáři", vzdy,
                p -> prepni(Menu.INVENTAR, "V inventáři máš: " + hrac.getInventar()));
        pridej(Menu.HLAVNI, "akce", "zobrazí možné akce", vzdy, p -> prepni(Menu.AKCE, ""));
        pridej(Menu.HLAVNI, "ulozit", "uloží rozehranou hru do souboru", vzdy, p -> ulozit());
        pridej(Menu.HLAVNI, "nacist", "načte uloženou hru ze souboru", vzdy, p -> nacist());
        pridej(Menu.HLAVNI, "napoveda", "vypíše seznam všech příkazů", vzdy, p -> napoveda());

        pridej(Menu.AKCE, "jit_dal", "postoupíš o jeden sektor dál", () -> !hrac.jeNaKonci(), p -> jitDal());
        pridej(Menu.AKCE, "jit_zpet", "vrátíš se o jeden sektor zpět", () -> !hrac.jeNaZacatku(), p -> jitZpet());
        pridej(Menu.AKCE, "prozkoumat", "prohledáš sektor (každý jen jednou)", this::lzeProzkoumat, p -> prozkoumat());
        pridej(Menu.AKCE, "prejit", "přejdeš do jiné lokality (z prvního nebo posledního sektoru)",
                () -> !hrac.getDostupneLokality().isEmpty(), this::prejit);
        pridej(Menu.INVENTAR, "leceni", "vypiješ jedno pivo a vyléčíš se", vzdy, p -> hrac.vypijPivo());

        pridej(Menu.SOUBOJ, "uderit", "udeříš nepřítele kukri (2 akční body)", vzdy, p -> naCil(p, souboj::uderit));
        pridej(Menu.SOUBOJ, "vrhnout", "hodíš vrhací nůž (1 akční bod)", () -> ma(TypPredmetu.VRHACI_NUZ),
                p -> naCil(p, souboj::vrhnout));
        pridej(Menu.SOUBOJ, "bum", "hodíš trubkovou bombu na všechny (2 akční body)",
                () -> ma(TypPredmetu.TRUBKOVA_BOMBA), p -> souboj.bum());
        pridej(Menu.SOUBOJ, "vylecit", "vypiješ pivo (zdarma)", () -> ma(TypPredmetu.PIVO), p -> hrac.vypijPivo());
        pridej(Menu.SOUBOJ, "posilit", "sníš lysohlávky, +2 akční body", () -> ma(TypPredmetu.LYSOHLAVKY),
                p -> souboj.posilit());
        pridej(Menu.SOUBOJ, "vyhnout", "50% šance uhnout útokům (1 akční bod, konec tahu)", vzdy, p -> souboj.vyhnout());
        pridej(Menu.SOUBOJ, "tah", "ukončíš svůj tah", vzdy, p -> souboj.ukoncitTah());

        pridej(Menu.SETKANI, "dat", "dáš žebrákovi, o co žebrá (např. dat pivo)",
                () -> !setkani.coMuzeHracDat().isEmpty(), p -> setkani.dat(p));
        pridej(Menu.SETKANI, "odmitnout", "nic nedáš – žebrák může zaútočit", () -> setkani.jeZebrak(),
                p -> setkani.odmitnout());
        pridej(Menu.SETKANI, "obchodovat", "vyměníš předmět s obchodníkem", () -> setkani.lzeObchodovat(),
                p -> setkani.obchodovat());
        pridej(Menu.SETKANI, "okrast", "zkusíš obchodníka okrást", () -> !setkani.jeZebrak(), p -> setkani.okrast());
        pridej(Menu.SETKANI, "odejit", "rozloučíš se a jdeš dál", () -> !setkani.jeZebrak(), p -> setkani.odejit());

        for (Menu m : List.of(Menu.AKCE, Menu.INVENTAR)) {
            pridej(m, "vratit", "vrátíš se na výběr činností", vzdy, p -> "");
        }
        for (Menu m : List.of(Menu.HLAVNI, Menu.SOUBOJ, Menu.SETKANI)) {
            pridej(m, "konec", "ukončí hru", vzdy, p -> {
                konec = true;
                return "Hra byla ukončena. Díky za hraní!";
            });
        }
    }

    private void pridej(Menu m, String nazev, String popis, BooleanSupplier dostupny, Function<String[], String> akce) {
        prikazy.get(m).put(nazev, new Prikaz(nazev, popis, dostupny, akce));
    }

    public String getUvod() {
        return "=== Danielovo Dobrodružství ===\n\n"
                + "Probudíš se a abys zahnal hlad, skočíš pro jídlo do lednice.\n"
                + "Zjistíš, že lednice je kompletně prázdná, tudíž popadneš svoji nabroušenou kukri\n"
                + "a vydáš se do obchodu jídlo nakrást.\n\n"
                + (ulozeni.existuje() ? "Máš uloženou rozehranou hru – načteš ji příkazem nacist.\n\n" : "")
                + getNabidka();
    }

    public String zpracujPrikaz(String vstup) {
        String[] slova = vstup.trim().toLowerCase(Locale.ROOT).split("\\s+");
        Prikaz prikaz = prikazy.get(menu).get(slova[0]);
        if (prikaz == null) {
            return "Tomuhle příkazu nerozumím. Všechny příkazy vypíše napoveda.\n" + getNabidka();
        }
        if (!prikaz.dostupny().getAsBoolean()) {
            return "Tohle teď udělat nemůžeš.\n" + getNabidka();
        }
        Menu predtim = menu;
        String vysledek = prikaz.akce().apply(Arrays.copyOfRange(slova, 1, slova.length));
        if (menu == predtim && (menu == Menu.AKCE || menu == Menu.INVENTAR)) {
            menu = Menu.HLAVNI; // podnabídka platí jen na jeden příkaz
        }
        vysledek += vyhodnot();
        if (konec) {
            return vysledek;
        }
        return vysledek.isEmpty() ? getNabidka() : vysledek + "\n" + getNabidka();
    }

    /** Po příkazu ukončí skončené setkání nebo souboj. */
    private String vyhodnot() {
        if (setkani != null && setkani.jeUkonceno()) {
            Setkani skoncene = setkani;
            setkani = null;
            menu = Menu.HLAVNI;
            if (skoncene.zacinaSouboj()) {
                return "\n" + zahajSouboj(List.of(skoncene.getPostava()));
            }
        }
        if (souboj != null && (souboj.jeVyhrany() || souboj.jeProhrany())) {
            konec = souboj.jeProhrany();
            souboj = null;
            menu = Menu.HLAVNI;
        }
        return "";
    }

    public String getNabidka() {
        String nazvy = prikazy.get(menu).values().stream()
                .filter(p -> p.dostupny().getAsBoolean())
                .map(Prikaz::nazev)
                .collect(Collectors.joining(", "));
        if (menu == Menu.SOUBOJ) {
            return souboj.getPrehled() + "\n" + menu.vyzva + " (akční body: " + souboj.getAkcniBody() + "): " + nazvy;
        }
        if (menu == Menu.SETKANI) {
            return setkani.getUvod() + "\n" + menu.vyzva + ": " + nazvy;
        }
        return menu.vyzva + ": " + nazvy;
    }

    public String zahajSouboj(List<Npc> nepratele) {
        souboj = new Souboj(hrac, nepratele, nahoda);
        menu = Menu.SOUBOJ;
        return "Začíná souboj!";
    }

    public String zahajSetkani(Npc postava) {
        setkani = new Setkani(hrac, postava, nahoda);
        menu = Menu.SETKANI;
        return "";
    }

    private String prepni(Menu nove, String text) {
        menu = nove;
        return text;
    }

    private boolean ma(TypPredmetu typ) {
        return hrac.getInventar().ma(typ);
    }

    private String naCil(String[] parametry, Function<Npc, String> utok) {
        return souboj.najdiCil(parametry).map(utok).orElse("Na koho? Napiš značku nepřítele, např. uderit A.");
    }

    private String sektor() {
        return hrac.getSektor() + " z " + hrac.getLokalita().getPocetSektoru();
    }

    private String klic() {
        return hrac.getLokalita().getId() + ":" + hrac.getSektor();
    }

    private String status() {
        String popis = hrac.getLokalita().getPopis();
        return "Zdraví: " + hrac.getZdravi() + "/" + Hrac.MAX_ZDRAVI + "\n"
                + "Lokace: " + hrac.getLokalita().getNazev() + "\n"
                + "Sektor: " + sektor() + (popis.isEmpty() ? "" : "\n" + popis);
    }

    private String jitDal() {
        hrac.jdiDal();
        return "Vstoupil jsi do sektoru " + sektor() + ". " + vstupDoSektoru();
    }

    private String jitZpet() {
        hrac.jdiZpet();
        return "Vrátil ses do sektoru " + sektor() + ".";
    }

    private String prejit(String[] parametry) {
        List<Lokalita> dostupne = hrac.getDostupneLokality();
        String hledany = String.join(" ", parametry);
        Optional<Lokalita> cil = parametry.length == 0 && dostupne.size() == 1
                ? Optional.of(dostupne.get(0))
                : dostupne.stream().filter(l -> l.getId().equalsIgnoreCase(hledany)
                        || l.getNazev().equalsIgnoreCase(hledany)).findFirst();
        if (cil.isEmpty()) {
            return "Kam chceš jít? Napiš prejit a název lokality: "
                    + dostupne.stream().map(Lokalita::getNazev).collect(Collectors.joining(", "));
        }
        Lokalita odkud = hrac.getLokalita();
        boolean vpred = hrac.prejdi(cil.get());
        String text = (vpred && !odkud.getTextPrechodu().isEmpty() ? odkud.getTextPrechodu() + "\n" : "")
                + "Přešel jsi do lokality " + cil.get().getNazev() + ". Jsi v sektoru " + sektor() + ".";
        if (!cil.get().getPopis().isEmpty()) {
            text += "\n" + cil.get().getPopis();
        }
        return text + "\n" + (cil.get() == domov ? navratDomu() : vstupDoSektoru());
    }

    /** Konec hry podle GDD: domů s jídlem z obchodu. */
    private String navratDomu() {
        if (!ma(TypPredmetu.POTRAVINY)) {
            return "Doma je lednice pořád prázdná. Bez jídla z obchodu to nepůjde.";
        }
        vyhra = true;
        konec = true;
        return "Vybaluješ potraviny a plníš lednici. Daniel se konečně nají!\n"
                + "*** VYHRÁL JSI – Danielovo Dobrodružství je u konce. ***";
    }

    /** Pevné setkání na konci lokality, jinak náhodné při první návštěvě sektoru. */
    private String vstupDoSektoru() {
        Lokalita lokalita = hrac.getLokalita();
        boolean poprve = navstivene.add(klic());
        if (hrac.jeNaKonci() && !lokalita.getPevnaSetkani().isEmpty() && pevnaHotova.add(lokalita.getId())) {
            List<Npc> skupina = lokalita.getPevnaSetkani().stream().map(id -> postavy.get(id).kopie())
                    .collect(Collectors.toList());
            return predstav(skupina) + "\n" + zahajSouboj(skupina);
        }
        if (!poprve || lokalita.getNpc().isEmpty() || !nahoda.sance(SANCE_SETKANI)) {
            return "Nenarazil jsi na nikoho.";
        }
        Npc postava = postavy.get(lokalita.getNpc().get(nahoda.cislo(lokalita.getNpc().size()))).kopie();
        if (!postava.jeNepratelske()) {
            zahajSetkani(postava);
            return predstav(List.of(postava));
        }
        List<Npc> skupina = nahoda.cislo(2) == 1 ? List.of(postava, postava.kopie()) : List.of(postava);
        return predstav(skupina) + "\n" + zahajSouboj(skupina);
    }

    private String predstav(List<Npc> skupina) {
        return "Narazil jsi na: " + skupina.stream().map(Npc::toString).collect(Collectors.joining(", ")) + "\n"
                + skupina.stream().map(n -> n.getJmeno() + ": „" + n.getDialog() + "“").distinct()
                .collect(Collectors.joining("\n"));
    }

    private boolean lzeProzkoumat() {
        return !hrac.getLokalita().getPredmety().isEmpty() && !prozkoumane.contains(klic());
    }

    /** Najde 0–2 druhy předmětů lokality, každý 1–2 kusy. */
    private String prozkoumat() {
        prozkoumane.add(klic());
        List<TypPredmetu> moznosti = hrac.getLokalita().getPredmety();
        Map<TypPredmetu, Integer> nalezy = new EnumMap<>(TypPredmetu.class);
        for (int i = nahoda.cislo(3); i > 0; i--) {
            nalezy.merge(moznosti.get(nahoda.cislo(moznosti.size())), nahoda.cislo(2) + 1, Integer::sum);
        }
        if (nalezy.isEmpty()) {
            return "Prohledal jsi celý sektor, ale nic jsi nenašel.";
        }
        nalezy.forEach(hrac.getInventar()::pridej);
        return "Našel jsi: " + nalezy.entrySet().stream()
                .map(e -> e.getValue() + "x " + e.getKey().getNazev())
                .collect(Collectors.joining(", "));
    }

    private String ulozit() {
        try {
            ulozeni.uloz(hrac);
            return "Hra byla uložena do souboru " + ulozeni.getSoubor() + ".";
        } catch (IOException e) {
            return "Hru se nepodařilo uložit: " + e.getMessage();
        }
    }

    private String nacist() {
        try {
            ulozeni.nacti(hrac, lokality);
            return "Hra byla načtena. Jsi v lokalitě " + hrac.getLokalita().getNazev() + ", sektor " + sektor() + ".";
        } catch (IOException | IllegalArgumentException e) {
            return "Hru se nepodařilo načíst: " + e.getMessage();
        }
    }

    private String napoveda() {
        return "Daniel potřebuje dojít do obchodu pro jídlo a dostat se zpátky domů.\n\n"
                + Arrays.stream(Menu.values())
                .map(m -> m.nadpis + ":\n" + prikazy.get(m).values().stream()
                        .map(p -> "  " + p.nazev() + " – " + p.popis())
                        .collect(Collectors.joining("\n")))
                .collect(Collectors.joining("\n\n"));
    }

    public Hrac getHrac() {
        return hrac;
    }

    public Menu getMenu() {
        return menu;
    }

    public Souboj getSouboj() {
        return souboj;
    }

    public Setkani getSetkani() {
        return setkani;
    }

    public boolean isKonec() {
        return konec;
    }

    public boolean isVyhra() {
        return vyhra;
    }
}
