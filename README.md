# SlimeThinkers

Fork / port **SlimeTinker** pod **Slimefun 5** + **Paper 26.x** (Mercaria / Cuboids).

Oryginał: [Sefiraat/SlimeTinker](https://github.com/Sefiraat/SlimeTinker) · baza SF5: [Slimefun5/SlimeTinker](https://github.com/Slimefun5/SlimeTinker)

---

## Cel tego forka

Addon ma działać jak Tinker’s Construct w Slimefunie: części → stół → tool/armour z traitami i levelowaniem.

Na Paperze 26 + SF 5.3.x oryginalna logika (Custom Model / stare PDC / nazwy itemów) **nie składała się** — craft na Tool/Armour Table padał, `/sf cheat` dawał bezużyteczne template’y, a guide/nazwy pod SF5 wymagały resolvera tekstu.

---

## Środowisko docelowe

| | |
|---|---|
| Server | Paper **26.3** |
| Slimefun | **5.3.3.8** |
| Java (runtime) | 25+ (Paper) |
| Bytecode build | Java **21** (`options.release = 21`) |
| Soft-depend | InfinityExpansion, SlimefunWarfare, DynaTech, LiteXpansion, TranscEndence, Networks |

---

## Co było nie tak (względem oryginału / starego portu)

### 1. Persistent Data (PDC) — główna przyczyna padającego craftu

- Paper wymaga kluczy PDC w formacie `[a-z0-9_-./]` i poprawnego namespace.
- Stary kod / wrapper nie trzymał się namespace `slimetinker` (w praktyce wpadało w `minecraft:` albo klucze były odrzucane po cichu).
- Części **wyglądały** OK, ale stół nie czytał `PART_CLASS` / materiału → craft „nie ten slot” / odrzut.

### 2. Walidacja bindera / gambesonu

- Tool Table / Armour Table brały binder przez `SlimefunItem.getByItem(...)`.
- Dla sformowanych części (PDC, nie „surowy” SF item) to wracało `null` → odrzut mimo poprawnego itemu.
- Naprawa: odczyt **PDC** (+ fallback po ID), nie `getByItem`.

### 3. `/sf cheat` i formowanie PDC

- Dawniej SF clone/`getItem()` zwracał stack **bez** PDC tool/part — cheatowe części nie przechodziły stołów.
- Naprawa: override `getItem()` na template’ach (domyślnie Iron / String albo Iron-String-Iron) + stamp PDC na stackach materiałów.
- **Dziś** `/sf cheat` na template’ach SlimeTinker też dostaje sformowany stack z PDC (ten sam `getItem()`). `/st cheat` to wygodniejsze GUI + skróty tool/parts/armour.

### 4. Nazwy itemów w Slimefun 5

- W SF5 wyświetlana nazwa w guide/packetach to **zawsze ID**, chyba że jest `ItemTextResolver` / tłumaczenia.
- Dopisany resolver + `languages/en/items.yml` (oraz composer nazw tool/part), żeby guide i itemy nie wyglądały jak surowe ID.

### 5. Build / API

- Zależność SF podbita do **5.3.3.8** (API z `ItemTextResolver` / blokami tekstu).
- Wcześniejsze fixy z linii SF5 (reflekcja `TileState`, izolacja eventów 1.8+, strip legacy `me.mrCookieSlime` z jar) zostają w historii — potrzebne, żeby jar w ogóle żył na nowym Paperze.

---

## Co zostało przerobione w tym forku (skrót plików)

| Obszar | Pliki / zmiany |
|---|---|
| PDC | `compat/Pdc.java` — natywny Bukkit PDC; `utils/Keys.java` — hardcodowany namespace `slimetinker` |
| Stoły | `ToolTable.java`, `ArmourTable.java` — walidacja po PDC |
| Cheat / stacki | `PartTemplate`, `ToolTemplate`, `ToolTemplateExplosive`, `ArmourTemplate`, `RepairkitTemplate` — `getItem()` z PDC; `TinkerMaterial` — PDC na head/rod/binding/plates/links/gambeson/repair |
| Rejestracja części | `Parts.java`, `Guide.java` — `partClass` / `partType` przy konstruktorach |
| i18n SF5 | `TinkerItemTextResolver`, `TinkerItemTextResolverHook`, `TinkerNameComposer`; `languages/en/items.yml`; hook w `SlimeTinker.onEnable` |
| Komendy | `Commands.java` — bezpieczny `/st inspect`, `giveparts`, poprawki `generateitem` |
| Build | `build.gradle.kts` — compileOnly SF 5.3.3.8 |

---

## Komendy

| Komenda | Opis |
|---|---|
| `/slimetinker` (`/st`, `/tinker`) | Root |
| `/st cheat` | **GUI** jak `/sf cheat` — kategorie + klik = stack z PDC |
| `/st cheat <id> [amount]` | Szybkie dawanie po ID |
| `/st cheat tool\|parts\|armour …` | Gotowy tool / części / armour (domyślnie Iron-String-Iron) |
| `/st inspect` | Dump PDC tool/part |
| `/st giveparts` / `/st generateitem` | Alias ścieżek jak wyżej (materiały wymagane) |

`/sf cheat` na itemach SlimeTinker używa nadpisanego `getItem()` → stack z PDC (np. część IRON / binding STRING). `/st cheat` jest wygodniejszy (GUI + gotowe zestawy), ale nie jest już jedynym sposobem na „działający” stack.

---

## Znane problemy / audyt 12.12.2026

Pełny raport audytu Paper 26.3 + SF 5.3.3.8 leży **poza tym repozytorium GitHub**, w katalogu roboczym workspace: `audit/RAPORT-AUDYT.md` (obok `ports/SlimeTinker`). Pakiety A–J (fits, PDC, walidacja części, RecipeType, metrics config itd.) są opisane w `audit/prompt-cursor-*.md`.

---

## Build

```bash
cd ports/SlimeTinker   # lub root tego repo
./gradlew shadowJar
```

Artefakt: `build/libs/SlimeTinker-1.0.0-UNOFFICIAL.jar`

Wymaga lokalnie jara SF używanego w `build.gradle.kts` (`compileOnly(files(...Slimefun-5.3.3.8.jar))`) albo dostosowania ścieżki.

---

## Deploy (Mercaria)

1. Skopiuj jar do `plugins/` (np. `/opt/mercaria-survival/plugins`).
2. Restart serwera.
3. Smoke test:
   - `/sf cheat TOOL_PICKAXE` → `/st inspect` (ma być `IS_TOOL`, head/binder/rod).
   - `/sf cheat` na `PART_*` → craft na Tool / Armour Table.
   - Guide: nazwy z `en/items.yml`, nie same ID.

---

## Świadomie poza zakresem (na teraz)

- Pełne `languages/*/items.yml` dla wszystkich języków poza `en` (stare tłumaczenia traitów/guide mogą zostać; brakujące ID w checks).
- Metadane `slimefun-api` pod „addon staleness” w checks SF.
- Upstream PR do `Slimefun5/SlimeTinker` — ten repo to fork Cuboids (`Cuboids-pl/SlimeThinkers`).

---

## Autorzy / lineage

- Oryginalny addon: **Sefiraat**
- Port SF5 / Java8-universal: linia **Slimefun5/SlimeTinker**
- Fixy Paper 26 + SF 5.3.3.8 (PDC, cheat, resolver): **Cuboids / Mercaria**
