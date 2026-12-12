# Audyt techniczny Slimefun 5.3.3.8 + SlimeTinker 1.0.0-UNOFFICIAL

MercariaCraft · 12.12.2026

## 0. Zakres i ograniczenia (przeczytaj najpierw)

| Co | Stan |
|---|---|
| Serwer produkcyjny MercariaCraft | **Brak dostępu.** Nic nie było uruchamiane ani zmieniane na produkcji. Wszystko poniżej dotyczy lokalnych plików w `SlimeFun 5/`. |
| `server-test/` (lokalny serwer testowy użytkownika) | Tylko odczyt (logi, konfiguracja, JAR-y). Nie modyfikowano. |
| Testy na żywym serwerze | Uruchomione na **trzech kopiach** `server-test` w katalogu tymczasowym. Kopie były bindowane na `127.0.0.1`, porty 25595–25599, z wyłączonymi bStats, metrykami, auto-update i bug-reportami. Każda kopia startowała dwa razy (faza 1 + restart). |
| Gracz | Brak prawdziwego klienta. Stoły wywoływane bezpośrednio (`craft()`, `validateClass()`, `getTool()`) z testowym graczem (proxy `Player`). Nie testowano: śmierci gracza, shift-clicka, spamu kliknięć w GUI z prawdziwym klientem, obrażeń, traitów w walce. |
| Slimefun core (557 przedmiotów, maszyny) | Tylko inwentaryzacja, logi i raport `checks`. **Nie testowano funkcjonalnie żadnej maszyny Slimefun.** |
| JUnit / MockBukkit | Nie przygotowano. W `build.gradle.kts` testy są wyłączone (`test { enabled = false }`). Zamiast tego jest test integracyjny na prawdziwym Paper (`audit/harness`). |
| Testy obciążeniowe, profil spark | Nie wykonano. |

Surowe wyniki: `audit/results/`. Kod testów: `audit/harness/src/audit/STAudit.java`.

---

## A. Executive Summary

**SlimeTinker na wdrożonym JAR-ze (`server-test/plugins`, 05:23): FAIL.** Nie da się zrobić żadnego narzędzia. Każdy binding, także z `/sf cheat`, ma pusty PDC, a Tool Table kończy się `NullPointerException` (test `CRAFT-10`). Ten JAR **nigdy nie był uruchomiony**: ostatni boot w `server-test/logs/latest.log` jest z 03:52, a JAR jest z 05:23.

**SlimeTinker na najnowszym buildzie (`ports/SlimeTinker/build/libs`, 05:45, zgodny ze źródłami): FAIL.** Odczyt kluczy jest naprawiony: namespace `slimetinker`, małe litery, poprawnie przechodzi restart, skrzynię i upuszczenie. Zostały dwie grupy poważnych błędów:

1. **Utrata przedmiotów graczy (P0).** Tool Table, Armour Table, Repair Bench i Swapping Station zużywają składniki, gdy slot wyjściowy jest zajęty, a wynik przepada. Na Repair Bench i Swapping Station ginie wtedy cały, wylevelowany tool gracza.
2. **Binding i gambeson z Tinker's Workbench nie mają PDC (P1).** Tool Table akceptuje binding po ID, a potem rzuca NPE. W normalnym survivalu nadal nie da się zrobić narzędzia. To wciąż ta sama klasa błędu, którą miała naprawić sesja z 12.12: element wygląda dobrze, a stół nie umie go użyć.

**Slimefun 5.3.3.8: PARTIAL / NOT TESTED.** Ładuje się bez błędów: 557 przedmiotów, 260 researchy, 2042 receptury. Raport `checks` zgłasza 857 „problemów”, wszystkie o niskiej wadze (tłumaczenia i receptury pokazowe). Maszyn core nie testowano.

**Integracja: PARTIAL.** Rejestracja, identyfikacja przez `slimefun:slimefun_item`, kolejność ładowania (`depend: Slimefun`) i zgodność PDC działają. Wykryto kolizje kluczy `RecipeType` i referencje receptur do niezarejestrowanych ID.

