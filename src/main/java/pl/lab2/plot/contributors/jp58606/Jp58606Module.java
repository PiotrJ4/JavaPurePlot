package pl.lab2.plot.contributors.jp58606;

import pl.lab2.plot.core.ProjectModule;

/**
 * Główna klasa modułu autora jp58606.
 * Wszystkie dodatkowe klasy pomocnicze tego autora powinny znajdować się w tym samym pakiecie (folderze).
 */
public class Jp58606Module implements ProjectModule {

    @Override
    public String getAuthorId() {
        return "jp58606";
    }

    @Override
    public String getDescription() {
        return "Moduł startowy jp58606";
    }

    @Override
    public void run() {
        // Tutaj umieść lub wywołaj swój kod:
        System.out.println("Uruchomiono moduł autora: " + getAuthorId());
    }
}
