package cz.vse.daniel.prikazy;

import cz.vse.daniel.logika.Hra;
import cz.vse.daniel.model.Hrac;
import cz.vse.daniel.model.Lokalita;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Podpříkaz akcí "prejit" – hráč přejde do jiné lokality.
 *
 * Přejít jde jen z posledního sektoru (cesta vpřed) nebo z prvního sektoru
 * (cesta zpět). Když vede cesta jen jedním směrem, stačí napsat "prejit".
 * Když je možností víc, hráč napíše cíl, např. "prejit les".
 */
public class PrikazPrejit implements Prikaz {

    private final Hra hra;

    public PrikazPrejit(Hra hra) {
        this.hra = hra;
    }

    @Override
    public String getNazev() {
        return "prejit";
    }

    @Override
    public String getPopis() {
        return "přejdeš do jiné lokality (jde jen z prvního nebo posledního sektoru)";
    }

    /** Příkaz se nabízí jen tam, odkud nějaká cesta do jiné lokality vede. */
    @Override
    public boolean jeDostupny() {
        return !hra.getHrac().getDostupneLokality().isEmpty();
    }

    @Override
    public String proved(String[] parametry) {
        Hrac hrac = hra.getHrac();
        List<Lokalita> dostupne = hrac.getDostupneLokality();

        if (dostupne.isEmpty()) {
            return "Odsud se do jiné lokality nedostaneš. Přejít jde jen z prvního nebo posledního sektoru.";
        }

        Lokalita cil;
        if (parametry.length == 0) {
            // Hráč nenapsal cíl – to jde jen tehdy, když je možnost jediná
            if (dostupne.size() > 1) {
                return "Kam chceš jít? Napiš prejit a název lokality: " + vypisNazvy(dostupne);
            }
            cil = dostupne.get(0);
        } else {
            // Cíl může mít víc slov (např. "hustý les"), proto parametry spojíme mezerou
            String hledany = String.join(" ", parametry);
            Optional<Lokalita> nalezena = dostupne.stream()
                    .filter(l -> l.getId().equalsIgnoreCase(hledany) || l.getNazev().equalsIgnoreCase(hledany))
                    .findFirst();
            if (nalezena.isEmpty()) {
                return "Do lokality '" + hledany + "' se odsud nedostaneš. Můžeš jít: " + vypisNazvy(dostupne);
            }
            cil = nalezena.get();
        }

        // Před přechodem si zapamatujeme, odkud hráč jde a jestli jde vpřed
        Lokalita odkud = hrac.getLokalita();
        boolean jdeVpred = hrac.jeNaKonciLokality() && odkud.getVychodyVpred().contains(cil);

        hrac.prejdiDo(cil);

        String vysledek = "Přešel jsi do lokality " + cil.getNazev() + ". Jsi v sektoru "
                + hrac.getSektor() + " z " + cil.getPocetSektoru() + ".";
        // Při cestě vpřed vypíšeme i text přechodu z dat (např. let na rogalu)
        if (jdeVpred && !odkud.getTextPrechodu().isEmpty()) {
            vysledek = odkud.getTextPrechodu() + "\n" + vysledek;
        }
        // Po příchodu hráči popíšeme, kde se ocitl
        if (!cil.getPopis().isEmpty()) {
            vysledek = vysledek + "\n" + cil.getPopis();
        }
        // I v novém sektoru nové lokality může na hráče někdo čekat
        return vysledek + "\n" + hra.getSpravceSetkani().vstupDoSektoru(hra);
    }

    /** Pomocná metoda – vrátí názvy lokalit oddělené čárkou. */
    private String vypisNazvy(List<Lokalita> lokality) {
        return lokality.stream()
                .map(Lokalita::getNazev)
                .collect(Collectors.joining(", "));
    }
}
