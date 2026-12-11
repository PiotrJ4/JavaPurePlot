package pl.lab2.plot.core;

/**
 * Wspólny kontrakt dla modułów przygotowanych przez członków zespołu.
 * Ułatwia uruchamianie z Main.java oraz późniejszą refaktoryzację na podmoduły.
 */
public interface ProjectModule {

    /**
     * Numer indeksu jako identyfikator autora (np. "jp58606").
     */
    String getAuthorId();

    /**
     * Krótki opis funkcjonalności zrealizowanej w module.
     */
    String getDescription();

    /**
     * Punkt startowy logiki danego autora.
     */
    void run();
}
