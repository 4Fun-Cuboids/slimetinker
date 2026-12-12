# Porównanie: upstream Slimefun5/SlimeTinker ↔ `fix/paper26-audit-dec12` ↔ Cuboids

Data: 2026-12-12. Analiza wyłącznie do odczytu: bez commitów, pushy i zmian w kodzie.

Jedyne efekty uboczne w `.git`:
- `git fetch origin`, z dodatkowymi refami `origin/development` i `origin/java8`;
- `git fetch cuboids` w `ports/SlimeTinker`;
- jednorazowy `fetch` z lokalnego `ports/SlimeTinker` do `FETCH_HEAD`.

## 0. Stan repozytoriów

| Ref | Commit | Data | Uwagi |
|---|---|---|---|
| `origin/main` (upstream) | `189da7b` | 2026-08-20 | Gałąź „stable”, od 20.08 bez zmian. |
| `origin/development` (upstream) | `a9f3ea5` | 2026-12-07 | **113 commitów, których nie ma w `main`**. Buduje na core **5.3.3.8**. |
| `origin/feature/java8-universal-jar` | `9ec567c` | 2026-07 | Baza linii Cuboids. |
| `HEAD` = `fix/paper26-audit-dec12` | `60a0dd8` | 2026-12-12 | 1 commit na `origin/main`. Merge-base z `main` to `189da7b`. |
| Cuboids `main` (lokalnie `ports/SlimeTinker`) | `91623fc` | 2026-12-12 | Zgodne z `cuboids/main`. Baza upstream to `23ff115` (2026-06-30). |

Najważniejsze fakty:

1. **`git log merge-base..origin/main` jest puste.** Branch stoi na samym czubku `main`, więc w sensie dosłownym nie brakuje żadnego commitu z `main`.
2. **Commit `60a0dd8` to overlay drzewa Cuboids na `main`.** Drzewo `src/`, `build.gradle.kts` i `README.md` jest **identyczne bajt w bajt** z Cuboids `91623fc`. Różni się tylko 15 plikami CI, docs i logo, które zostały z `main`. Overlay **cofnął** więc wszystko, co `main` dodał po `23ff115` (bazie Cuboids), a czego Cuboids nie miał. To jest właściwa lista „brakujących” commitów (sekcja A).
3. **Rzeczywisty rozwój upstreamu jest na `development`**, nie na `main`: 113 commitów od 20.08 do 07.12. Część dotyczy dokładnie tego, co naprawiał audyt.

---

## A. Commity upstreamu nieobecne / nie w pełni w branchu

### A1. Commity z `main` (po bazie Cuboids `23ff115`), cofnięte przez overlay

Statusy:
- **brak** — kod nie istnieje w HEAD;
- **nadpisane** — HEAD ma inne rozwiązanie tego samego problemu;
- **jest** — równoważny kod obecny (inny hash).

