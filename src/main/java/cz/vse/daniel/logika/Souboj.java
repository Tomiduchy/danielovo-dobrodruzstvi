package cz.vse.daniel.logika;

import cz.vse.daniel.model.Hrac;
import cz.vse.daniel.model.TypPredmetu;
import cz.vse.daniel.model.npc.Npc;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Jeden tahový souboj podle kapitoly 6 v GDD.
 *
 * <ul>
 *     <li>Na začátku dostane každé NPC náhodnou vzdálenost od hráče a značku (A, B, ...).</li>
 *     <li>Hráč má v každém tahu akční body (AP) a utrácí je za útoky a úhyb.
 *         Léčení pivem a posílení lysohlávkami AP nestojí.</li>
 *     <li>Když hráči dojdou AP (nebo tah ukončí sám), hrají nepřátelé: kdo je v dosahu,
 *         zaútočí, kdo není, přiblíží se o jedno pole.</li>
 *     <li>Souboj končí, když padnou všichni nepřátelé (výhra), nebo hráč (konec hry).</li>
 * </ul>
 *
 * Třída nic nevypisuje, každá akce vrací text pro hráče – stejně jako {@link Hra}.
 */
public class Souboj {

    public static final int AKCNI_BODY_ZA_TAH = 3;
    public static final int CENA_UDERU = 2;
    public static final int CENA_VRHU = 1;
    public static final int CENA_BOMBY = 2;
    public static final int CENA_VYHNUTI = 1;

    public static final int ZRANENI_KUKRI_ZBLIZKA = 4;
    /** GDD: kukri je na vzdálenost méně efektivní. */
    public static final int ZRANENI_KUKRI_NA_DALKU = 1;
    public static final int ZRANENI_NOZE = 3;
    public static final int ZRANENI_BOMBY = 3;
    public static final int AKCNI_BODY_Z_LYSOHLAVEK = 2;

    /** GDD: hráč má 50% šanci vyhnout se útokům. */
    public static final int SANCE_VYHNUTI = 50;
    public static final int SANCE_KORISTI = 50;
    public static final int MAX_POCATECNI_VZDALENOST = 4;

    /** Co může padnout jako kořist z poraženého NPC (GDD: pivo, vrhací nože, trubkové bomby). */
    private static final List<TypPredmetu> MOZNA_KORIST =
            List.of(TypPredmetu.PIVO, TypPredmetu.VRHACI_NUZ, TypPredmetu.TRUBKOVA_BOMBA);

    private final Hrac hrac;
    private final List<Npc> nepratele;
    private final Nahoda nahoda;

    private int akcniBody = AKCNI_BODY_ZA_TAH;

    /** true, když hráč použil "vyhnout" – platí jen pro nejbližší tah nepřátel. */
    private boolean vyhybaSe = false;

    /** Hlídá, aby se výhra (a kořist) vyhodnotila jen jednou. */
    private boolean koristRozdana = false;

    /**
     * Připraví souboj: nepřátelům přidělí značky A, B, C ... a náhodnou vzdálenost 1–4.
     *
     * @param hrac      hráč
     * @param nepratele postavy, se kterými hráč bojuje (alespoň jedna)
     * @param nahoda    zdroj náhody
     */
    public Souboj(Hrac hrac, List<Npc> nepratele, Nahoda nahoda) {
        if (nepratele == null || nepratele.isEmpty()) {
            throw new IllegalArgumentException("Souboj potřebuje alespoň jednoho nepřítele.");
        }
        this.hrac = hrac;
        this.nepratele = new ArrayList<>(nepratele);
        this.nahoda = nahoda;

        char znacka = 'A';
        for (Npc npc : this.nepratele) {
            npc.setZnacka(String.valueOf(znacka));
            npc.setVzdalenost(nahoda.cislo(MAX_POCATECNI_VZDALENOST) + 1);
            znacka++;
        }
    }

    // ------------------------------------------------------------------ stav souboje

    /** @return nepřátelé, kteří ještě žijí (stream + filter) */
    public List<Npc> getZiviNepratele() {
        return nepratele.stream()
                .filter(Npc::jeZiva)
                .collect(Collectors.toList());
    }

    public boolean jeVyhrany() {
        return getZiviNepratele().isEmpty();
    }

    public boolean jeProhrany() {
        return hrac.getZdravi() == 0;
    }

    public int getAkcniBody() {
        return akcniBody;
    }

