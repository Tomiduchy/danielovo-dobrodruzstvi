package cz.vse.daniel.logika;

import cz.vse.daniel.data.SpravceUlozeni;
import cz.vse.daniel.model.Hrac;
import cz.vse.daniel.model.Mapa;
import cz.vse.daniel.model.npc.KatalogNpc;
import cz.vse.daniel.model.npc.Npc;
import cz.vse.daniel.prikazy.Prikaz;
import cz.vse.daniel.prikazy.PrikazAkce;
import cz.vse.daniel.prikazy.PrikazBum;
import cz.vse.daniel.prikazy.PrikazInventar;
import cz.vse.daniel.prikazy.PrikazJitDal;
import cz.vse.daniel.prikazy.PrikazJitZpet;
import cz.vse.daniel.prikazy.PrikazKonec;
import cz.vse.daniel.prikazy.PrikazLeceni;
import cz.vse.daniel.prikazy.PrikazNacist;
import cz.vse.daniel.prikazy.PrikazNapoveda;
import cz.vse.daniel.prikazy.PrikazPosilit;
import cz.vse.daniel.prikazy.PrikazProzkoumat;
import cz.vse.daniel.prikazy.PrikazPrejit;
import cz.vse.daniel.prikazy.PrikazStatus;
import cz.vse.daniel.prikazy.PrikazTah;
import cz.vse.daniel.prikazy.PrikazUderit;
import cz.vse.daniel.prikazy.PrikazUlozit;
import cz.vse.daniel.prikazy.PrikazVratit;
import cz.vse.daniel.prikazy.PrikazVrhnout;
import cz.vse.daniel.prikazy.PrikazVyhnout;
import cz.vse.daniel.prikazy.PrikazVylecit;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Hlavní třída herní logiky. Drží stav hry (mapa, hráč, aktuální nabídka)
 * a zpracovává příkazy, které hráč napíše.
 *
 * Hra sama nic nečte z klávesnice ani nevypisuje – dostane text příkazu
 * a vrátí text odpovědi. Díky tomu jde celou hru snadno testovat JUnit testy
 * a čtení/výpis řeší jen třída Main.
 */
public final class Hra {

    private final Mapa mapa;
    private final Hrac hrac;

    /** Stará se o uložení a načtení rozehrané hry. */
    private final SpravceUlozeni spravceUlozeni;

    /** Zdroj náhody (v testech se dá nahradit předvídatelnou verzí). */
    private final Nahoda nahoda;

    /** Právě probíhající souboj, nebo null, když hráč nebojuje. */
    private Souboj souboj;

    /** Katalog všech postav ve hře. */
    private final KatalogNpc katalog;

    /** Setkání s postavami a průzkum sektorů. */
    private final SpravceSetkani spravceSetkani;

    /** Nabídka, ve které se hráč právě nachází. */
    private Menu menu = Menu.HLAVNI;

    /** Nastaví se na true, když hráč hru ukončí. */
    private boolean konec = false;

    /**
     * Příkazy rozdělené podle nabídek: pro každou nabídku mapa "název příkazu -&gt; příkaz".
     * LinkedHashMap zachová pořadí registrace, takže nabídka se vypisuje vždy stejně.
     */
    private final Map<Menu, Map<String, Prikaz>> prikazy = new EnumMap<>(Menu.class);

    /**
     * Vytvoří novou hru, která ukládá do výchozího souboru a používá skutečnou náhodu.
     * Hráč začíná ve startovní lokalitě mapy.
     *
     * @param mapa    mapa herního světa
     * @param katalog katalog postav
     */
    public Hra(Mapa mapa, KatalogNpc katalog) {
        this(mapa, katalog, new SpravceUlozeni(), new NahodaJava());
    }

    /**
     * Vytvoří novou hru se zadaným správcem ukládání a zdrojem náhody
     * (testy tak mohou ukládat do dočasné složky a mít předvídatelnou náhodu).
     *
     * @param mapa           mapa herního světa
     * @param katalog        katalog postav
     * @param spravceUlozeni správce ukládání hry
     * @param nahoda         zdroj náhody
     */
    public Hra(Mapa mapa, KatalogNpc katalog, SpravceUlozeni spravceUlozeni, Nahoda nahoda) {
        this.mapa = mapa;
        this.katalog = katalog;
        this.spravceUlozeni = spravceUlozeni;
        this.nahoda = nahoda;
        this.spravceSetkani = new SpravceSetkani(katalog, nahoda);
        this.hrac = new Hrac(mapa.getStartovniLokalita());
        registrujPrikazy();
    }