| hash | temat | status | pliki | ryzyko | rekomendacja |
|---|---|---|---|---|---|
| `55dde93`, `890dcd6` | `balance.yml`: oceny balansu wszystkich itemów | **brak** (plik usunięty) | `src/main/resources/balance.yml` | P2. Core 5.3.3.8 czyta go (`BalanceOverrides.load`). Bez pliku liczy heurystyką, bez błędu. | **Przywrócić** 1:1 z `main` (sam zasób, zero ryzyka). |
| `903a5dc`, `3b01ca7`, `f5954d2` | Kategorie guide deklarowane w core, usunięcie własnego `MainFlexGroup`, `GuideCategoryListener` (kategoryzacja po finalizacji rejestru) | **brak / nadpisane** (wrócił `MainFlexGroup`, usunięty `GuideCategoryListener`) | `SlimeTinker.java`, `itemgroups/*` | P2. Na serwerze widać skutki: ostrzeżenia `DUMMY_ID` i „25 itemów bez kategorii guide” w logach startu. | Przenieść wersję z **`development`** (`a324d3a`, `3702041`), nie z `main`, bo `development` poprawił to dalej. |
| `2c52074`, `52beeac`, `e2ddb7c`, `018dd60` | Smeltery: auto-budowa struktury wokół kontrolera (`TinkersSmelteryMulti`, `BlockPlaceListener`) | **brak** (klasa usunięta, −41 linii w listenerze) | `smeltery/TinkersSmelteryMulti.java`, `listeners/BlockPlaceListener.java`, `Workstations.java` | P3. Funkcja opcjonalna. `development` ją **wycofał** (`9ce3979`: „stop auto-assembling on place”) i zastąpił rejestracją struktury w core (`f85776b`, `5fa1936`, `cb5ad06`, `a87e476`). | **Nie przywracać wersji z `main`.** Ewentualnie wziąć wersję z `development`. |
| `e353372` | i18n przez `ItemTextResolver` (`TinkerItemResolver`), usunięcie listenera „re-skin” | **nadpisane**: HEAD ma `TinkerItemTextResolver` + `Hook` + `TinkerTranslationListener` + `TinkerPickupListener` | `i18n/*` | P2. Dwa różne mechanizmy. Wersja Cuboids **wraca do listenera przepisującego itemy** (to `e353372` usunął). Działa, ale modyfikuje stacki graczy przy podnoszeniu. | Świadoma decyzja Cuboids. Do decyzji: przejść na resolver z `development`, który jest dalej rozwinięty (41 języków). |
| `f3e26e5`, `de0905d` | Lore jako bloki w `en/items.yml`, itemy „id-only” (tekst z pliku językowego) | **nadpisane**: `en/items.yml` −8669/+4369 linii | `languages/en/items.yml`, `ThemeUtils`, `Materials`… | P2. Inna struktura pliku językowego niż upstream. Każdy przyszły merge i18n z upstreamu będzie konfliktowy. | Pozostawić do decyzji (patrz D). |
| `ef5e179` | `newTraitKeySafeYaml` (bezpieczne klucze traitów w YAML) | **brak** | `SlimeTinker.java` / i18n | P3. Cuboids ma własną poprawkę `a3cc338` („non-dot YAML path separator”). | Sprawdzić przy merge i18n. Prawdopodobnie równoważne. |
| `b56bc81` | Usunięcie bannera startowego | **brak** (banner wrócił) | `SlimeTinker.java` | P3, kosmetyka. | Opcjonalnie. |
| `1d527c4` | Null-safe formy cast-material, bump core | **jest** (równoważne w Cuboids) | `TinkerMaterial*` | — | OK. |
| `ab825e6` | Ochrona przed `getLore()==null` w `themedItemStack` | **jest** (`ThemeUtils.java:151-157`, inna implementacja) | `utils/ThemeUtils.java` | — | OK. Naprawia `ExceptionInInitializerError` z `boot.log`. |
| `7e64d85`, `b03c90b`, `5ce70cb` | 1.8: strip legacy core, izolacja listenerów, `TileState` refleksyjnie | **jest** (Cuboids `f10e98d`, `4f3a85c`, `9ec567c`) | build, `listeners/*` | — | OK. |
| `78a4d75`, `c600460`, `cd8238f`, `ff1d49b`, `1ee8a00`, `2a77fa9`, `d810b92` | Build: wspólna konwencja Gradle Slimefun5, SlimefunMetrics v1.0.0 przez github-gradle („purge slimefun4”), wersjonowanie `plugin.yml`, core jako runtime | **nadpisane** (własny `build.gradle.kts`) | `build.gradle.kts`, `gradle.properties` | **P1** dla CI i powtarzalności, patrz C1–C3. | Częściowo wrócić, patrz D. |
| pozostałe ~40 | `auto-merge`, `README`, `ci`, `renovate` | jest / nieistotne | `.github/*`, `README.md` | — | Pomijalne. |

### A2. Commity z `development` (113), których nie ma ani w `main`, ani w HEAD

Pogrupowane tematycznie. Pełna lista: `git log origin/main..origin/development`.

