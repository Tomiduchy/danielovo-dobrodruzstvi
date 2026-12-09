package cz.vse.daniel.prikazy;

/**
 * Rozhraní (interface) pro všechny příkazy, které může hráč zadat.
 *
 * Každý příkaz je samostatná třída, která toto rozhraní implementuje
 * (návrhový vzor Command). Hra pak nemusí znát jednotlivé příkazy –
 * jen najde příkaz podle názvu a zavolá {@link #proved(String[])}.
 * Nový příkaz se přidá tak, že se napíše nová třída a zaregistruje se ve hře,
 * zbytek kódu se měnit nemusí (rozšiřitelnost).
 */
public interface Prikaz {

    /**
     * @return název, kterým hráč příkaz vyvolá (např. "status")
     */
    String getNazev();

    /**
     * @return krátký popis příkazu pro nápovědu (např. "vypíše tvé zdraví, lokalitu a sektor")
     */
    String getPopis();

    /**
     * Provede příkaz.
     *
     * @param parametry další slova, která hráč napsal za názvem příkazu (může být prázdné pole)
     * @return text, který se vypíše hráči
     */
    String proved(String[] parametry);

    /**
     * Říká, jestli jde příkaz v aktuální situaci použít. Nedostupné příkazy
     * se hráči nevypisují v nabídce (např. "jit_zpet" v prvním sektoru).
     *
     * Jde o výchozí (default) metodu – příkazy, které jsou dostupné vždy,
     * ji nemusí vůbec implementovat.
     *
     * @return true, když příkaz jde právě teď použít
     */
    default boolean jeDostupny() {
        return true;
    }
}
