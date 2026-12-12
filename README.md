# SlimeTinker — Paper 26.3 + Slimefun 5

Port addonu **SlimeTinker** (Tinker's Construct w Slimefunie) na **Paper 26.3** i **Slimefun 5.3.3.x** dla serwerów Mercaria / Cuboids.

Oryginał: [Sefiraat/SlimeTinker](https://github.com/Sefiraat/SlimeTinker) · baza SF5: [Slimefun5/SlimeTinker](https://github.com/Slimefun5/SlimeTinker)

## Szybki start

1. Pobierz `SlimeTinker-1.0.0-UNOFFICIAL.jar` z wydania [**v1.0.0-audit-2026-12-12**](https://github.com/4Fun-Cuboids/slimetinker/releases/tag/v1.0.0-audit-2026-12-12). MD5: `ffb3bc3fc731a3fe9ae367b41e5e64ac`.
2. Zatrzymaj serwer i zrób kopię `plugins/` oraz świata.
3. Usuń z `plugins/` **wszystkie** inne JAR-y SlimeTinker i wgraj nowy.
4. Uruchom serwer. W logu powinno być `Enabling SlimeTinker v1.0.0-UNOFFICIAL` bez `ERROR`.

| Wymaganie | Wersja |
|---|---|
| Serwer | Paper 26.3 |
| Slimefun | 5.3.3 lub 5.3.3.8 (przetestowane oba) |
| Java | 25+ |

## Branche

| Branch | Do czego |
|---|---|
| **`main`** | Wersja na serwer: kod z wydania, z osobnym commitem na każdą poprawkę. |
| `port/paper26-dev-fixes` | Te same poprawki na nowszym upstream `development`. **Wymaga Slimefun 5.3.3.8**, na 5.3.3 się nie włączy. |
| `port/paper26-on-development` | Wersja robocza portu (w toku). |
| `before-1212` | Stan sprzed zmian z 12.12.2026, baza przeglądu w PR #2. |

## Co zostało naprawione

Szczegóły w [docs/audit/RAPORT-AUDYT.md](docs/audit/RAPORT-AUDYT.md).

| Problem na Paper 26 / SF 5.3 | Naprawa |
|---|---|
| Stół „nie widział” części, bo dane PDC lądowały w złym namespace albo były po cichu odrzucane | `compat/Pdc.java` (klucze w `slimetinker:`, małe litery, odczyt odporny na zły typ) |
| Wiązanie i gambeson z Workbencha bez danych części: NPE w podglądzie, a Slimefun **usuwał stół** | PDC zapisywane na `SlimefunItemStack` przez `editMeta` (pakiet B) |
| Zajęte wyjście: stół, Repair Bench i Swapping Station **zjadały części / narzędzie** | Sprawdzenie `fits()` przed zużyciem (A1–A4) |
| Uszkodzona lub niepełna część: wyjątek zamiast odrzucenia | `utils/PartValidation.java`. Stare wiązania bez PDC są rozpoznawane po ID (C1–C3). |
| NPE w Swapping Station dla narzędzia bez ID Slimefun | D |
| Podgląd działał tylko w ostatnio załadowanym Armour Table | E |
| Kilka stacji w guide z tym samym kluczem | F |
| `/sf cheat` dawał bezużyteczne szablony | `getItem()` szablonów zwraca uformowane przedmioty. Dodatkowo `/st cheat` z GUI. |
| Nazwy itemów jako surowe ID | `TinkerItemTextResolver` + `languages/en|pl/items.yml` |

## Komendy

| Komenda | Opis |
|---|---|
| `/st cheat` | GUI do pobierania uformowanych przedmiotów Tinkera |
| `/st cheat <id> [ilość]` | Przedmiot po ID |
| `/st cheat tool\|parts\|armour …` | Gotowe narzędzie, części albo zbroja (domyślnie Iron-String-Iron) |
| `/st inspect` | Zrzut danych PDC trzymanego przedmiotu |

Aliasy: `/slimetinker`, `/st`, `/tinker`.

## Build

```bash
./gradlew shadowJar
```

Wynik: `build/libs/SlimeTinker-1.0.0-UNOFFICIAL.jar`.

`build.gradle.kts` kompiluje się na lokalnym `Slimefun-5.3.3.8.jar` (`compileOnly(files("../../server-test/plugins/..."))`). Popraw tę ścieżkę pod swój układ katalogów. Gradle uruchamiaj na JDK 27, bytecode jest w wersji 21.

## Dokumentacja

- [docs/audit/](docs/audit/) — raport audytu, porównanie z upstreamem, opisy pakietów poprawek A–J, wtyczka testowa `STAudit` i wyniki testów.

## Autorzy

- Oryginalny addon: **Sefiraat**
- Port SF5: **Slimefun5/SlimeTinker**
- Poprawki dla Paper 26 i SF 5.3.3: **Cuboids / Mercaria**