| grupa | commity (przykłady) | co robi | status w HEAD | ryzyko | rekomendacja |
|---|---|---|---|---|---|
| **PDC i tożsamość części** | `8683651`, `1cc8024`, `0f06339`, `feafc65`, `a60577e`, `77c847d` | Stempluje `st_material/st_class/st_type` na **każdym** stacku części (`identified(...)` przez `getItemMeta`/`setItemMeta`). Pdc przez warstwę compat core. Normalizacja kluczy do formy legalnej w Bukkit. | **Nadpisane**: HEAD ma własne B (`editMeta`), C1 (typowane odczyty), G (goły klucz → `slimetinker`). Rozwiązują ten sam błąd (wiązanie bez PDC → znikający stół). | Niskie, bo HEAD jest przetestowany na serwerze. Ale zmiany te same, a kod inny, więc merge będzie konfliktowy. | **Zostawić wersję z HEAD.** Z `development` porównać tylko `77c847d` (normalizacja kluczy) z G. |
| **Warianty części w guide** | `4d45d9c`, `cb4c308`, `2430cba`, `f3a5b2e`, `848b460`, `dab947e` | Rejestruje materiały części jako warianty guide, zwija per-materiałowe części, ukrywa placeholdery. | **brak** | P2. Zmienia rejestrację itemów (ID). | Merge ostrożny, po testach. Może zmienić to, co gracze widzą w guide. |
| **Display-only stacki** | `d05fa44` | Rejestruje `PROP_*` / `*_GENERAL_DISPLAY` (to samo co **J1** z audytu). | Do sprawdzenia, czy J1 w HEAD to zrobił (HEAD ma `Parts.java` +251). | P3 | Porównać z J1. Wziąć to, co jest pełniejsze. |
| **Guide / kategorie** | `a324d3a`, `3702041`, `c93b35c`, `da62a76`, `2a31e12`, `8620303` | Koniec z `DUMMY_ID` w kategoriach, kategoria dla gotowych tooli i zbroi, przyciski sekcji, strony wiki. | **brak** | P2, widoczne w logach serwera. | **Cherry-pick `a324d3a` i `3702041`** (małe, 12–52 linie). Resztę opcjonalnie. |
| **Smeltery** | `9ce3979`, `f85776b`, `5fa1936`, `cb5ad06`, `a87e476`, `5d61c89`, `46afc6f` | Struktura smeltery rejestrowana w core, komunikaty o niekompletnej strukturze, zachowanie displayów tanka. | **brak** | P2 | Rozważyć po etapie H. Wymaga testu w grze. |
| **Duplikacje 1.8–1.10** | `d09f916`, `2a4c194`, `5d61c89` | Stoły „trzymające ostatnie wejście” na 1.8–1.10. | brak | Nie dotyczy Paper 26.3 (MC 26.3). | Pominąć. |
| **i18n (≈75 commitów)** | `28f898b`, `652b92e`, `ec3aba0`, `a551b72`, `eca4132`, `3979b2f`, tłumaczenia 41 języków, poprawki skryptów | Tłumaczenia czatu i itemów per gracz w 41 językach, kolory nazw wg tieru. | **brak**: HEAD ma 10 katalogów językowych, `development` 42. | P3 funkcjonalnie, ale to ~377 tys. linii i inna architektura i18n. | Decyzja strategiczna (D, P2). Nie cherry-pickować pojedynczo. |
| **Build** | `9fa74e9`, `da289fc`, `07ce6e2`, `c4dd661`, `0d969f0`, `b4b073d` | Kompilacja na core 5.3.3.1 … **5.3.3.8**, relokacja modułu metryk. | **nadpisane** (HEAD kompiluje na lokalnym JAR-ze 5.3.3.8) | P1, patrz C1. | Przejąć sposób deklarowania zależności z `0d969f0` i `b4b073d`. |
| **Inne** | `f686be2`, `32a578e`, `87beda0`, `5929bb9`, `b1b34ee`, `019838d`, `a9f3ea5` | Compat encji 1.8, nazwy traitów, atrybucja traitów jako tłumaczony lore, bloki lore, gramatyka, oznaczenie RecipeType „obtained in world”. | brak | P3 | Opcjonalnie, przy merge i18n. |

**Czego upstream nadal NIE naprawił.** Sprawdzone na `origin/main` i `origin/development`. HEAD ma te poprawki jako jedyny:

