# Danielovo Dobrodružství

Textová tahová adventura v Javě – semestrální práce z předmětu 4IT107.

Hlavní postavou je anarchista Daniel. Probudí se hladový, doma došlo jídlo, a tak se vydá
do obchodu jídlo nakrást. Hra se odehrává v údolí české ostrovní kolonie.

Tato verze obsahuje **začátek hry**: pohyb po sektorech a mezi lokalitami podle mapy z GDD,
inventář, léčení pivem, nápovědu a ukládání/načítání rozehrané hry.
Souboje, NPC a průzkum lokalit zatím nejsou hotové.

## Požadavky

- Java 17 nebo novější
- Maven 3.8+ (nebo IDE s podporou Mavenu, např. IntelliJ IDEA)

## Sestavení, testy a spuštění

```
mvn test          # spustí JUnit testy
mvn package       # zkompiluje projekt, spustí testy a vytvoří JAR
java -jar target/danielovo-dobrodruzstvi-1.0.0.jar
```

V IntelliJ IDEA stačí otevřít složku projektu (pom.xml se načte sám) a spustit třídu `cz.vse.daniel.Main`.

> Ve Windows příkazové řádce se může rozbít čeština. Pomůže před spuštěním napsat `chcp 65001`.

## Mapa hry

```
Danielův pozemek <-> Les -> Obchod <-> Vojenský tábor <-> Hustý les -> (rogalo) -> Danielův pozemek
```

- Do jiné lokality jde přejít jen z **posledního sektoru** (cesta vpřed)
  nebo z **prvního sektoru** (cesta zpět, pokud vede).
- Po vstupu do Obchodu už cesta zpět do Lesa nevede.
- Z konce Hustého lesa doletí Daniel rogalem domů.

Mapa se načítá ze souboru `src/main/resources/lokality.csv`, takže jde měnit bez zásahu do kódu.

## Příkazy

| Nabídka | Příkaz | Co dělá |
|---|---|---|
| hlavní | `status` | vypíše zdraví, lokalitu a sektor |
| hlavní | `inventar` | vypíše inventář a otevře nabídku inventáře |
| hlavní | `akce` | otevře nabídku akcí |
| hlavní | `ulozit` / `nacist` | uloží / načte rozehranou hru (`ulozena_hra.txt`) |
| hlavní | `napoveda` | vypíše všechny příkazy |
| hlavní | `konec` | ukončí hru |
| akce | `jit_dal` / `jit_zpet` | posun o sektor dál / zpět |
| akce | `prejit [lokalita]` | přechod do jiné lokality |
| akce, inventář | `vratit` | návrat do hlavní nabídky |
| inventář | `leceni` | vypije pivo a vyléčí 5 zdraví |

## Struktura projektu

```
src/main/java/cz/vse/daniel/
├── Main.java              – spuštění hry, čtení z konzole
├── logika/
│   ├── Hra.java           – stav hry, zpracování příkazů
│   └── Menu.java          – nabídky (hlavní, akce, inventář)
├── model/
│   ├── Lokalita.java      – lokalita se sektory a východy
│   ├── Mapa.java          – všechny lokality, kontrola dosažitelnosti
│   ├── Hrac.java          – zdraví, poloha, pohyb
│   ├── Inventar.java      – předměty a jejich počty
│   └── TypPredmetu.java   – výčet předmětů
├── prikazy/
│   ├── Prikaz.java        – rozhraní všech příkazů
│   └── Prikaz*.java       – jednotlivé příkazy
└── data/
    ├── NacitacMapy.java       – načtení mapy z CSV
    ├── SpravceUlozeni.java    – uložení a načtení hry
    └── ChybaDatException.java – chyba v datech
```

### Jak jsou splněné požadavky zadání

- **OOP** – doménové třídy `Lokalita`, `Mapa`, `Hrac`, `Inventar`, `TypPredmetu`; všechny atributy jsou `private`;
  rozhraní `Prikaz` s 12 implementacemi (nový příkaz = nová třída).
- **Kolekce** – `LinkedHashMap` (lokality, příkazy), `EnumMap` (inventář), `ArrayList`, `HashSet`, `ArrayDeque` (BFS).
- **Stream API a lambdy** – výpis inventáře a nabídky, načítání CSV, hledání lokality, nápověda.
- **Soubory** – mapa z CSV, uložená hra v textovém souboru, ošetření výjimek (`try-catch`, vlastní `ChybaDatException`).
- **Logika** – validace dat mapy i uložené hry, jednosměrné cesty, kontrola dosažitelnosti lokalit.
- **Testy** – JUnit 5 testy v `src/test/java`.
