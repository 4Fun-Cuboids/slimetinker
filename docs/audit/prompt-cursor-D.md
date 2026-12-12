# Zadanie: SlimeTinker — `isToolExplosive` bez NPE (pakiet D, P2)

## Kontekst

Repozytorium: `ports/SlimeTinker` (Slimefun 5.3.3.8, Paper 26.3).
Ścieżki poniżej są względne do `src/main/java/io/github/sefiraat/slimetinker/`.

Audyt (test `SWAP-03`) potwierdził błąd na żywym serwerze. Gdy w Swapping Station leży tool, który nie ma `slimefun:slimefun_item` w PDC, a część zmienia jego „wybuchowość”, leci:

```
NullPointerException: Cannot invoke "String.contains(java.lang.CharSequence)" because "sID" is null
```

Miejsca w kodzie:

1. **`utils/ItemUtils.java`, `isToolExplosive(ItemMeta im)` (ok. linii 740–744):**

   ```java
   String sfIDKey = new NamespacedKey(Slimefun.instance(), "slimefun_item").toString();
   String sID = Pdc.getString(im, sfIDKey);
   return sID.contains("_EXP");   // NPE gdy sID == null
   ```

   Ta sama metoda dla `ItemStack` (ok. linii 736) woła `itemStack.getItemMeta()` bez null-checka.

2. **`items/workstations/swappingstation/SwappingStation.java`, `checkAndChangeExplosiveness(...)` (ok. linii 172–186):** ten sam odczyt `sID`. Przy `sID == null` gałąź „make explosive” zapisze do PDC `"null_EXP"`, a gałąź odwrotna rzuci NPE na `sID.replace(...)`.

## Do zrobienia

1. **`ItemUtils.isToolExplosive(ItemMeta im)`:** `im == null` daje `false`, `sID == null` daje `false`, w pozostałych przypadkach `sID.contains("_EXP")`.
2. **`ItemUtils.isToolExplosive(ItemStack)`:** `itemStack == null || !itemStack.hasItemMeta()` daje `false`.
3. **`SwappingStation.checkAndChangeExplosiveness`:** jeśli `sID == null`, **nie zmieniaj ID** (wyjdź z metody). Taki tool nie jest prawidłowym toolem Slimefun, a zgadywanie ID mogłoby wyprodukować nieistniejący przedmiot. Logikę dla niepustego `sID` zostaw bez zmian.
4. **Opcjonalnie** (jeśli w tym samym pliku): zamiast budować klucz przez `new NamespacedKey(Slimefun.instance(), "slimefun_item")`, użyj `Slimefun.getItemDataService().getItemData(im)`, które zwraca `Optional<String>`. To oficjalne API Slimefun. Jeśli to zmieniasz, zrób to w obu miejscach spójnie.

Wywołania `isToolExplosive(String, String)` w `CheatMenu` i `Commands` dotyczą innej przeciążonej wersji metody i nie wymagają zmian.

## Czego NIE zmieniać

- `compat/Pdc.java` (pakiety B, C1, G).
- Sprawdzeń `fits()` w `SwappingStation` (pakiet A4). Mają zostać.
- Walidacji części w stołach (C2/C3).

## Kryteria akceptacji

- Projekt się buduje (`./gradlew shadowJar`).
- Test `SWAP-03` z `audit/harness/STAudit` przechodzi z FAIL na PASS: brak wyjątku, a tool bez SF ID nie dostaje ID `null_EXP`.
- Nadal przechodzą `SWAP-01` (zamiana głowicy IRON na GOLD) i `SWAP-02` (jeśli A4 już wdrożone).
- Na kopii serwera: zamiana głowicy na `REINFORCED_ALLOY` na zwykłym toolu daje ID `TOOL_PICKAXE_EXP`, a z powrotem na IRON daje `TOOL_PICKAXE`. Bez wyjątków w konsoli.

## Zasady

- Nie wgrywaj na produkcję ani do `server-test/` bez zgody. Nie commituj ani nie pushuj bez polecenia.
- Pliki w diffie: `utils/ItemUtils.java`, `items/workstations/swappingstation/SwappingStation.java`. Na końcu pokaż diff.
