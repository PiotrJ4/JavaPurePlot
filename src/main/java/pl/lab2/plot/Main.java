package pl.lab2.plot;

import pl.lab2.plot.contributors.jp58606.Jp58606Module;
import pl.lab2.plot.core.ProjectModule;

import java.util.List;

/**
 * Główny punkt wejściowy łączący części przygotowane przez wszystkich członków zespołu.
 */
public class Main {

    public static void main(String[] args) {
        List<ProjectModule> modules = List.of(
                new Jp58606Module()
                // Kolejne osoby dopisują tutaj swoje moduły, np.:
                // , new Ab12345Module()
        );

        System.out.println("=== Start projektu OOP Java Plot ===");
        for (ProjectModule module : modules) {
            System.out.printf("%n--- [%s] %s ---%n", module.getAuthorId(), module.getDescription());
            module.run();
        }
        System.out.println("\n=== Zakończono działanie programu ===");
    }
}
