# Zadanie: SlimeTinker — porządki niskiego priorytetu (pakiet J, P3)

Pakiet zbiorczy. Każda podsekcja (J1–J4) to osobny, niezależny commit lub diff. Rób je po kolei i po każdej pokaż diff.

Repozytorium: `ports/SlimeTinker`.
Ścieżki Java poniżej są względne do `src/main/java/io/github/sefiraat/slimetinker/`.

---

## J1 — receptury pokazowe wskazują niezarejestrowane przedmioty

**Kontekst.** Raport `plugins/Slimefun/checks/report-*.txt` oraz test `INT-02` z audytu wykazują 138 odwołań w recepturach SlimeTinker do ID, które nie są zarejestrowane w Slimefun:

| ID | Liczba odwołań |
|---|---|
| `PROP_HEAD` | 28 |
| `PROP_LINKS` | 28 |
| `PROP_PLATES` | 28 |
| `PROP_ROD` | 25 |
| `PROP_BINDING` | 9 |
| `PROP_GAMBESON` | 9 |
| `PART_BINDING_GENERAL_DISPLAY` | 7 |
| `PART_GAMBESON_GENERAL_DISPLAY` | 4 |

Te stacki są zdefiniowane jako `SlimefunItemStack`:
- `PROP_*` w `items/tinkermaterials/elements/MaterialTrait.java` (ok. linii 169–200), używane w `setup/Traits.java` przez `.setPartType(...)`;
- `PART_*_GENERAL_DISPLAY` w `items/Parts.java`.

Nigdy nie są rejestrowane jako `SlimefunItem`. W guide wyświetlają się, ale kliknięcie w nie nic nie daje, a Slimefun zgłasza je jako problemy.

**Do zrobienia.** Wybierz jedno rozwiązanie i uzasadnij wybór:
- **(a)** zarejestruj je jako ukryte przedmioty pokazowe: `new UnplaceableBlock(ItemGroups.DUMMY, STACK, RecipeType.NULL, new ItemStack[9])`, `setHidden(true)`, `register(plugin)`, raz przy starcie, przed rejestracją traitów i części;
- **(b)** jeśli to tylko ikony, zamień je w recepturach na zwykłe `ItemStack` bez ID Slimefun (`CustomItemStack` / `item()` z usuniętym `slimefun:slimefun_item`).

Preferowane jest **(a)**, bo zachowuje nazwy i lore z tłumaczeniami.

**Akceptacja.** Test `INT-02` daje PASS (0 odwołań do niezarejestrowanych ID). Raport `checks` nie zawiera już wpisów `needs PROP_* / *_GENERAL_DISPLAY, which is not registered`. Liczba przedmiotów SlimeTinker w logu startu rośnie o liczbę nowo zarejestrowanych.

---

## J2 — brakujące tłumaczenia nazw

**Kontekst.** Raport `checks`: dla każdego z 718 przedmiotów SlimeTinker jest wpis „has no name translation in 33 of 42 languages”. Pliki z tłumaczeniami są w `src/main/resources/languages/<lang>/items.yml` (istnieją: de, en, es, fr, it, nl, pl, pt-BR, ru, zh-CN).

Uwaga: na liście brakujących jest też `en`, co sugeruje, że część ID nie ma wpisu nawet po angielsku.

**Do zrobienia.**
1. Napisz skrypt w `audit/tools/` (np. Python, uruchamiany z `-I`), który:
   - porówna listę ID z `audit/results/build-jar/slimetinker-item-ids.txt` z kluczami w `languages/en/items.yml` i `languages/pl/items.yml`;
   - wypisze brakujące ID.
2. Uzupełnij **tylko `en` i `pl`**. Dla per-materiałowych części (`PART_HEAD_PICKIRON` itd.) sprawdź, czy istnieje mechanizm wzorców lub kompozycji (`i18n/TinkerNameComposer.java`). Jeśli tak, nie dopisuj setek ręcznych wpisów, tylko opisz, jak działa kompozycja.
3. Pozostałe języki: tylko raport w podsumowaniu, bez masowego generowania tłumaczeń maszynowych.

**Akceptacja.** Skrypt pokazuje 0 brakujących ID dla `en` i `pl` (albo uzasadnione wyjątki obsługiwane przez kompozycję). Liczba wpisów `item-name` w raporcie `checks` dla en/pl spada.

---

## J3 — Repair Bench zużywa kit na nieuszkodzonym narzędziu

**Kontekst.** `items/workstations/repairbench/RepairBench.java`, metoda `craft(...)`: nie sprawdza, czy przedmiot jest uszkodzony. Naprawa narzędzia z `damage == 0` i tak zużywa repair kit. Wynik z analizy kodu, nie z testu w grze.

**Warunek wstępny:** pakiet A3 (sprawdzenie `fits()`). Ten sam plik, więc nie cofaj jego zmian.

**Do zrobienia.** Przed naprawą: jeśli `item.getItemMeta() instanceof Damageable d && d.getDamage() == 0`, wyślij `ThemeUtils.WARNING + "This item is not damaged."` i zrób `return`, bez zużycia czegokolwiek.

**Akceptacja.**
- Naprawa nieuszkodzonego toola: komunikat, ilość kitu bez zmian, tool zostaje w slocie wejściowym.
- Testy `REP-01`, `REP-02` i `REP-03` nadal PASS.

---

## J4 — README niezgodne z kodem

**Kontekst.** `ports/SlimeTinker/README.md` twierdzi, że `/sf cheat` daje „surowy template **bez** PDC”. W kodzie `PartTemplate.getItem()` i `ToolTemplate.getItem()` są nadpisane i stemplują PDC: części domyślnie IRON (binding i gambeson STRING), toole Iron-String-Iron. Audyt (`PDC-05`, `PDC-06c`) potwierdza, że cheat daje sformowane przedmioty.

Plik ma też zepsute kodowanie polskich znaków (mojibake, np. `OryginaĹ‚`).

**Do zrobienia.**
1. Przekoduj `README.md` do poprawnego UTF-8 (polskie znaki).
2. Popraw sekcję `/sf cheat` vs `/st cheat` zgodnie z rzeczywistym zachowaniem.
3. Dodaj krótką sekcję „Znane problemy / audyt 12.12.2026” z odnośnikiem do `audit/RAPORT-AUDYT.md`, poza repozytorium (opisz ścieżkę słownie).

**Akceptacja.** README czyta się poprawnie, a opis cheatów zgadza się z kodem.

---

## Zasady (wszystkie podsekcje)

- Nie wgrywaj na produkcję ani do `server-test/` bez zgody. Nie commituj ani nie pushuj bez polecenia.
- Nie zmieniaj kluczy PDC, walidacji stołów ani `Pdc.java` (inne pakiety).
- Każda podsekcja ma osobny diff i krótkie podsumowanie.
