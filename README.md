# Danielovo dobrodružství

![Java 17](https://img.shields.io/badge/Java-17%2B-orange?logo=openjdk&logoColor=white)
![Maven](https://img.shields.io/badge/Build-Maven-C71A36?logo=apachemaven&logoColor=white)
![JUnit 5](https://img.shields.io/badge/Tests-JUnit%205-25A162?logo=junit5&logoColor=white)
![Language](https://img.shields.io/badge/Jazyk-%C4%8De%C5%A1tina-blue)

**Textová adventura v Javě s průzkumem světa, tahovými souboji a interakcemi s postavami.**

Daniel se jednoho dne probudí hladový a zjistí, že jeho lednice je prázdná. Vydává se proto na cestu do obchodu, která se postupně mění v nečekané dobrodružství. Dokážeš získat potraviny, přežít nástrahy na cestě a vrátit se domů?

Hra vznikla jako týmový školní projekt zaměřený na objektově orientované programování v jazyce Java. Celá hra se odehrává v konzoli a ovládá se prostřednictvím textových příkazů v češtině.

## Obsah

- [Herní mechaniky](#herní-mechaniky)
- [Herní svět](#herní-svět)
- [Instalace a spuštění](#instalace-a-spuštění)
- [Ovládání hry](#ovládání-hry)
- [Ukládání a načítání](#ukládání-a-načítání)
- [Technologie a struktura projektu](#technologie-a-struktura-projektu)
- [Testování](#testování)
- [Autoři](#autoři)

## Herní mechaniky

- **Pohyb a průzkum** – 5 propojených lokalit, každá s 5 sektory. Hráč postupuje mezi sektory, prozkoumává prostředí a sbírá předměty.
- **Inventář** – správa nalezených předmětů, jejich množství a využití v průběhu hry.
- **Tahové souboje** – hráč využívá akční body, volí útoky a reaguje na vzdálenost nepřátel. V každém běžném tahu má k dispozici 3 akční body.
- **Interakce s NPC** – obchodování, pokusy o krádež a rozhodování při setkání s neutrálními postavami. Některé volby mohou vyvolat souboj.
- **Bossové** – dva významní protivníci, Manažer a Predátor, prověří hráčovy zásoby a taktiku.
- **Uložení a načtení hry** – možnost uložit pozici a pokračovat později.

### Předměty

| Předmět | Využití |
| --- | --- |
| Kukri | Základní zbraň pro boj zblízka s neomezeným použitím. |
| Vrhací nůž | Spotřební zbraň pro útok na vzdáleného nepřítele. |
| Trubková bomba | Herní předmět zasahující více nepřátel v dosahu současně. |
| Pivo | Obnovuje zdraví a slouží také k obchodování. |
| Lysohlávka | Zvyšuje počet dostupných akčních bodů v souboji. |
| Potraviny | Příběhový předmět nezbytný k dokončení hry. |

## Herní svět

Herní mapa je rozdělena do 25 sektorů. Přechod do navazující lokality probíhá automaticky po dosažení hranice aktuální lokality.

```mermaid
flowchart TD
    A[Danielův pozemek] <--> B[Les]
    B --> C[Obchod]
    C <--> D[Vojenský tábor]
    D <--> E[Hustý les]
    E -->|Návrat s potravinami| A
```

| Lokalita | Charakteristika |
| --- | --- |
| Danielův pozemek | Výchozí místo dobrodružství. |
| Les | Průzkum a setkání s neutrálními i nepřátelskými postavami. |
| Obchod | Hlavní cíl cesty za potravinami a první boss. |
| Vojenský tábor | Nebezpečná oblast s vojenskými protivníky. |
| Hustý les | Závěrečná oblast a cesta zpět domů. |

> Po vstupu do obchodu se již nelze vrátit do lesa. Pro vítězství je nutné získat potraviny v obchodě a dokončit cestu přes hustý les.

## Instalace a spuštění

### Požadavky

- [JDK 17](https://adoptium.net/) nebo novější
- [Apache Maven](https://maven.apache.org/) (pro sestavení a testování)
- [Git](https://git-scm.com/) (pokud projekt stahuješ klonováním)

### Spuštění přes terminál

1. Naklonuj repozitář a přejdi do složky projektu. Pokud už máš projekt stažený, stačí otevřít terminál ve složce s `pom.xml`.

   ```bash
   git clone --branch final https://github.com/MrPepsikk/DanielsAdventure.git
   cd DanielsAdventure
   ```

2. Zkompiluj a spusť hru:

   ```bash
   mvn compile exec:java
   ```

   Příklad klonování používá větev `final`, které odpovídá tato dokumentace. Při prvním spuštění může Maven stáhnout potřebné závislosti a pluginy.

3. V hlavním menu vyber možnost `1` pro novou hru nebo `2` pro načtení uložené pozice.

### Spuštění v IntelliJ IDEA

1. Otevři složku projektu obsahující `pom.xml` a nech IDE načíst Maven projekt.
2. Nastav Project SDK na JDK 17 nebo novější.
3. Otevři třídu [`hra.Main`](src/hra/Main.java) a spusť metodu `main()`.

## Ovládání hry

Příkazy se zadávají do konzole bez diakritiky a potvrzují klávesou Enter. Hra vždy vypisuje možnosti dostupné v aktuální nabídce.

### Hlavní příkazy

| Příkaz | Popis |
| --- | --- |
| `status` | Zobrazí zdraví hráče, aktuální lokalitu a sektor. |
| `inventar` | Otevře inventář a nabídku léčení. |
| `akce` | Otevře nabídku pohybu, průzkumu a ukládání. |
| `napoveda` | Zobrazí popis dostupných příkazů. |
| `konec` | Vrátí hráče do hlavního menu bez automatického uložení. |

### Nabídka `akce`

| Příkaz | Popis |
| --- | --- |
| `jit_dal` | Posune hráče o jeden sektor dopředu. |
| `jit_zpet` | Posune hráče o jeden sektor zpět, pokud to mapa umožňuje. |
| `prozkoumat` | Sebere dostupné předměty v aktuálním sektoru. |
| `ulozit` | Uloží aktuální pozici. |
| `nacist` | Načte uloženou pozici do probíhající hry. |
| `vratit` | Vrátí se do hlavní nabídky příkazů. |

V nabídce `inventar` lze použít `leceni` k obnovení zdraví za jedno pivo nebo `vratit` pro návrat. Podnabídky se po zadání jednoho příkazu uzavřou; pro další akci je nutné je znovu otevřít.

### Soubojové příkazy

| Příkaz | Popis | Akční body |
| --- | --- | ---: |
| `uderit <cíl>` | Útok kukri na zvoleného nepřítele. | 2 |
| `vrhnout <cíl>` | Útok vrhacím nožem na zvoleného nepřítele. | 1 |
| `bum` | Použití trubkové bomby. | 3 |
| `vylecit` | Obnovení zdraví pomocí piva. | 0 |
| `posilit` | Získání dalších akčních bodů. | 0 |
| `vyhnout` | Pokus o vyhnutí se nepřátelskému tahu (50% šance); ukončí vlastní tah. | 1 |
| `tah` | Ruční ukončení vlastního tahu. | — |

Cíl útoku se zadává číslem, které hra vypisuje u nepřítele (například `uderit 0`). Po vyčerpání akčních bodů se tah automaticky předá nepřátelům, pokud souboj ještě neskončil.

### Interakce s NPC

| Postava | Dostupné příkazy |
| --- | --- |
| Obchodník (Nomád, Renegát) | `prijmout`, `ukrast`, `odejit` |
| Žebrák (Bezdomovec) | `prijmout`, `odmitnout` |

Obchodníci nabízejí jeden vrhací nůž výměnou za jedno pivo. Neúspěšná krádež nebo odmítnutí žebrání může vést k souboji.

### Ukázka hry

Zkrácený výpis z konzole na začátku nové hry:

```text
========================================
          PROLOG
========================================
Doma došlo jídlo. Daniel vyráží do světa,
aby našel něco k snědku.

PŘÍKAZY
--------
status, inventar, akce, konec, napoveda
```

Po zadání `status` se zobrazí:

```text
Zdraví: 20/20 | Lokace: Danielův pozemek | Sektor: 1/5
```

Po zadání `akce` a následně `prozkoumat` můžeš získat první zásoby:

```text
Nalezeno: Pivo × 2
Nalezeno: Vrhací nůž × 2
```

## Ukládání a načítání

Herní pozice se ukládá do lokálního souboru `uloziste.json` v pracovním adresáři aplikace. Soubor obsahuje:

- aktuální zdraví hráče,
- název lokality a číslo sektoru,
- množství jednotlivých předmětů v inventáři.

Hru uložíš mimo souboj příkazem `akce` a následně `ulozit`. Uloženou pozici lze načíst z hlavního menu nebo příkazy `akce` a `nacist` během rozehrané hry.

**Omezení:** Hra používá jednu ukládací pozici. Stav NPC a předmětů v herním světě se neukládá. Při načtení z hlavního menu se svět vytvoří znovu; při načtení během hry zůstává stav již existujícího světa zachován. Nové uložení přepíše předchozí pozici. Soubor je uveden v `.gitignore`.

## Technologie a struktura projektu

| Technologie | Využití |
| --- | --- |
| Java 17+ | Herní logika a konzolové rozhraní. |
| Apache Maven | Sestavení projektu, spuštění hry a správa závislostí. |
| JUnit 5.11.4 | Jednotkové testování herních mechanik. |
| JSON | Formát uložené herní pozice. |

Projekt využívá objektově orientované programování, dědičnost (`Postava`, `Hrac`, `NPC`), výčtové typy (`Predmet`, `TypNPC`, `StavHry`) a rozhraní `IPrikaz` pro jednotné zpracování příkazů. Jednotlivé části hry jsou oddělené do balíčků podle jejich odpovědnosti.

```text
DanielsAdventure/
├── src/
│   ├── hra/           # Vstupní bod, herní smyčka a stav hry
│   ├── mapa/          # Lokality a sektory
│   ├── mechaniky/     # Souboje a interakce s NPC
│   ├── postavy/       # Hráč, NPC a jejich vlastnosti
│   ├── predmety/      # Typy a vlastnosti předmětů
│   ├── prikazy/       # Rozhraní, implementace a správce příkazů
│   ├── ui/            # Hlavní menu
│   └── ukladani/      # Ukládání a načítání herní pozice
├── test/
│   ├── mechaniky/     # Testy soubojů
│   ├── postavy/       # Testy hráče a inventáře
│   └── ukladani/      # Testy ukládání a načítání
├── pom.xml            # Konfigurace Maven projektu
├── .gitignore
└── README.md
```

### Klíčové třídy

| Třída | Odpovědnost |
| --- | --- |
| [`Main`](src/hra/Main.java) | Vstupní bod aplikace a vytvoření herního světa. |
| [`HerniLogika`](src/hra/HerniLogika.java) | Řízení herní smyčky, pohybu, příkazů a setkání. |
| [`Souboj`](src/mechaniky/Souboj.java) | Tahový boj, akční body a bojové akce. |
| [`Interakce`](src/mechaniky/Interakce.java) | Obchodování, krádeže a žebrání. |
| [`Hrac`](src/postavy/Hrac.java) | Inventář, zdraví a poloha hráče. |
| [`SpravcePrikazu`](src/prikazy/SpravcePrikazu.java) | Registrace, validace a vykonávání příkazů. |
| [`Uloziste`](src/ukladani/Uloziste.java) | Zápis a načítání stavu hráče ze souboru JSON. |

Herní svět a rozmístění předmětů a NPC jsou definovány přímo ve třídě `Main`. Vlastnosti předmětů lze upravit ve výčtovém typu [`Predmet`](src/predmety/Predmet.java).

## Testování

Projekt obsahuje 9 jednotkových testů využívajících JUnit 5. Spustíš je z kořenového adresáře projektu příkazem:

```bash
mvn test
```

| Testovací třída | Testovaná funkcionalita |
| --- | --- |
| [`SoubojTest`](test/mechaniky/SoubojTest.java) | Útoky, spotřeba předmětů a akčních bodů, dosah a ukončení souboje. |
| [`HracTest`](test/postavy/HracTest.java) | Přidávání a odebírání předmětů, léčení a výpis inventáře. |
| [`UlozisteTest`](test/ukladani/UlozisteTest.java) | Uložení a načtení stavu hráče a zpracování neplatných uložených dat. |

Výsledky testů Maven ukládá do adresáře `target/surefire-reports/`.

## Autoři

Na vývoji hry se podíleli:

- Pavel Zenáhlík (ZenytPablo)
- David Topol (MrPepsikk)
- Jakub Hušek (zero-devv)
- Vojtěch Vízner (vojta536)

---

*Danielovo dobrodružství – týmový školní projekt, 2026.*