| Problem | Pakiet audytu | Stan na `main` / `development` |
|---|---|---|
| Utrata przedmiotów przy zajętym wyjściu: `pushItem` bez `fits()` w ToolTable, ArmourTable, RepairBench, SwappingStation | A1–A4 | błąd nadal obecny |
| Kolizja kluczy `dummy-table` (Tool, Armour, Mod) i `dummy-smeltery-alloy` | F | `Keys.java:87-88` nadal z kolizją |
| Walidacja części bez NPE (`PartValidation`) | C2/C3 | brak |
| `/st cheat` | — | brak |

To jest wartość, którą warto **zgłosić upstreamowi** (PR do `development`).

---

## B. Świadome zmiany w branchu (OK zostawić)

| Obszar | Pliki | Uzasadnienie |
|---|---|---|
| PDC na `SlimefunItemStack` przez `editMeta`, typowane odczyty, goły klucz → `slimetinker:` | `compat/Pdc.java` (+307) | Pakiety B, C1, G. Naprawia znikający stół i NPE. Przetestowane harnessem. |
| `PartValidation` + Tool/Armour Table bez NPE, zgodność wsteczna `PART_BINDING_*` / `PART_GAMBESON_*` | `utils/PartValidation.java`, `ToolTable`, `ArmourTable` | C2, C3 |
| `fits()` przed zużyciem składników | 4 stoły | A1–A4, P0 |
| `isToolExplosive` null-safe | `ItemUtils`, `SwappingStation` | D |
| Ticker Armour Table per blok | `ArmourTable` | E |
| Unikalne klucze RecipeType dummy | `Keys`, `Dummy*` | F |
| `/st cheat` (GUI ChestMenu, uformowane stacki) | `commands/CheatMenu.java`, `Commands.java` | Funkcja admina |
| i18n en+pl, `TinkerNameComposer`, resolver tekstu | `i18n/*`, `languages/en|pl` | J2 |
| README | `README.md` | J4 |
| Build na Java 27 → bytecode 21, `compileOnly` SF 5.3.3.8 | `build.gradle.kts` | Ładowanie na Paper 26.3. Uwagi w C. |

---

## C. Podejrzane regresje względem upstreamu

| # | Co | Celowe? | Ocena |
|---|---|---|---|
| **C1** | `compileOnly(files("../../server-test/plugins/Slimefun-5.3.3.8.jar"))` | Celowe lokalnie | **Regresja dla CI i każdego innego dewelopera.** Ścieżka poza repo, więc build w GitHub Actions i u kogokolwiek innego się nie uda. Upstream `development` (`0d969f0`) kompiluje na core 5.3.3.8 z repozytorium. **P1.** |
| **C2** | `implementation("com.github.Slimefun5:SlimefunMetrics:master-SNAPSHOT")` (JitPack) zamiast `githubImplementation("Slimefun5:SlimefunMetrics:v1.0.0")` | Raczej wpadka | Niepowtarzalny build (SNAPSHOT). Upstream celowo odszedł od JitPack (`cd8238f`, `c600460` „purge slimefun4”). Obecny JAR nie zawiera klas `slimefun4`/`slimefun5`/`mrCookieSlime` (sprawdzone `unzip -l`), więc dziś szkody nie ma. **P1.** |
| **C3** | `compileTestJava`/`test` wyłączone; śmieci „// Trigger CI”; zepsute wcięcia (`implementation("co.aikar…")`, `relocate("co.aikar.commands"…)`) | Wpadka | Kosmetyka, ale testy są martwe. P2. |
| **C4** | `balance.yml` usunięty | Wpadka (overlay) | Przywrócić. P2. |
| **C5** | `GuideCategoryListener` usunięty, `MainFlexGroup` przywrócony | Częściowo celowe (Cuboids sprzed `903a5dc`) | Skutki widoczne w logach (`DUMMY_ID`, brak kategorii). P2. |
| **C6** | `TinkersSmelteryMulti` + auto-budowa usunięte | Wpadka overlayu, ale nieszkodliwa | Upstream `development` sam to wycofał. Nie przywracać. P3. |
| **C7** | `TinkerItemResolver` → `TinkerItemTextResolver` + listener przepisujący itemy | Celowe (Cuboids) | Funkcjonalne. Architektura rozjeżdża się z upstreamem. P3. |
| **C8** | `en/items.yml` przebudowany (−8669/+4369) | Celowe (Cuboids) | Utrudni każdy merge i18n z upstreamu. P3. |
| **C9** | Brak wersji z `gradle.properties` (`sfCoreVersion` usunięty), wersja na sztywno `1.0.0-UNOFFICIAL` | Celowe | OK dla forka. |

