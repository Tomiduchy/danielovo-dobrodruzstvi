package cz.vse.daniel.logika;

/**
 * Zdroj náhody pro hru (vzdálenosti v souboji, úspěch úhybu, kořist, setkání ...).
 *
 * Je to rozhraní, aby šla náhoda v testech nahradit předvídatelnou verzí.
 * Ve hře se používá {@link NahodaJava}, v testech třída, která vrací pevná čísla –
 * tak jde otestovat i to, co ve hře záleží na štěstí.
 */
public interface Nahoda {

    /**
     * @param hranice počet možností (musí být kladný)
     * @return náhodné celé číslo od 0 do {@code hranice - 1}
     */
    int cislo(int hranice);

    /**
     * Hod "procentní kostkou".
     *
     * @param procent šance v procentech (0–100)
     * @return true s pravděpodobností {@code procent} %
     */
    default boolean sance(int procent) {
        return cislo(100) < procent;
    }
}
