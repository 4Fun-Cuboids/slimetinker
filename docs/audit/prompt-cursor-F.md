# Zadanie: SlimeTinker — unikalne klucze RecipeType (pakiet F, P2)

## Kontekst

Repozytorium: `ports/SlimeTinker`.
Ścieżki poniżej są względne do `src/main/java/io/github/sefiraat/slimetinker/`.

Audyt na żywym serwerze (testy `PDC-02`, `INT-01`) wykrył, że kilka „stacji” w guide Slimefun ma ten sam klucz `RecipeType`. Slimefun traktuje je więc jak jedną stację: guide pokazuje złą ikonę stacji i łączy listy receptur.

| Klucz | Używany przez |
|---|---|
| `slimetinker:dummy-table` | `DummyToolTable.TYPE`, `DummyArmourTable.TYPE`, `DummyModificationStation.TYPE` |
| `slimetinker:dummy-smeltery-alloy` | `DummySmelteryAlloy.TYPE`, `DummySmelteryMulti.TYPE`, `DummySmelteryTrait.TYPE` |

Przyczyny w kodzie:
- `utils/Keys.java`: `WS_DUMMY_ARMOUR_TABLE = create("dummy-table")`, czyli ten sam klucz co `WS_DUMMY_TOOL_TABLE`;
- `items/workstations/modificationstation/DummyModificationStation.java`: używa `Keys.WS_DUMMY_TOOL_TABLE`;
- `items/workstations/smeltery/DummySmelteryMulti.java` i `DummySmelteryTrait.java`: używają `Keys.WS_DUMMY_SMELTERY_A`.

Dodatkowo `items/Guide.java` (ok. linii 288–291) rejestruje szablony zbroi `HELM`, `CHEST`, `LEG` i `BOOT` z `DummyToolTable.TYPE` zamiast `DummyArmourTable.TYPE`.

## Do zrobienia

1. W `utils/Keys.java`:
   - zmień `WS_DUMMY_ARMOUR_TABLE` na `create("dummy-armour-table")`;
   - dodaj `WS_DUMMY_MOD_STATION = create("dummy-mod-station")`;
   - dodaj `WS_DUMMY_SMELTERY_MULTI = create("dummy-smeltery-multi")`;
   - dodaj `WS_DUMMY_SMELTERY_TRAIT = create("dummy-smeltery-trait")`.

   Klucze mają być małymi literami, z `-`, w namespace `slimetinker`. `create()` już to zapewnia.
2. `DummyModificationStation.TYPE` ma używać `Keys.WS_DUMMY_MOD_STATION`.
3. `DummySmelteryMulti.TYPE` ma używać `Keys.WS_DUMMY_SMELTERY_MULTI`, a `DummySmelteryTrait.TYPE` ma używać `Keys.WS_DUMMY_SMELTERY_TRAIT`.
4. W `items/Guide.java` zmień `HELM`, `CHEST`, `LEG` i `BOOT` (`ArmourTemplate`) na `DummyArmourTable.TYPE`. Upewnij się, że import istnieje.
5. Sprawdź `grep`-iem, czy któryś z tych kluczy nie jest używany gdzie indziej jako string, np. w plikach `languages/*/*.yml` albo w porównaniach `getKey().equals(...)`. Jeśli tak, zaktualizuj te miejsca. Tłumaczenia nazw stacji, jeśli istnieją pod starymi kluczami, przenieś też na nowe.

## Uwagi o kompatybilności

- Klucze `RecipeType` służą tylko do wyświetlania w guide. Nie są zapisywane w danych graczy, bloków ani przedmiotów, więc zmiana nie wymaga migracji.
- Klucz `dummy-table` zostaje dla Tool Table, więc zmiana nie dotyka toolów.

## Czego NIE zmieniać

- Kluczy PDC w `Keys.java` (`ST_*`, `PART_*`, `TOOL_INFO_*` itd.). Są zapisane na przedmiotach graczy i zmiana zgubiłaby dane.
- `Pdc.java`, stołów i walidacji.

## Kryteria akceptacji

- Projekt się buduje (`./gradlew shadowJar`).
- Testy `PDC-02` i `INT-01` z `audit/harness/STAudit` przechodzą z FAIL na PASS.
- `PDC-01` nadal PASS (wszystkie klucze poprawne dla Paper i w namespace `slimetinker`).
- W guide na kopii serwera:
  - receptury toolów pokazują Tool Table;
  - receptury zbroi pokazują Armour Table;
  - modyfikatory pokazują Modification Station;
  - Smeltery Core pokazuje swoją „multiblock” stację;
  - traity i stopy mają osobne stacje.
- Brak nowych WARN/ERROR przy starcie.

## Zasady

- Nie wgrywaj na produkcję ani do `server-test/` bez zgody. Nie commituj ani nie pushuj bez polecenia.
- Pliki w diffie: `Keys.java`, `DummyModificationStation.java`, `DummySmelteryMulti.java`, `DummySmelteryTrait.java`, `Guide.java` (plus ewentualne pliki językowe). Na końcu pokaż diff.
