package cz.vse.daniel.logika;

import cz.vse.daniel.model.Hrac;
import cz.vse.daniel.model.Nepritel;
import cz.vse.daniel.model.Npc;
import cz.vse.daniel.model.TypPredmetu;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/** Tahový souboj hráče s nepřáteli. */
public class Souboj {

    public static final int AKCNI_BODY = 3;
    private static final List<TypPredmetu> KORIST =
            List.of(TypPredmetu.PIVO, TypPredmetu.VRHACI_NUZ, TypPredmetu.TRUBKOVA_BOMBA);

    private final Hrac hrac;
    private final List<Npc> nepratele;
    private final Nahoda nahoda;
    private int akcniBody = AKCNI_BODY;
    private boolean vyhybaSe;
    private boolean koristRozdana;

    public Souboj(Hrac hrac, List<Npc> nepratele, Nahoda nahoda) {
        if (nepratele.isEmpty()) {
            throw new IllegalArgumentException("Souboj potřebuje aspoň jednoho nepřítele.");
        }
        this.hrac = hrac;
        this.nepratele = new ArrayList<>(nepratele);
        this.nahoda = nahoda;
        char znacka = 'A';
        for (Npc npc : this.nepratele) {
            npc.setZnacka(String.valueOf(znacka++));
            npc.setVzdalenost(nahoda.cislo(4) + 1); // náhodná vzdálenost 1–4
        }
    }

    public List<Npc> getZivi() {
        return nepratele.stream().filter(Npc::jeZiva).collect(Collectors.toList());
    }

    public boolean jeVyhrany() {
        return getZivi().isEmpty();
    }

    public boolean jeProhrany() {
        return hrac.getZdravi() == 0;
    }

    public int getAkcniBody() {
        return akcniBody;
    }

    public String getPrehled() {
        return getZivi().stream()
                .map(n -> n.getZnacka() + ") " + n.getJmeno() + " – zdraví " + n.getZdravi() + "/"
                        + n.getMaxZdravi() + ", vzdálenost " + n.getVzdalenost())
                .collect(Collectors.joining("\n"));
    }

    /** Cíl podle značky, u jediného nepřítele není značka potřeba. */
    public Optional<Npc> najdiCil(String[] parametry) {
        List<Npc> zivi = getZivi();
        if (parametry.length == 0) {
            return zivi.size() == 1 ? Optional.of(zivi.get(0)) : Optional.empty();
        }
        return zivi.stream().filter(n -> n.getZnacka().equalsIgnoreCase(parametry[0])).findFirst();
    }

    public String uderit(Npc cil) {
        if (!utrat(2)) {
            return malo(2);
        }
        int zraneni = cil.getVzdalenost() <= 1 ? 4 : 1;
        cil.zran(zraneni);
        return poAkci("Sekl jsi kukri: " + cil.getJmeno() + " ztratil " + zraneni + " zdraví"
                + (zraneni == 1 ? " (na dálku je kukri málo účinná)" : "") + "." + pad(cil));
    }

    public String vrhnout(Npc cil) {
        if (!hrac.getInventar().ma(TypPredmetu.VRHACI_NUZ)) {
            return "Nemáš žádný vrhací nůž.";
        }
        if (!utrat(1)) {
            return malo(1);
        }
        hrac.getInventar().odeber(TypPredmetu.VRHACI_NUZ);
        cil.zran(3);
        return poAkci("Hodil jsi vrhací nůž: " + cil.getJmeno() + " ztratil 3 zdraví." + pad(cil));
    }

    public String bum() {
        if (!hrac.getInventar().ma(TypPredmetu.TRUBKOVA_BOMBA)) {
            return "Nemáš žádnou trubkovou bombu.";
        }
        if (!utrat(2)) {
            return malo(2);
        }
        hrac.getInventar().odeber(TypPredmetu.TRUBKOVA_BOMBA);
        List<Npc> zasazeni = getZivi();
        zasazeni.forEach(n -> n.zran(3));
        return poAkci("BUM! Trubková bomba zasáhla: "
                + zasazeni.stream().map(Npc::getJmeno).collect(Collectors.joining(", ")) + " (každý −3)."
                + zasazeni.stream().map(this::pad).collect(Collectors.joining()));
    }

    public String posilit() {
        if (!hrac.getInventar().odeber(TypPredmetu.LYSOHLAVKY)) {
            return "Nemáš žádné lysohlávky.";
        }
        akcniBody += 2;
        return "Snědl jsi lysohlávky. Teď máš " + textBodu(akcniBody) + ".";
    }

    public String vyhnout() {
        if (!utrat(1)) {
            return malo(1);
        }
        vyhybaSe = true;
        return "Připravuješ se uhnout.\n" + tahNepratel();
    }

    public String ukoncitTah() {
        return "Ukončil jsi tah.\n" + tahNepratel();
    }

    private boolean utrat(int cena) {
        if (akcniBody < cena) {
            return false;
        }
        akcniBody -= cena;
        return true;
    }

    private String poAkci(String text) {
        if (jeVyhrany()) {
            return text + "\n" + vyhra();
        }
        return akcniBody == 0 ? text + "\n" + tahNepratel() : text;
    }

    /** V dosahu nepřítel útočí, jinak se přiblíží. */
    private String tahNepratel() {
        List<String> zpravy = new ArrayList<>();
        for (Npc npc : getZivi()) {
            if (npc.getVzdalenost() > npc.getDosah()) {
                npc.setVzdalenost(npc.getVzdalenost() - 1);
                zpravy.add(npc.getJmeno() + " se přiblížil na vzdálenost " + npc.getVzdalenost() + ".");
            } else if (vyhybaSe && nahoda.sance(50)) {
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
        }
        akcniBody = AKCNI_BODY;
        vyhybaSe = false;
        zpravy.add("Jsi na tahu, máš " + textBodu(akcniBody) + ".");
        return "Tah nepřátel:\n" + String.join("\n", zpravy);
    }

    /** Pevná kořist nepřítele padne vždy, náhodná s 50% šancí. */
    private String vyhra() {
        if (koristRozdana) {
            return "";
        }
        koristRozdana = true;
        List<TypPredmetu> korist = new ArrayList<>();
        for (Npc npc : nepratele) {
            if (npc instanceof Nepritel) {
                korist.addAll(npc.getPredmety());
            }
            if (nahoda.sance(50)) {
                korist.add(KORIST.get(nahoda.cislo(KORIST.size())));
            }
        }
        korist.forEach(p -> hrac.getInventar().pridej(p, 1));
        return "Vyhrál jsi souboj! " + (korist.isEmpty() ? "Kořist žádná." : "Kořist: "
                + korist.stream().map(TypPredmetu::getNazev).collect(Collectors.joining(", ")) + ".");
    }

    private String pad(Npc npc) {
        return npc.jeZiva() ? "" : " " + npc.getJmeno() + " padl!";
    }

    private String malo(int cena) {
        return "Na to potřebuješ " + textBodu(cena) + ", máš jen " + akcniBody + ".";
    }

    static String textBodu(int pocet) {
        if (pocet == 1) {
            return "1 akční bod";
        }
        return pocet + (pocet <= 4 ? " akční body" : " akčních bodů");
    }
}