    /**
     * @return přehled nepřátel, např. "A) Voják – zdraví 14/14, vzdálenost 2"
     */
    public String getPrehled() {
        return getZiviNepratele().stream()
                .map(npc -> npc.getZnacka() + ") " + npc.getJmeno() + " – zdraví " + npc.getZdravi()
                        + "/" + npc.getMaxZdravi() + ", vzdálenost " + npc.getVzdalenost())
                .collect(Collectors.joining("\n"));
    }

    /**
     * Najde cíl útoku podle značky, kterou hráč napsal ("uderit B").
     * Když hráč značku nenapíše a nepřítel je jen jeden, vybere se on.
     */
    public Optional<Npc> najdiCil(String[] parametry) {
        List<Npc> zivi = getZiviNepratele();
        if (parametry.length == 0) {
            return zivi.size() == 1 ? Optional.of(zivi.get(0)) : Optional.empty();
        }
        return zivi.stream()
                .filter(npc -> npc.getZnacka().equalsIgnoreCase(parametry[0]))
                .findFirst();
    }

    // ------------------------------------------------------------------ akce hráče

    /** Úder kukri: zblízka 4 zranění, na dálku jen 1. Stojí 2 AP. */
    public String uderit(Npc cil) {
        if (!utrat(CENA_UDERU)) {
            return nedostatekBodu(CENA_UDERU);
        }
        int zraneni = cil.getVzdalenost() <= 1 ? ZRANENI_KUKRI_ZBLIZKA : ZRANENI_KUKRI_NA_DALKU;
        cil.utrpZraneni(zraneni);
        String text = "Sekl jsi kukri: " + cil.getJmeno() + " ztratil " + zraneni + " zdraví"
                + (zraneni == ZRANENI_KUKRI_NA_DALKU ? " (na dálku je kukri málo účinná)" : "") + "."
                + zpravaOPadu(cil);
        return poAkci(text);
    }

    /** Hod vrhacím nožem: 3 zranění na jakoukoli vzdálenost, spotřebuje nůž. Stojí 1 AP. */
    public String vrhnout(Npc cil) {
        if (!hrac.getInventar().obsahuje(TypPredmetu.VRHACI_NUZ)) {
            return "Nemáš žádný vrhací nůž.";
        }
        if (!utrat(CENA_VRHU)) {
            return nedostatekBodu(CENA_VRHU);
        }
        hrac.getInventar().odeber(TypPredmetu.VRHACI_NUZ);
        cil.utrpZraneni(ZRANENI_NOZE);
        return poAkci("Hodil jsi vrhací nůž: " + cil.getJmeno() + " ztratil " + ZRANENI_NOZE + " zdraví."
                + zpravaOPadu(cil));
    }

    /** Trubková bomba: zraní všechny nepřátele, spotřebuje bombu. Stojí 2 AP. */
    public String bum() {
        if (!hrac.getInventar().obsahuje(TypPredmetu.TRUBKOVA_BOMBA)) {
            return "Nemáš žádnou trubkovou bombu.";
        }
        if (!utrat(CENA_BOMBY)) {
            return nedostatekBodu(CENA_BOMBY);
        }
        hrac.getInventar().odeber(TypPredmetu.TRUBKOVA_BOMBA);
        List<Npc> zasazeni = getZiviNepratele();
        zasazeni.forEach(npc -> npc.utrpZraneni(ZRANENI_BOMBY));
        String jmena = zasazeni.stream().map(Npc::getJmeno).collect(Collectors.joining(", "));
        String pady = zasazeni.stream().map(this::zpravaOPadu).collect(Collectors.joining());
        return poAkci("BUM! Trubková bomba zasáhla: " + jmena + " (každý −" + ZRANENI_BOMBY + ")." + pady);
    }

    /** Vypije pivo a vyléčí se. Nestojí akční body. */
    public String vylecit() {
        if (hrac.maPlneZdravi()) {
            return "Už máš plné zdraví.";
        }
        if (!hrac.getInventar().odeber(TypPredmetu.PIVO)) {
            return "Nemáš žádné pivo.";
        }
        hrac.vylec(Hrac.LECENI_PIVEM);
        return "Vypil jsi pivo. Zdraví: " + hrac.getZdravi() + "/" + Hrac.MAX_ZDRAVI;
    }

