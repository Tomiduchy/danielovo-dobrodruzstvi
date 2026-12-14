# Danielovo Dobrodružství

Textová tahová adventura v Javě – semestrální práce z předmětu 4IT107.

Hlavní postavou je anarchista Daniel. Probudí se hladový, doma došlo jídlo, a tak se vydá
do obchodu jídlo nakrást. Hra se odehrává v údolí české ostrovní kolonie.

Hra umí pohyb po sektorech a mezi lokalitami podle mapy z GDD, průzkum sektorů,
setkání s postavami (NPC), tahové souboje s akčními body, žebrání, obchodování a okrádání,
inventář, léčení pivem, nápovědu a ukládání/načítání rozehrané hry.
Hra končí podle GDD: po porážce manažera v obchodě získá Daniel potraviny
a když s nimi doletí rogalem domů, vyhrál. Když padne v souboji, prohrál.

## Požadavky

- Java 17 nebo novější
- Maven 3.8+ (nebo IDE s podporou Mavenu, např. IntelliJ IDEA)

## Sestavení, testy a spuštění

```
mvn test          # spustí JUnit testy
mvn package       # zkompiluje projekt, spustí testy a vytvoří JAR
java -jar target/danielovo-dobrodruzstvi-1.3.0.jar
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
U každé lokality je v souboru i to, jaké předměty v ní jde najít, koho tu lze potkat
a s kým se hráč vždy utká v posledním sektoru (výběrčí daní, ochranka s manažerem, predátor).

## Postavy (NPC)

Postavy se načítají ze souboru `src/main/resources/npc.csv` (jméno, druh, zdraví, útok, dosah, předměty, dialog).

| Postava | Druh | Kde |
|---|---|---|
| Výběrčí daní | nepřátelská, slabá | pozemek, les |
| Ochranka | nepřátelská, středně silná | obchod |
| Voják | nepřátelská, silná, vrhá nože z dálky | tábor, hustý les |
| Bezdomovec | neutrální, žebrá pivo nebo lysohlávky | les, hustý les |
| Nomád | neutrální, obchoduje, dá se okrást | les, hustý les |
| Renegát | neutrální, obchoduje, dá se okrást, vrhá nože | les, hustý les |
| Manažer | boss, po porážce upustí potraviny | obchod |
| Predátor | boss | hustý les |

## Souboj

Každé NPC dostane náhodnou vzdálenost od hráče. Hráč má v tahu 3 akční body: úder kukri stojí 2
(zblízka 4 zranění, na dálku 1), vrhací nůž 1 (3 zranění na jakoukoli vzdálenost),
trubková bomba 2 (3 zranění všem), úhyb 1 (50% šance uhnout a konec tahu).
Léčení pivem a lysohlávky (+2 akční body) body nestojí. Pak hrají nepřátelé:
kdo je v dosahu, zaútočí, kdo není, přiblíží se.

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
| akce | `prozkoumat` | najde předměty v sektoru (každý sektor jednou) |
| akce | `prejit [lokalita]` | přechod do jiné lokality |
| akce, inventář | `vratit` | návrat do hlavní nabídky |
| inventář | `leceni` | vypije pivo a vyléčí 5 zdraví |
| souboj | `uderit [A]` / `vrhnout [A]` / `bum` | útok kukri / vrhacím nožem / bombou |
| souboj | `vylecit` / `posilit` / `vyhnout` / `tah` | pivo / lysohlávky / úhyb / konec tahu |
| setkání | `dat [předmět]` / `odmitnout` | dá žebrákovi, o co žebrá / odmítne ho |
| setkání | `obchodovat` / `okrast` / `odejit` | výměna / krádež / odchod od obchodníka |

## Struktura projektu

```
src/main/java/cz/vse/daniel/
├── Main.java            – spuštění hry, čtení z konzole
├── logika/
│   ├── Hra.java         – příkazy (lambdy), nabídky, pohyb, setkání, konec hry
│   ├── Prikaz.java      – příkaz: název, popis, kdy jde použít a co udělá
│   ├── Souboj.java      – tahový souboj s akčními body
│   ├── Setkani.java     – žebrání, obchod a krádež
│   └── Nahoda.java      – rozhraní pro náhodu (v testech pevná čísla)
├── model/
│   ├── Lokalita.java, Hrac.java, Inventar.java, TypPredmetu.java
│   └── Npc.java (abstraktní) → Nepritel.java, Zebrak.java, Obchodnik.java
└── data/
    ├── NacitacDat.java      – načtení postav a mapy z CSV
    └── SpravceUlozeni.java  – uložení a načtení hry
```

### Jak jsou splněné požadavky zadání

- **OOP** – doménové třídy `Lokalita`, `Hrac`, `Inventar`, `Npc` a její potomci; atributy jsou `private`
  (zapouzdření); dědičnost a polymorfismus: abstraktní `Npc` → `Nepritel`, `Zebrak`, `Obchodnik`
  (`kopie()`, `getDruh()`); rozhraní `Nahoda`.
- **Kolekce** – `LinkedHashMap` (lokality, postavy, příkazy), `EnumMap` (inventář, nabídky), `ArrayList`, `HashSet`.
- **Stream API a lambdy** – každý příkaz je lambda, načítání CSV, výpis inventáře, nabídky a nápovědy.
- **Soubory** – mapa a postavy z CSV, uložená hra v textovém souboru, výjimky ošetřené `try-catch`.
- **Testy** – JUnit 5 testy v `src/test/java`.