    /**
     * Zaregistruje všechny příkazy do nabídek, ve kterých je jde použít.
     */
    private void registrujPrikazy() {
        // Pro každou nabídku připravíme prázdnou mapu příkazů
        for (Menu m : Menu.values()) {
            prikazy.put(m, new LinkedHashMap<>());
        }

        PrikazVratit vratit = new PrikazVratit(this);

        // Hlavní nabídka
        pridejPrikaz(Menu.HLAVNI, new PrikazStatus(this));
        pridejPrikaz(Menu.HLAVNI, new PrikazInventar(this));
        pridejPrikaz(Menu.HLAVNI, new PrikazAkce(this));
        pridejPrikaz(Menu.HLAVNI, new PrikazUlozit(this));
        pridejPrikaz(Menu.HLAVNI, new PrikazNacist(this));
        pridejPrikaz(Menu.HLAVNI, new PrikazNapoveda(this));
        PrikazKonec konecHry = new PrikazKonec(this);
        pridejPrikaz(Menu.HLAVNI, konecHry);

        // Nabídka akcí
        pridejPrikaz(Menu.AKCE, new PrikazJitDal(this));
        pridejPrikaz(Menu.AKCE, new PrikazJitZpet(this));
        pridejPrikaz(Menu.AKCE, new PrikazProzkoumat(this));
        pridejPrikaz(Menu.AKCE, new PrikazPrejit(this));
        pridejPrikaz(Menu.AKCE, vratit);

        // Nabídka inventáře
        pridejPrikaz(Menu.INVENTAR, new PrikazLeceni(this));
        pridejPrikaz(Menu.INVENTAR, vratit);

        // Souboj – příkazy podle kapitoly 9 v GDD
        pridejPrikaz(Menu.SOUBOJ, new PrikazUderit(this));
        pridejPrikaz(Menu.SOUBOJ, new PrikazVrhnout(this));
        pridejPrikaz(Menu.SOUBOJ, new PrikazBum(this));
        pridejPrikaz(Menu.SOUBOJ, new PrikazVylecit(this));
        pridejPrikaz(Menu.SOUBOJ, new PrikazPosilit(this));
        pridejPrikaz(Menu.SOUBOJ, new PrikazVyhnout(this));
        pridejPrikaz(Menu.SOUBOJ, new PrikazTah(this));
        pridejPrikaz(Menu.SOUBOJ, konecHry);   // hru jde ukončit i uprostřed souboje
    }

    private void pridejPrikaz(Menu nabidka, Prikaz prikaz) {
        prikazy.get(nabidka).put(prikaz.getNazev(), prikaz);
    }

    /**
     * @return úvodní text, který se vypíše po spuštění hry
     */
    public String getUvod() {
        return "=== Danielovo Dobrodružství ===\n\n"
                + "Probudíš se a abys zahnal hlad, skočíš pro jídlo do lednice.\n"
                + "Zjistíš, že lednice je kompletně prázdná, tudíž popadneš svoji nabroušenou kukri\n"
                + "a vydáš se do obchodu jídlo nakrást.\n\n"
                + (spravceUlozeni.existujeUlozenaHra()
                    ? "Máš uloženou rozehranou hru – načteš ji příkazem nacist.\n\n"
                    : "")
                + getNabidka();
    }

