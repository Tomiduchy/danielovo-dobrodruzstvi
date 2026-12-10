package cz.vse.daniel.prikazy;

import cz.vse.daniel.logika.Hra;
import cz.vse.daniel.model.npc.Npc;

import java.util.Optional;

/**
 * Bojový příkaz "uderit" – udeříš nepřítele kukri (2 akční body, na dálku slabě).
 */
public class PrikazUderit implements Prikaz {

    private final Hra hra;

    public PrikazUderit(Hra hra) {
        this.hra = hra;
    }

    @Override
    public String getNazev() {
        return "uderit";
    }

    @Override
    public String getPopis() {
        return "udeříš nepřítele kukri (2 akční body, na dálku slabě)";
    }

    @Override
    public String proved(String[] parametry) {
        // Najdeme cíl podle značky (A, B, ...); s jediným nepřítelem stačí napsat jen příkaz
        Optional<Npc> cil = hra.getSouboj().najdiCil(parametry);
        if (cil.isEmpty()) {
            return "Na koho? Napiš značku nepřítele, např. uderit A.";
        }
        return hra.getSouboj().uderit(cil.get());
    }
}
