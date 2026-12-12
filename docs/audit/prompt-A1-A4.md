# Zadanie: SlimeTinker — naprawa utraty przedmiotów przy zajętym slocie wyjściowym (A1–A4, P0)

## Kontekst

Repozytorium: `ports/SlimeTinker` (port SlimeTinker dla Slimefun 5.3.3.8 i Paper 26.3).
Ścieżki poniżej są względne do `src/main/java/io/github/sefiraat/slimetinker/items/workstations/`.

Audyt na żywym Paper 26.3 potwierdził błąd P0, czyli utratę przedmiotów gracza. Cztery stoły wywołują `blockMenu.pushItem(wynik, OUTPUT_SLOT)` i ignorują jego wartość zwrotną (nadmiar, który się nie zmieścił). Potem bezwarunkowo zmniejszają ilość składników.

Gdy slot wyjściowy jest zajęty, wynik przepada, a składniki są zużyte. Narzędzia i zbroje mają max stack 1, więc wystarczy, że w wyjściu leży poprzedni wynik albo dowolny inny przedmiot. Na Repair Bench i Swapping Station gracz traci wtedy cały swój wylevelowany tool lub zbroję.

Poprawny wzorzec jest już w projekcie, w `modificationstation/ModificationStation.java` (ok. linii 111):

```java
if (!blockMenu.fits(newTool, OUTPUT_SLOT)) {
    player.sendMessage(ThemeUtils.WARNING + "Clear the output slot first");
    return;
}
```

## Do zrobienia

W każdym z czterech miejsc zachowaj tę kolejność:

1. Zbuduj wynik i przypisz go do zmiennej.
2. Sprawdź `blockMenu.fits(wynik, OUTPUT_SLOT)`. Jeśli nie pasuje, wyślij komunikat `ThemeUtils.WARNING + "Clear the output slot first"` i zrób `return`. Nie zużywaj niczego.
3. `blockMenu.pushItem(wynik, OUTPUT_SLOT)`.
4. Dopiero teraz zmniejsz ilość składników.

### A1 — `tooltable/ToolTable.java`, metoda `craft(BlockMenu, Player)` (ok. linii 208–211)

Obecny kod:

```java
blockMenu.pushItem(getTool(head, binding, rod).clone(), OUTPUT_SLOT);
blockMenu.getItemInSlot(INPUT_HEAD).setAmount(... - 1);
blockMenu.getItemInSlot(INPUT_BINDING).setAmount(... - 1);
blockMenu.getItemInSlot(INPUT_ROD).setAmount(... - 1);
```

Wynik `getTool(...).clone()` przypisz do zmiennej `tool`. Przed `pushItem` dodaj sprawdzenie `fits`.

### A2 — `armourtable/ArmourTable.java`, metoda `craft(BlockMenu, Player)` (ok. linii 170–173)

Analogicznie do A1. Wynik `getTool(plates, gambeson, links).clone()` przypisz do zmiennej i dodaj sprawdzenie `fits` przed `pushItem`.

### A3 — `repairbench/RepairBench.java`, metoda `craft(BlockMenu, Player)` (ok. linii 66–77)

1. Zostaw `newItem = item.clone()`, `repairBenchEasyFix` i `repairItemStack(newItem, fixAll)` bez zmian.
2. Przed `pushItem(newItem, OUTPUT_SLOT)` dodaj sprawdzenie `fits` z `return`. W tym przypadku nie wolno zmniejszyć ani toola, ani kitu.
3. Logikę `freeFix` (Craftsman) zostaw bez zmian.

### A4 — `swappingstation/SwappingStation.java`, metody `swapTool(...)` (ok. linii 118–120) i `swapArmour(...)` (ok. linii 158–160)

1. W obu metodach dodaj sprawdzenie `fits(newTool / newArmour, OUTPUT_SLOT)` przed `pushItem`.
2. Komunikat i `return` jak wyżej. Nie zmniejszaj `INPUT_ITEM` ani `INPUT_PART`.
3. W `swapTool` sprawdzenie ma stać po zbudowaniu `newTool`, czyli po `setItemMeta`, `rebuildTinkerLore` i `rebuildTinkerName`, a przed `pushItem`.

## Czego NIE zmieniać (osobne zadania, nie mieszać)

- Walidacji części, `validateClass` / `validateBinder` / `validateGambeson` ani NPE w `getTool` (to zadania C2/C3).
- Pliku `compat/Pdc.java`, `TinkerMaterial.java` ani niczego związanego z PDC (zadania B, C1, G).
- Pola `menu` i tickera w `ArmourTable` (zadanie E).
- `ItemUtils.isToolExplosive` (zadanie D).
- Logiki `onBreak`, dropów ani slotów GUI.
- Formatowania, importów ani nazw w innych miejscach plików. Diff ma być minimalny: tylko te 4 pliki i tylko opisane miejsca.

## Kryteria akceptacji

Projekt się buduje (`./gradlew shadowJar`), a artefakt powstaje w `build/libs/SlimeTinker-1.0.0-UNOFFICIAL.jar`.

Zachowanie dla każdego z 4 stołów:

| Scenariusz | Oczekiwany wynik |
|---|---|
| Pusty slot wyjściowy, poprawne składniki | Jeden wynik w wyjściu, każdy składnik zmniejszony dokładnie o 1. Bez zmian względem obecnego zachowania. |
| W wyjściu leży poprzedni wynik albo inny przedmiot (np. 64 dirt) | Komunikat „Clear the output slot first”. Ilości wszystkich składników bez zmian, przedmiot w wyjściu bez zmian. |
| Po opróżnieniu wyjścia kolejne kliknięcie | Craft się udaje. |

Testy z audytu (wtyczka `audit/harness/STAudit`, wyniki w `audit/results/`):

- Mają przejść z FAIL na PASS: `CRAFT-11`, `CRAFT-12`, `ARM-02`, `REP-02`, `SWAP-02`.
- Mają nadal przechodzić: `CRAFT-10`, `CRAFT-13`, `CRAFT-14`, `CRAFT-15`, `ARM-01a/b`, `REP-01`, `REP-03`, `SWAP-01`.

## Zasady

- Nie wgrywaj JAR-a na produkcję ani do `server-test/` bez zgody. Testuj na kopii serwera.
- Nie commituj ani nie pushuj bez polecenia.
- Na końcu pokaż diff tych 4 plików i krótko opisz, co zmieniłeś w każdym miejscu.
