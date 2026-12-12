# SlimeTinker (4Fun Cuboids)

Port **SlimeTinker** pod **Slimefun 5** + **Paper 26.x** (serwer Mercaria).

| | |
|---|---|
| Oryginał | [Sefiraat/SlimeTinker](https://github.com/Sefiraat/SlimeTinker) |
| Baza SF5 | [Slimefun5/SlimeTinker](https://github.com/Slimefun5/SlimeTinker) |
| Ten fork | [4Fun-Cuboids/slimetinker](https://github.com/4Fun-Cuboids/slimetinker) |

Review zmian z **12.12.2026**: [PR #1](https://github.com/4Fun-Cuboids/slimetinker/pull/1)  
(`before-1212` → `main`)

---

## Co to jest

Addon w stylu Tinker’s Construct w Slimefunie: części → stół → tool / armour z traitami, levelowaniem i modyfikatorami.

---

## Środowisko

| | |
|---|---|
| Server | Paper **26.3** |
| Slimefun | **5.3.3.8** |
| Java (runtime) | 25+ |
| Bytecode | Java **21** |

Soft-depend: InfinityExpansion, SlimefunWarfare, DynaTech, LiteXpansion, TranscEndence, Networks.

---

## Co naprawiono (12.12)

### PDC (główna przyczyna padającego craftu)

Paper wymaga poprawnych kluczy PDC. Stary kod tracił namespace `slimetinker` — stoły nie widziały `PART_CLASS` / materiału mimo „ładnego” itemu.

### Walidacja bindera / gambesonu

Stoły brały binder przez `getByItem()` → `null` dla sformowanych części. Teraz odczyt z **PDC**.

### `/sf cheat` vs `/st cheat`

`/sf cheat` nadal daje surowy template **bez** PDC.  
Używaj **`/st cheat`** (GUI albo ID) — zawsze sformowany stack z tagami.

### Nazwy w Slimefun 5

W SF5 guide pokazuje ID, dopóki nie ma resolvera. Jest `ItemTextResolver` + `languages/en/items.yml`.

---

## Komendy

| Komenda | Opis |
|---|---|
| `/st cheat` | GUI — klik = item z PDC |
| `/st cheat <id> [amount]` | Dawanie po ID |
| `/st cheat tool\|parts\|armour …` | Gotowy tool / części / armour (domyślnie Iron-String-Iron) |
| `/st inspect` | Dump PDC trzymanego itemu |
| `/st giveparts` / `/st generateitem` | Alias ścieżek z materiałami |

Permission: `SlimeTinker.Admin`

---

## Build

```bash
./gradlew shadowJar
```

Artefakt: `build/libs/SlimeTinker-1.0.0-UNOFFICIAL.jar`

W `build.gradle.kts` jest `compileOnly` na lokalny jar SF 5.3.3.8 — dostosuj ścieżkę u siebie.

---

## Smoke test po deployu

1. Wrzuć jar do `plugins/`, restart.
2. `/st cheat` → Quick Iron Pick → `/st inspect` (ma być `IS_TOOL` + materiały).
3. `/st cheat parts pick` → craft na Tool Table (kolejność: rod \| binding \| head).

---

## Branch'e

| Branch | Zawartość |
|---|---|
| `main` | Aktualny kod (po 12.12) |
| `before-1212` | Stan sprzed sesji 12.12 — baza do diffu |

---

## Autorzy / lineage

- Oryginał: **Sefiraat**
- Port SF5: linia **Slimefun5/SlimeTinker**
- Fixy Paper 26 + SF 5.3.3.8 (12.12): **4Fun Cuboids / Mercaria**