---

## D. Linia Cuboids → `fix/paper26-audit-dec12` (dodatek)

Porównanie drzew Cuboids `91623fc` ↔ `HEAD 60a0dd8`:
- `src/`: **0 różnic**;
- `build.gradle.kts`, `README.md`, `languages/*`: **0 różnic**;
- różnice tylko w 15 plikach spoza kodu (`.github/*`, `CONTENT.md`, `renovate.json`, `images/logo/*`, `.gitignore`), które zostały z upstream `main`.

**Luki „było w Cuboids, brakuje w upstream-branch”: brak.** Wszystkie commity Cuboids są obecne w treści:

| Commit Cuboids | Opis |
|---|---|
| `595bb21` | PDC, `/sf cheat`, resolver tekstu |
| `00f5fe3` | README |
| `e8bd085` | usunięcie clutteru |
| `e0d358a`, `1f83150` | `/st cheat`, GUI |
| `887cc3c` | A1–A4 |
| `e926dc5` | B |
| `dc95ab9` | C1–C3 |
| `91623fc` | D–G, J |

Brakuje tylko **historii**: w upstream-branch jest to jeden squash-commit `60a0dd8`, bez osobnych commitów per pakiet.

Uwaga: `cuboids/before-1212` (`06589a2`) to merge PR #2 na stanie sprzed audytu (do `1f83150`). Nie zawiera niczego ponad `91623fc`.

---

## E. Rekomendowany plan

| Prio | Krok | Uwagi |
|---|---|---|
| **P0** | Nic do zrobienia. Poprawki P0 (A1–A4) są w branchu, a upstream ich **nie ma**. | Zgłosić upstreamowi PR do `development` z A1–A4, C2/C3, D, F. To realnie chroni graczy wszystkich serwerów. |
| **P1** | Build: zamienić `compileOnly(files("../../server-test/…"))` na zależność core 5.3.3.8 jak w `development` `0d969f0`. SlimefunMetrics wrócić na `githubImplementation("Slimefun5:SlimefunMetrics:v1.0.0")` albo relokowany moduł jak w `b4b073d`. | Bez tego CI w `4Fun-Cuboids/slimetinker` nie zbuduje brancha. |
| **P2** | Przywrócić `src/main/resources/balance.yml` z `origin/main`. | `git checkout origin/main -- src/main/resources/balance.yml` |
| **P2** | Cherry-pick z `development`: `a324d3a` (`DUMMY_ID`) i `3702041` (kategoria tooli i zbroi). Porównać `d05fa44` z J1. | Małe, a usuwają ostrzeżenia z logu startu. Spodziewane konflikty w `ItemGroups` / `Guide`. |
| **P2** | Decyzja strategiczna: **rebase pracy Cuboids na `origin/development`** zamiast na `main`. `development` jest 4 miesiące nowszy, ma core 5.3.3.8, i18n w 41 językach i smeltery w core. | Duża praca (konflikty w `Pdc`, `TinkerMaterial`, `Parts`, i18n). Wartość: przyszłe aktualizacje upstreamu bez overlayów. Przy rebase: zostawić PDC, `PartValidation` i A–G z HEAD, a i18n wziąć z `development`. |
| **P3** | Włączyć testy (`compileTestJava`/`test`), posprzątać `build.gradle.kts` (wcięcia, „Trigger CI”). | |
| **P3** | Nie przywracać `TinkersSmelteryMulti` z `main` (upstream sam to wycofał). | |
| — | Nie ruszać `fun/main`, nie force-pushować, nie wgrywać JAR-a bez testu na kopii serwera. | |
