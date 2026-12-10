package cz.vse.daniel.prikazy;

import cz.vse.daniel.logika.Hra;
import cz.vse.daniel.logika.Menu;

import java.util.Arrays;
import java.util.stream.Collectors;

/**
 * Příkaz "napoveda" – vypíše všechny příkazy hry rozdělené podle nabídek i s popisem.
 */
public class PrikazNapoveda implements Prikaz {

    private final Hra hra;

    public PrikazNapoveda(Hra hra) {
        this.hra = hra;
    }

    @Override
    public String getNazev() {
        return "napoveda";
    }

    @Override
    public String getPopis() {
        return "vypíše seznam všech příkazů";
    }

    @Override
    public String proved(String[] parametry) {
        // Pro každou nabídku vytvoříme blok textu a bloky spojíme prázdným řádkem
        String bloky = Arrays.stream(Menu.values())
                .map(this::popisNabidky)
                .collect(Collectors.joining("\n\n"));
        return "Daniel potřebuje dojít do obchodu pro jídlo a dostat se zpátky domů.\n\n" + bloky;
    }

    /**
     * Vytvoří text jedné nabídky, např.:
     * <pre>
     * Po příkazu akce:
     *   jit_dal – postoupíš o jeden sektor dál
     *   ...
     * </pre>
     */
    private String popisNabidky(Menu nabidka) {
        String radky = hra.getPrikazy(nabidka).stream()
                .map(prikaz -> "  " + prikaz.getNazev() + " – " + prikaz.getPopis())
                .collect(Collectors.joining("\n"));
        return nabidka.getNadpis() + ":\n" + radky;
    }
}