    /**
     * Zpracuje jeden řádek, který hráč napsal.
     *
     * @param vstup text od hráče, např. "status" nebo "prejit les"
     * @return odpověď hry, za kterou je vždy připsaná aktuální nabídka
     */
    public String zpracujPrikaz(String vstup) {
        if (vstup == null || vstup.isBlank()) {
            return "Nezadal jsi žádný příkaz.\n" + getNabidka();
        }

        // Rozdělíme vstup na slova: první slovo je název příkazu, zbytek jsou parametry
        String[] slova = vstup.trim().toLowerCase(Locale.ROOT).split("\\s+");
        String nazev = slova[0];
        String[] parametry = Arrays.copyOfRange(slova, 1, slova.length);

        Prikaz prikaz = prikazy.get(menu).get(nazev);
        if (prikaz == null) {
            return "Tomuhle příkazu nerozumím. Seznam všech příkazů vypíše příkaz napoveda "
                    + "(v hlavní nabídce).\n" + getNabidka();
        }
        if (!prikaz.jeDostupny()) {
            return "Tohle teď udělat nemůžeš.\n" + getNabidka();
        }

        Menu menuPredPrikazem = menu;
        String vysledek = prikaz.proved(parametry);

        // Po provedení příkazu z podnabídky se hráč vrací do hlavní nabídky
        // (stejně jako v ukázce v GDD) – pokud ho příkaz sám nepřepnul jinam.
        // Souboj je výjimka: v něm hráč zůstává, dokud neskončí.
        if (menu == menuPredPrikazem && menu != Menu.HLAVNI && menu != Menu.SOUBOJ) {
            menu = Menu.HLAVNI;
        }

        // Vyhodnocení souboje: prohra ukončí hru, výhra vrátí hráče do hlavní nabídky
        if (souboj != null) {
            if (souboj.jeProhrany()) {
                souboj = null;
                konec = true;
            } else if (souboj.jeVyhrany()) {
                souboj = null;
                menu = Menu.HLAVNI;
            }
        }

        if (konec) {
            return vysledek;
        }
        return vysledek.isEmpty() ? getNabidka() : vysledek + "\n" + getNabidka();
    }

    /**
     * Vrátí text aktuální nabídky, např. "Zvol akci: jit_dal, vratit".
     *
     * Pomocí Stream API projdeme příkazy aktuální nabídky, necháme jen ty,
     * které jdou právě použít (filter), vezmeme jejich názvy (map)
     * a spojíme je čárkou (Collectors.joining).
     */
    public String getNabidka() {
        String nazvy = prikazy.get(menu).values().stream()
                .filter(Prikaz::jeDostupny)
                .map(Prikaz::getNazev)
                .collect(Collectors.joining(", "));
        if (menu == Menu.SOUBOJ && souboj != null) {
            // V souboji ukážeme i přehled nepřátel a počet akčních bodů
            return souboj.getPrehled() + "\n" + menu.getVyzva() + " (akční body: "
                    + souboj.getAkcniBody() + "): " + nazvy;
        }
        return menu.getVyzva() + ": " + nazvy;
    }

    /**
     * Zahájí souboj se zadanými postavami a přepne hráče do bojové nabídky.
     *
     * @param nepratele postavy, se kterými se bojuje
     * @return text, který se vypíše hráči
     */
    public String zahajSouboj(List<Npc> nepratele) {
        souboj = new Souboj(hrac, nepratele, nahoda);
        menu = Menu.SOUBOJ;
        return "Začíná souboj!";
    }

    /** @return právě probíhající souboj, nebo null */
    public Souboj getSouboj() {
        return souboj;
    }

    public Nahoda getNahoda() {
        return nahoda;
    }

    public KatalogNpc getKatalog() {
        return katalog;
    }

    public SpravceSetkani getSpravceSetkani() {
        return spravceSetkani;
    }

    /**
     * @param nabidka nabídka, jejíž příkazy chceme
     * @return všechny příkazy dané nabídky (jen pro čtení) – používá je nápověda
     */
    public Collection<Prikaz> getPrikazy(Menu nabidka) {
        return Collections.unmodifiableCollection(prikazy.get(nabidka).values());
    }

    public Mapa getMapa() {
        return mapa;
    }

    public Hrac getHrac() {
        return hrac;
    }

    public SpravceUlozeni getSpravceUlozeni() {
        return spravceUlozeni;
    }

    public Menu getMenu() {
        return menu;
    }

    /** Přepne hráče do jiné nabídky (používají příkazy akce, inventar, vratit). */
    public void setMenu(Menu menu) {
        this.menu = menu;
    }

    /** Ukončí hru. */
    public void ukonci() {
        konec = true;
    }

    public boolean isKonec() {
        return konec;
    }
}