    /** Sní lysohlávky a získá akční body navíc. Nestojí akční body. */
    public String posilit() {
        if (!hrac.getInventar().odeber(TypPredmetu.LYSOHLAVKY)) {
            return "Nemáš žádné lysohlávky.";
        }
        akcniBody += AKCNI_BODY_Z_LYSOHLAVEK;
        return "Snědl jsi lysohlávky. Teď máš " + textBodu(akcniBody) + ".";
    }

    /** Připraví se k úhybu (50 % na každý útok) a ukončí tah. Stojí 1 AP. */
    public String vyhnout() {
        if (!utrat(CENA_VYHNUTI)) {
            return nedostatekBodu(CENA_VYHNUTI);
        }
        vyhybaSe = true;
        return "Připravuješ se uhnout.\n" + tahNepratel();
    }

    /** Hráč sám ukončí tah. */
    public String ukoncitTah() {
        return "Ukončil jsi tah.\n" + tahNepratel();
    }

    // ------------------------------------------------------------------ vnitřní logika

    /** Zkusí utratit akční body. @return false, když jich hráč nemá dost */
    private boolean utrat(int cena) {
        if (akcniBody < cena) {
            return false;
        }
        akcniBody -= cena;
        return true;
    }

    /**
     * Po každé akci hráče: když padli všichni nepřátelé, je výhra;
     * když hráči došly akční body, hrají nepřátelé.
     */
    private String poAkci(String text) {
        if (jeVyhrany()) {
            return text + "\n" + vyhra();
        }
        if (akcniBody == 0) {
            return text + "\n" + tahNepratel();
        }
        return text;
    }

    /** Tah všech živých nepřátel: útok, když jsou v dosahu, jinak přiblížení. */
    private String tahNepratel() {
        List<String> zpravy = new ArrayList<>();
        for (Npc npc : getZiviNepratele()) {
            if (npc.getVzdalenost() <= npc.getDosah()) {
                if (vyhybaSe && nahoda.sance(SANCE_VYHNUTI)) {
                    zpravy.add(npc.getJmeno() + " útočí, ale uhnul jsi.");
                } else {
                    hrac.setZdravi(hrac.getZdravi() - npc.getUtok());
                    zpravy.add(npc.getJmeno() + " tě zasáhl za " + npc.getUtok() + ". Zdraví: "
                            + hrac.getZdravi() + "/" + Hrac.MAX_ZDRAVI);
                }
                if (jeProhrany()) {
                    zpravy.add("Daniel padl. Konec hry.");
                    return "Tah nepřátel:\n" + String.join("\n", zpravy);
                }
            } else {
                npc.setVzdalenost(npc.getVzdalenost() - 1);
                zpravy.add(npc.getJmeno() + " se přiblížil na vzdálenost " + npc.getVzdalenost() + ".");
            }
        }
        // Nový tah hráče
        akcniBody = AKCNI_BODY_ZA_TAH;
        vyhybaSe = false;
        zpravy.add("Jsi na tahu, máš " + textBodu(akcniBody) + ".");
        return "Tah nepřátel:\n" + String.join("\n", zpravy);
    }

    /** Vyhodnotí výhru a rozdá kořist (z každého poraženého NPC může něco padnout). */
    private String vyhra() {
        if (koristRozdana) {
            return "";
        }
        koristRozdana = true;
        List<String> korist = new ArrayList<>();
        for (int i = 0; i < nepratele.size(); i++) {
            if (nahoda.sance(SANCE_KORISTI)) {
                TypPredmetu predmet = MOZNA_KORIST.get(nahoda.cislo(MOZNA_KORIST.size()));
                hrac.getInventar().pridej(predmet, 1);
                korist.add(predmet.getNazev());
            }
        }
        return "Vyhrál jsi souboj! " + (korist.isEmpty()
                ? "Kořist žádná."
                : "Kořist: " + String.join(", ", korist) + ".");
    }

    private String zpravaOPadu(Npc npc) {
        return npc.jeZiva() ? "" : " " + npc.getJmeno() + " padl!";
    }

    private String nedostatekBodu(int cena) {
        return "Na to potřebuješ " + textBodu(cena) + ", máš jen " + akcniBody + ".";
    }

    /** Správný tvar slova: 1 akční bod, 2–4 akční body, 5 a víc akčních bodů. */
    static String textBodu(int pocet) {
        if (pocet == 1) {
            return "1 akční bod";
        }
        if (pocet >= 2 && pocet <= 4) {
            return pocet + " akční body";
        }
        return pocet + " akčních bodů";
    }
}
