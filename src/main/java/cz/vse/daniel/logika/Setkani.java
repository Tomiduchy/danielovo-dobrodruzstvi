package cz.vse.daniel.logika;

import cz.vse.daniel.model.Hrac;
import cz.vse.daniel.model.Npc;
import cz.vse.daniel.model.Obchodnik;
import cz.vse.daniel.model.TypPredmetu;
import cz.vse.daniel.model.Zebrak;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/** Setkání s neutrální postavou – žebrání, obchod a krádež. */
public class Setkani {

    private final Hrac hrac;
    private final Npc postava;
    private final Nahoda nahoda;
    private TypPredmetu nabizi;
    private TypPredmetu chce;
    private boolean ukonceno;
    private boolean zacinaSouboj;

    public Setkani(Hrac hrac, Npc postava, Nahoda nahoda) {
        this.hrac = hrac;
        this.postava = postava;
        this.nahoda = nahoda;
        if (postava instanceof Obchodnik) {
            List<TypPredmetu> zbozi = new ArrayList<>(postava.getPredmety());
            nabizi = zbozi.remove(nahoda.cislo(zbozi.size()));
            chce = zbozi.get(nahoda.cislo(zbozi.size()));
        }
    }

    public String getUvod() {
        if (jeZebrak()) {
            return postava.getJmeno() + " žebrá o: " + postava.getPredmety().stream()
                    .map(TypPredmetu::getNazev).collect(Collectors.joining(" nebo ")) + ".";
        }
        return postava.getJmeno() + " nabízí 1x " + nabizi.getNazev() + " za 1x " + chce.getNazev() + ".";
    }

    public boolean jeZebrak() {
        return postava instanceof Zebrak;
    }

    /** Věci, o které žebrák stojí a hráč je má. */
    public List<TypPredmetu> coMuzeHracDat() {
        if (!jeZebrak()) {
            return List.of();
        }
        return postava.getPredmety().stream().filter(hrac.getInventar()::ma).collect(Collectors.toList());
    }

    public String dat(String[] parametry) {
        List<TypPredmetu> moznosti = coMuzeHracDat();
        String hledany = String.join(" ", parametry);
        Optional<TypPredmetu> dar = parametry.length == 0 && moznosti.size() == 1
                ? Optional.of(moznosti.get(0))
                : moznosti.stream().filter(p -> p.name().equalsIgnoreCase(hledany)
                        || p.getNazev().equalsIgnoreCase(hledany)).findFirst();
        if (dar.isEmpty()) {
            return "Co mu chceš dát? Napiš např. dat pivo.";
        }
        hrac.getInventar().odeber(dar.get());
        return konec(false, postava.getJmeno() + " si vezme " + dar.get().getNazev()
                + ": „Díky, kámo, to mi zachránilo den.“ Pak odejde.");
    }

    public String odmitnout() {
        if (nahoda.sance(50)) {
            return konec(true, postava.getJmeno() + " se rozzlobí: „Tak to si to vezmu sám!“ a vrhne se na tebe.");
        }
        return konec(false, postava.getJmeno() + " si něco zabručí a odejde.");
    }

    public boolean lzeObchodovat() {
        return chce != null && hrac.getInventar().ma(chce);
    }

    public String obchodovat() {
        if (!lzeObchodovat()) {
            return "Nemáš to, co obchodník chce, takže obchod nebude.";
        }
        hrac.getInventar().odeber(chce);
        hrac.getInventar().pridej(nabizi, 1);
        return konec(false, "Vyměnil jsi 1x " + chce.getNazev() + " za 1x " + nabizi.getNazev() + ". "
                + postava.getJmeno() + " spokojeně odchází.");
    }

    public String okrast() {
        if (nahoda.sance(((Obchodnik) postava).getSanceKradeze())) {
            hrac.getInventar().pridej(nabizi, 1);
            return konec(false, "Nenápadně jsi sebral 1x " + nabizi.getNazev() + " a zmizel dřív, než si toho "
                    + postava.getJmeno() + " všiml.");
        }
        return konec(true, postava.getJmeno() + " tě chytil při činu: „Zloději!“ Jde po tobě.");
    }

    public String odejit() {
        return konec(false, "Rozloučil ses a jdeš dál.");
    }

    private String konec(boolean utok, String text) {
        ukonceno = true;
        zacinaSouboj = utok;
        if (utok) {
            postava.rozzlob();
        }
        return text;
    }

    public boolean jeUkonceno() {
        return ukonceno;
    }

    public boolean zacinaSouboj() {
        return zacinaSouboj;
    }

    public Npc getPostava() {
        return postava;
    }

    public TypPredmetu getNabizi() {
        return nabizi;
    }

    public TypPredmetu getChce() {
        return chce;
    }
}
