package cz.vse.daniel.prikazy;

import cz.vse.daniel.logika.Hra;
import cz.vse.daniel.model.TypPredmetu;
import cz.vse.daniel.model.npc.Npc;

import java.util.Optional;

/**
 * Bojový příkaz "vrhnout" – hodíš vrhací nůž na nepřítele (1 akční bod, spotřebuje nůž).
 */
public class PrikazVrhnout implements Prikaz {

    private final Hra hra;

    public PrikazVrhnout(Hra hra) {
        this.hra = hra;
    }

    @Override
    public String getNazev() {
        return "vrhnout";
    }

    @Override
    public String getPopis() {
        return "hodíš vrhací nůž na nepřítele (1 akční bod, spotřebuje nůž)";
    }

    /** Nabízí se jen tehdy, když má hráč vrhací nůž. */
    @Override
    public boolean jeDostupny() {
        return hra.getHrac().getInventar().obsahuje(TypPredmetu.VRHACI_NUZ);
    }

    @Override
    public String proved(String[] parametry) {
        // Najdeme cíl podle značky (A, B, ...); s jediným nepřítelem stačí napsat jen příkaz
        Optional<Npc> cil = hra.getSouboj().najdiCil(parametry);
        if (cil.isEmpty()) {
            return "Na koho? Napiš značku nepřítele, např. vrhnout A.";
        }
        return hra.getSouboj().vrhnout(cil.get());
    }
}