---

## B. Inventory

| Komponent | Wersja | Źródło |
|---|---|---|
| Minecraft | 26.3 | `latest.log`, `.paper/version_history.json` |
| Paper | 26.3-249-main@1a995d6 (2026-11-11), API 26.3.build.249-stable, 24 buildy za najnowszym | `latest.log` |
| Java | Oracle HotSpot 27.0.1.0.3 | `java -version`, log |
| Slimefun | 5.3.3.8, „unofficially modified build” (fork build 2026-07-01), H2 storage | log, JAR |
| SlimeTinker | 1.0.0-UNOFFICIAL, `api-version: '1.21'`, bytecode Java 21 | `plugin.yml`, `build.gradle.kts` |
| Inne pluginy | tylko spark (bundled w Paper), bStats. Soft-depend SlimeTinker (InfinityExpansion, DynaTech, LiteXpansion, TranscEndence, SlimefunWarfare, Networks): **żaden nie jest zainstalowany** | `INV-01` |
| Biblioteki w SlimeTinker | InfinityLib v1.3.13 (relocated), ACF Paper 0.5.1, SlimefunMetrics | `build.gradle.kts` |

**Trzy warstwy nie są zgodne.**

| Warstwa | Plik | Status |
|---|---|---|
| Źródła | `ports/SlimeTinker/src` | odpowiadają buildowi |
| Build | `ports/SlimeTinker/build/libs/…jar`, SHA256 `9B223E17…` | **nigdy nie uruchomiony na server-test** |
| Wdrożony | `server-test/plugins/…jar`, SHA256 `DE482B94…` | starszy. Różni się 12 klasami (`PartTemplate`, `ToolTemplate`, `ArmourTemplate`, `TinkerMaterial`, `Commands`…) i nie ma `CheatMenu`. |

README twierdzi, że `/sf cheat` daje surowy template bez PDC. W buildzie `PartTemplate.getItem()` jest nadpisane i stempluje PDC (domyślnie IRON/STRING). Dokumentacja nie zgadza się z kodem.

**Rejestr (żywy serwer):** SlimeTinker ma 719 przedmiotów:

| Klasa | Liczba |
|---|---|
| PartTemplate | 363 |
| SlimefunItem | 194 |
| UnplaceableBlock | 140 |
| ToolTemplate + Explosive | 10 |
| ArmourTemplate | 4 |
| Stoły | 7 (Smeltery, Workbench, Tool Table, Armour Table, Repair Bench, Swapping Station, Mod Station) |

Pełna lista ID: `results/build-jar/slimetinker-item-ids.txt`.

**Diagram zależności**

```
Paper 26.3 (Java 27)
 └─ Slimefun 5.3.3.8 ── H2 (data-storage/Slimefun/*.mv.db), dough protection, SlimefunMetrics (pobierany z GitHub w runtime!)
     └─ SlimeTinker 1.0.0-UNOFFICIAL  [depend: Slimefun]
          ├─ InfinityLib (shaded) ── MenuBlock / TickingMenuBlock / CraftingBlock → stoły
          ├─ ACF (shaded) ── /st, /tinker
          ├─ compat.Pdc ── org.bukkit PDC (klucze slimetinker:*)
          └─ czyta slimefun:slimefun_item (CustomItemDataService) do identyfikacji
```

---

## C. PDC Audit

Pełna tabela 61 stałych: `results/build-jar/pdc-keys.tsv`. Wszystkie mają namespace `slimetinker`, klucz w małych literach i przechodzą walidację `org.bukkit.NamespacedKey` na Paper 26.3 (`PDC-01` PASS).

