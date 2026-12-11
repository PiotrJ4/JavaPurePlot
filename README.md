# OOP Java Plot

Projekt zespołowy w języku Java. Każdy członek zespołu rozwija swoją część w osobnym pakiecie (folderze) oznaczonym numerem indeksu, a całość spina klasa `Main`.

## Struktura projektu

```text
src/main/java/pl/lab2/plot/
├── Main.java                       # Punkt wejściowy łączący cały projekt
├── core/
│   └── ProjectModule.java          # Wspólny interfejs dla modułów zespołu
└── contributors/
    └── jp58606/                    # Folder z kodem autora jp58606
        └── Jp58606Module.java
```

## Podział prac (Autorzy)

| Indeks | Pakiet / Folder | Opis części |
| :--- | :--- | :--- |
| `jp58606` | [`src/main/java/pl/lab2/plot/contributors/jp58606`](src/main/java/pl/lab2/plot/contributors/jp58606) | Moduł `jp58606` |

## Jak dodać swoją część?

1. Utwórz swój folder (pakiet) w `src/main/java/pl/lab2/plot/contributors/<twoj_indeks>/`.
2. Dodaj w nim swoje klasy oraz klasę główną implementującą interfejs `ProjectModule`.
3. Zarejestruj swój moduł na liście w pliku `Main.java`.
