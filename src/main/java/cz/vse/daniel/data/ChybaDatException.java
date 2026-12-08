package cz.vse.daniel.data;

/**
 * Výjimka, která znamená, že herní data (mapa, uložená hra) chybí nebo jsou poškozená.
 *
 * Je to vlastní kontrolovaná výjimka (dědí z Exception), takže ji kód,
 * který data načítá, musí ošetřit v try-catch – překladač to vynutí.
 */
public class ChybaDatException extends Exception {

    /** Verze třídy pro serializaci (výjimky jsou serializovatelné, Java to doporučuje uvést). */
    private static final long serialVersionUID = 1L;

    /**
     * @param zprava popis chyby srozumitelný pro hráče
     */
    public ChybaDatException(String zprava) {
        super(zprava);
    }

    /**
     * @param zprava popis chyby
     * @param pricina původní výjimka, která chybu způsobila (např. IOException)
     */
    public ChybaDatException(String zprava, Throwable pricina) {
        super(zprava, pricina);
    }
}