| Grupa | Klucze (`slimetinker:`) | Typ | Producent → konsument |
|---|---|---|---|
| Część | `st_class`, `st_material`, `st_type` | STRING | PartTemplate / casting → Tool/Armour Table, Repair, Swap |
| Tool | `st_tool`=Y, `st_type_head`, `st_tool_type`, `st_material_head/_binder/_rod` | STRING | ToolTemplate → traity, Repair, Swap |
| Armour | `st_armour`=Y, `st_type_plate`, `st_armour_type`, `st_material_plate/_links/_gambeson` | STRING | ArmourTemplate → traity |
| Level | `st_currentexp`, `st_level`, `st_modifier_slots` (INTEGER), `st_nextlevelexp` (DOUBLE), `st_modifier_map`, `st_mod_level_*` | mixed | Experience / Modifications |
| Traity | `st_cd_*` (LONG), `st_*_stored` (INT/DOUBLE/LONG), `stop_events`, `draconic_*`, `st_happy_piglin`, `st_loc_hypercube` | mixed | events/* |
| i18n | `st_i18n` | STRING | TinkerTranslationListener |
| Slimefun | `slimefun:slimefun_item` | STRING | Slimefun → `ItemUtils.isToolExplosive`, SwappingStation |

| Test (żywy Paper) | Wynik |
|---|---|
| `PDC-01` wszystkie klucze poprawne, ns `slimetinker` | PASS |
| `PDC-02` brak dwóch stałych z tym samym kluczem | **FAIL**: `WS_DUMMY_TOOL_TABLE` == `WS_DUMMY_ARMOUR_TABLE` == `slimetinker:dummy-table` |
| `PDC-03` Paper odrzuca `ST_Class` (pierwotna przyczyna starego błędu) | PASS (potwierdza mechanizm) |
| `PDC-04a–c` fasada `Pdc` zapis/odczyt ItemStack/ItemMeta | PASS |
| `PDC-04d` klucz bez namespace | **FAIL**: trafia do `minecraft:st_class` (fallback „bare → slimetinker” w `Pdc.bukkitKey` jest martwy) |
| `PDC-04e` `Pdc.setString(SlimefunItemStack, …)` | **FAIL**: cichy no-op |
| `PDC-05` 363 PartTemplate `getItem()` mają poprawne PDC | PASS |
| `PDC-06a/b` `PART_BINDING_STRING.getRecipeOutput()` ma PDC | **FAIL**: tylko `slimefun:slimefun_item` |
| `PERS-01…04` bytes / YAML / skrzynia / upuszczony item | PASS |
| `PERS-10…13` po pełnym restarcie serwera (skrzynia, encja, bajty) + Tool Table nadal akceptuje części | PASS (14/14) |

---

## D. Crafting Audit

| Ścieżka produkcyjna | Wynik |
|---|---|
| Smeltery cast: głowice, rod, płyty, linki, repair kit (`CRAFT-01/02/04a/b/05`) | PASS: PDC kompletne |
| Workbench: binding / gambeson (`CRAFT-03r`) | **FAIL**: brak `st_class` i `st_material` |
| Tool Table, części z cast + binding (cheat) (`REG-01`, `CRAFT-10`) | PASS (build) / **FAIL** (wdrożony JAR) |
| Tool Table, binding z Workbencha (`REG-01w`) | **FAIL**: NPE `TinkerMaterialManager.getById(null).getColor()` |
| Niekompletna receptura (`CRAFT-13`) | PASS |
| Zamienione sloty (`CRAFT-14`) | PASS |
| 10 kliknięć przy 1 zestawie (`CRAFT-15`) | PASS: dokładnie 1 tool, brak dupe |
| Zajęty slot wyjściowy (`CRAFT-11/12`) | **FAIL**: 3 części zużyte, tool przepada |
| Negatywne, części odrzucane: brak meta, brak PDC, `minecraft:` ns, obcy ns, zła klasa, pusty string, `head` małymi | PASS (7/7) |
| PDC złego typu (INTEGER) (`REG-02`) | **FAIL**: `IllegalArgumentException` zamiast odrzucenia |
| Brak `st_type`, nieznany materiał, binding tylko po ID (`REG-03/04/05`, `CRAFT-16`) | **FAIL**: akceptowane przez walidację, potem NPE |
| Fałszywy materiał w PDC (`REG-06`) | INFO: stół ufa PDC. Do sfałszowania potrzebny creative/NBT. |

Receptury guide: 138 referencji do niezarejestrowanych ID (`PROP_HEAD/ROD/PLATES/LINKS/BINDING/GAMBESON`, `PART_*_GENERAL_DISPLAY`) (`INT-02`). Wyświetlają się, ale nie da się w nie kliknąć.

---

## E. Tools & Machines Audit

| Element | Wynik testu |
|---|---|
| ToolTemplate ×5, Explosive ×5 | Tool tworzony i identyfikowany przez SF (`TOOL_PICKAXE`, STONE_PICKAXE). Traity, durability w użyciu, śmierć gracza: NOT TESTED. |
| ArmourTemplate ×4 / Armour Table | Craft PASS (`ARM-01`). Zajęty output **FAIL** (`ARM-02`). Podgląd **FAIL** (`ARM-03`, analiza kodu): pole `menu` na singletonie. |
| Repair Bench | Naprawa PASS, PDC zachowane. Zły kit odrzucony PASS. Zajęty output **FAIL** (`REP-02`): tool gracza znika, kit zużyty. |
| Swapping Station | Swap głowicy PASS. Zajęty output **FAIL** (`SWAP-02`). Tool bez `slimefun_item` → NPE **FAIL** (`SWAP-03`). |
| Smeltery | Analiza kodu: `fits()` przed pour/lava, rozbicie bloku nie duplikuje (`dropItems` czyści sloty). Funkcjonalnie NOT TESTED. |
| Mod Station | Analiza kodu: ma `fits()`. NOT TESTED. |
| Obiekty „Dummy” | Nie są przedmiotami testowymi. `PART_*_DUMMY` (14) to wpisy guide/słownika części. `DummySmeltery/Table/Workbench…` to `RecipeType` do wyświetlania receptur. `ItemGroups.DUMMY` ukrywa per-materiałowe PartTemplate. W rejestrze jest 29 obiektów `*_DUMMY`.

**`TOOL_PICKAXE_DUMMY`** (`Guide.java:54,410`) to `UnplaceableBlock` na `STONE_PICKAXE`, wpis w grupie TOOLS z recepturą pokazową `DummyToolTable.TYPE`. Nie ma PDC Tinkera, więc nie levelują go traity ani Repair/Swap (zostanie odrzucony jako „nie Tinker's item”). Da się go jednak uzyskać przez `/sf cheat` lub cheat-mode guide i działa jak zwykły kamienny kilof. Prawdziwy template to ukryty `TOOL_PICKAXE` (`ToolTemplate`), który stempluje PDC. Analogicznie działają `TOOL_*_DUMMY` ×5 i `ARMOUR_*_DUMMY` ×4. Wniosek z analizy kodu (nietestowane w grze): obiekty te są tylko do prezentacji i nie stanowią ścieżki craftingu. Ryzyko: `/sf cheat PART_BINDING_DUMMY` daje przedmiot, którego ID zaczyna się od `PART_BINDING_`, więc `validateBinder` go akceptuje → NPE. |

---

## F. Integration Audit

- **Kolejność ładowania:** `depend: Slimefun` → Slimefun włącza się przed SlimeTinker (log). PASS.
- **Identyfikacja:** SlimeTinker czyta `slimefun:slimefun_item` (STRING) zgodnie z `CustomItemDataService`. PASS.
- **Kolizje `RecipeType`** (`INT-01`):
  - `slimetinker:dummy-table` = DummyToolTable + DummyArmourTable + DummyModificationStation;
  - `slimetinker:dummy-smeltery-alloy` = Alloy + Multi + Trait.

  W guide te stacje zlewają się w jedną.
- **`SlimefunItemStack` w SF5 to wrapper**, a nie `ItemStack`. Kod portu zakłada, że zapis PDC na nim działa (`TinkerMaterial.headStack/bindingStack/rodStack/platesStack`). Jest to cichy no-op. To pierwotna przyczyna błędu z D.
- **Workbench** rejestruje wszystkie receptury `ENHANCED_CRAFTING_TABLE` Slimefun (286 receptur). To zamierzone, ale oznacza, że Tinker's Workbench jest pełnym zamiennikiem Enhanced Crafting Table.
- **Eventy:** 24 rejestracje (21 NORMAL, 2 LOWEST, 1 MONITOR), lista w `listeners.tsv`. Handlery obrażeń same sprawdzają `isCancelled()`. Ochrona terenu przez `Slimefun.getProtectionManager()` przy eksplozjach/stawianiu. Brak nadpisywania mechanik Slimefun wykrytego w kodzie. Kolizji z WorldGuard itp. nie testowano: brak tych pluginów.

---

## G. Performance & Security

- `validateClass` ≈ 1,8 µs/wywołanie. Tool Table przy otwartym GUI robi 3 wywołania na tick, co jest pomijalne.
- Taski po starcie: SlimeTinker 4 sync, Slimefun 15 sync + 11 async. Heap ~715 MB po starcie (testowy świat).
- CPU i wycieki przy wielu graczach: NOT TESTED.
- **Bezpieczeństwo:**
  - Slimefun przy starcie **pobiera kod (MetricsModule.jar) z GitHub i go ładuje**. W oryginalnym logu: „Starting download of MetricsModule build #13”. To ryzyko supply-chain. Zalecam `metrics.auto-update: false` i `options.auto-update: false` na produkcji. Build jest oznaczony przez sam Slimefun jako „unofficially modified / not considered safe”.
  - Dupe: brak w testach (`CRAFT-15`, rozbicie bloków). Zamiast dupe jest **utrata** przedmiotów (P0).
  - Fałszowanie: stoły ufają PDC. Wymaga creative lub modowanego klienta w creative.
  - Uszkodzone przedmioty wywołują wyjątki zamiast odrzucenia (P2).

---

## H. Regression Tests (`audit/harness`)

Wtyczka testowa `STAudit` działa na prawdziwym Paper. Faza 1 to test funkcjonalny plus zapis przedmiotów, faza 2 to weryfikacja po restarcie. Wyniki zapisuje do `plugins/STAudit/results-phase*.txt`.

**Test na dawny błąd PART_CLASS / namespace.** Wykrywa go jednoznacznie, jeśli którykolwiek z poniższych padnie:

| Co sprawdza | Testy |
|---|---|
| Format i namespace kluczy | `PDC-01`, `PDC-04a/d` |
| Części z produkcji mają PDC | `PDC-05`, `PDC-06`, `CRAFT-01…05`, `CRAFT-03r` |
| Stół rozpoznaje poprawne części | `REG-01`, `REG-01w` |
| Odrzucenie: brak PDC, `minecraft:`, obcy ns, zły typ, obca klasa, uszkodzone dane | `REG-02` ×10 |
| Stół rozpoznaje części po restarcie | `PERS-11` |

| Uruchomienie | Faza 1 | Faza 2 (restart) |
|---|---|---|
| Build JAR (05:45) | 44 PASS / 24 FAIL | 14 PASS / 0 FAIL |
| Wdrożony JAR (05:23) | 31 PASS / 31 FAIL | 1 PASS / 1 FAIL (nie dało się nawet zbudować toola do zapisu) |

Jak uruchomić ponownie (skrypty mają ścieżki do katalogu tymczasowego; popraw na swoje):

1. `bash prep.sh <nowy-katalog> <jar-slimetinker> <port>` tworzy kopię `server-test` z wyłączoną telemetrią.
2. `run-audit.ps1 -Server <katalog>` uruchamia oba boot-y.

Uwaga: w środowisku testowym Java nie mogła otworzyć selektora NIO, więc serwer był uruchamiany z panelu Terminal użytkownika.

Znane ograniczenie harnessu: `CRAFT-03/04` (pełne `craft()` Workbencha) padają na `getWorld()==null` testowego gracza. To artefakt testu, a nie plugina. Wynik Workbencha jest udowodniony przez `CRAFT-03r` (odczyt zarejestrowanej receptury).

---

## I. Lista problemów i rekomendacje

| # | P | Problem | Przyczyna / lokalizacja | Wpływ | Naprawa | Test |
|---|---|---|---|---|---|---|
| 1 | **P0** | Utrata części/toola przy zajętym slocie wyjściowym | Brak `fits()` przed `pushItem`; wynik `pushItem` ignorowany: `ToolTable.java:208`, `ArmourTable.java:170`, `RepairBench.java:70`, `SwappingStation.java:118,158` | Gracz traci części albo cały wylevelowany tool | `if (!menu.fits(out, OUTPUT_SLOT)) { msg; return; }` przed konsumpcją (jak w `ModificationStation`) | `CRAFT-11/12`, `ARM-02`, `REP-02`, `SWAP-02` |
| 2 | **P1** | Binding/gambeson z Workbencha bez PDC → nie da się zrobić toola ani zbroi w survivalu | `Pdc.setString(SlimefunItemStack…)` = no-op w `TinkerMaterial.bindingStack/gambesonStack` (oraz head/rod/plates); Workbench używa `getRecipeOutput()` = surowy template | Główna mechanika addonu nie działa | Pisać przez `stack.editMeta(ItemMeta.class, m -> Pdc.setString(m, …))` albo obsłużyć `SlimefunItemStack` w `Pdc.write`; dodatkowo `setRecipeOutput(getStack(...))` dla binder/gambeson | `PDC-04e`, `PDC-06a/b`, `CRAFT-03r`, `REG-01w` |
| 3 | **P1** | Wdrożony JAR ≠ build; wdrożony nie umie zrobić żadnego toola | Ręczne kopiowanie; brak bootu po 05:23 | Na serwerze testowym crafting jest martwy | Wdrożyć build po naprawie #1/#2, zrobić boot i uruchomić harness | `CRAFT-10`, `REG-01` |
| 4 | P2 | NPE w `getTool` przy niepełnym/uszkodzonym PDC; walidacja przepuszcza binding po samym ID | `ToolTable.validateBinder` (fallback po ID), `getTool` (`switch` na null, `getById(null)`); `ArmourTable.validateGambeson` analogicznie | Wyjątek w handlerze kliknięcia; w preview co tick przy otwartym GUI (spam logów) | Walidować komplet: class+material(+type dla HEAD/PLATE) i `TinkerMaterialManager.getById(mat) != null`; usunąć fallback po ID | `REG-03/04/05`, `CRAFT-16` |
| 5 | P2 | PDC złego typu rzuca wyjątek | `Pdc.getString` → `pdc.get(key, STRING)` na IntTag | jw. | `pdc.has(key, STRING)` przed `get`, albo try/catch → null | `REG-02 INTEGER` |
| 6 | P2 | `isToolExplosive` NPE dla toola bez `slimefun_item` | `ItemUtils.java:743` (`sID.contains`) | NPE w Swapping Station | `sID != null && …` | `SWAP-03` |
| 7 | P2 | Podgląd Armour Table tylko dla ostatnio załadowanego stołu | pole `menu` w `ArmourTable` (singleton SlimefunItem); ticker ignoruje `Block` | Zły lub brak podglądu, stary BlockMenu | `BlockStorage.getInventory(block)` w tick, usunąć pole | `ARM-03` |
| 8 | P2 | Kolizje kluczy `RecipeType` | `Keys.WS_DUMMY_ARMOUR_TABLE = "dummy-table"`; `DummyModificationStation` używa `WS_DUMMY_TOOL_TABLE`; Multi/Trait używają `_A` | Guide łączy stacje | Unikalne klucze: `dummy-armour-table`, `dummy-mod-station`, `dummy-smeltery-multi`, `dummy-smeltery-trait` | `PDC-02`, `INT-01` |
| 9 | P2 (ukryty) | Klucz bez namespace trafia do `minecraft:` | `Pdc.bukkitKey`: `fromString` przed fallbackiem | Dziś nikt nie podaje gołego klucza; regres przy pierwszym takim wywołaniu | Najpierw sprawdzić `indexOf(':') < 0` → `slimetinker` | `PDC-04d` |
| 10 | P2 | Runtime download kodu MetricsModule | konfiguracja Slimefun `metrics.auto-update` | Supply-chain | Wyłączyć na produkcji | log startu |
| 11 | P3 | 138 referencji receptur do niezarejestrowanych ID | `PROP_*`, `PART_*_GENERAL_DISPLAY` | Kosmetyka guide | Zarejestrować jako ukryte itemy albo użyć `CustomItemStack` | `INT-02`, raport `checks` |
| 12 | P3 | 718 nazw bez tłumaczeń (33/42 języków), 719 itemów z hardcoded lore | `languages/*` | Kosmetyka | Uzupełnić `items.yml` | raport `checks` |
| 13 | P3 | Repair Bench zużywa kit na nieuszkodzonym toolu | `RepairBench.craft` (brak sprawdzenia `getDamage()>0`) | Drobna strata | Odrzucić gdy damage==0 | analiza kodu, nie testowane |
| 14 | P3 | README niezgodne z kodem (`/sf cheat`) | `README.md` | Mylące | Zaktualizować | — |

Kolejność napraw: #1 → #2 → #4/#5/#6 → wdrożenie (#3) z ponownym uruchomieniem harnessu → #7/#8/#9 → reszta.

Historyczne błędy w logach `server-test/boot*.log`:
- `ExceptionInInitializerError` (`ThemeUtils.themedItemStack`, `lore == null`) w `boot.log`;
- ostrzeżenia `DUMMY_ID` dla grup.

W ostatnim boocie (`latest.log`) już nie występują. Uznano je za naprawione we wcześniejszym JAR-ze.

---

## J. Final Verdict

| Komponent | Werdykt | Dowód |
|---|---|---|
| Środowisko (Paper 26.3, Java 27, ładowanie pluginów) | PASS | boot ×6, log |
| Slimefun core: rejestracja, storage, start | PARTIAL | log, `checks`; maszyny core nie testowane |
| Slimefun maszyny/narzędzia core | NOT TESTED | — |
| SlimeTinker: klucze PDC (namespace, format) | PASS | `PDC-01`, `PDC-03`, `PDC-04a-c` |
| SlimeTinker: unikalność kluczy | FAIL | `PDC-02`, `INT-01` |
| SlimeTinker: trwałość PDC (inwentarz, drop, restart) | PASS | `PERS-01…13` |
| SlimeTinker: części ze Smeltery | PASS | `CRAFT-01/02/04/05` |
| SlimeTinker: części z Workbench (binding/gambeson) | FAIL | `CRAFT-03r`, `REG-01w` |
| SlimeTinker: Tool Table | FAIL | `CRAFT-11/12/16`, `REG-03…05` |
| SlimeTinker: Armour Table | FAIL | `ARM-02`, `ARM-03` |
| SlimeTinker: Repair Bench | FAIL | `REP-02` |
| SlimeTinker: Swapping Station | FAIL | `SWAP-02/03` |
| SlimeTinker: Smeltery / Mod Station (działanie) | NOT TESTED | tylko analiza kodu |
| SlimeTinker: traity, levelowanie, modyfikatory w grze | NOT TESTED | — |
| Wdrożony JAR SlimeTinker | FAIL | `results/deployed-jar` |
| Integracja Slimefun ↔ SlimeTinker | PARTIAL | `INV`, `INT-01/02`, sekcja F |
| Wydajność | PARTIAL | `PERF-01…04`; brak testu z graczami |
| Bezpieczeństwo (dupe/fałszowanie) | PARTIAL | `CRAFT-15`, `REG-06`; brak testu z klientem |
