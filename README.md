# Danielovo dobrodružství

![Java 17](https://img.shields.io/badge/Java-17%2B-orange?logo=openjdk&logoColor=white)
![Maven](https://img.shields.io/badge/Build-Maven-C71A36?logo=apachemaven&logoColor=white)
![JUnit 5](https://img.shields.io/badge/Tests-JUnit%205-25A162?logo=junit5&logoColor=white)
![Language](https://img.shields.io/badge/Jazyk-%C4%8De%C5%A1tina-blue)

**Textová adventura v Javě s průzkumem světa, tahovými souboji a interakcemi s postavami.**

Daniel se jednoho dne probudí hladový a zjistí, že jeho lednice je prázdná. Vydává se proto na cestu do obchodu, která se postupně mění v nečekané dobrodružství. Dokážeš získat potraviny, přežít nástrahy na cestě a vrátit se domů?

Hra vznikla jako týmový školní projekt zaměřený na objektově orientované programování v jazyce Java. Celá hra se odehrává v konzoli a ovládá se prostřednictvím textových příkazů v češtině.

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


## Autoři

Na vývoji hry se podíleli:

- Pavel Zenáhlík (ZenytPablo)
- David Topol (MrPepsikk)
- Jakub Hušek (zero-devv)
- Vojtěch Vízner (vojta536)

---

*Danielovo dobrodružství – týmový školní projekt, 2026.*
