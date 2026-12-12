# Zadanie: SlimeTinker — binding i gambeson z Tinker's Workbench bez PDC (pakiet B, P1)

## Kontekst

Repozytorium: `ports/SlimeTinker` (port SlimeTinker dla Slimefun 5.3.3.8 i Paper 26.3).
Ścieżki poniżej są względne do `src/main/java/io/github/sefiraat/slimetinker/`.

Audyt na żywym Paper 26.3 potwierdził następujący łańcuch zdarzeń:

1. W Slimefun 5 `SlimefunItemStack` **nie jest** `ItemStack`. To wrapper z prywatnym polem `ItemStack delegate`. Nie jest też `ItemMeta` ani `PersistentDataHolder`.
2. `compat/Pdc.java`, w metodach `container(Object)` i `write(Object, Consumer)`, obsługuje tylko `ItemMeta`, `PersistentDataHolder` i `ItemStack`. Dla `SlimefunItemStack` `container()` zwraca `null`, a `write()` **po cichu nic nie robi**.
3. `items/tinkermaterials/TinkerMaterial.java` w helperach `headStack`, `bindingStack`, `rodStack`, `platesStack`, `gambesonStack`, `linksStack` i `repairStack` (ok. linii 457–562) woła `Pdc.setString(i, Keys.PART_MATERIAL…)` i `Pdc.setString(i, Keys.PART_CLASS…)`, gdzie `i` to `SlimefunItemStack`. Te zapisy giną.
4. Konstruktor `SlimefunItem` robi `itemStackTemplate = item.item()`, czyli kopię `delegate`. `getRecipeOutput()` zwraca tę kopię, jeśli nie ustawiono `recipeOutput`.
5. Tinker's Workbench (InfinityLib `CraftingBlock`) daje graczowi `recipe.output`, czyli `getRecipeOutput()`. Binding i gambeson z Workbencha mają więc tylko `slimefun:slimefun_item`, a nie mają `slimetinker:st_class` ani `slimetinker:st_material`.
6. `ToolTable.validateBinder` akceptuje taki binding po ID (`PART_BINDING_*`). Potem `getTool` → `TinkerMaterialManager.getById(null).getColor()` rzuca `NullPointerException`. Skutek: w survivalu nie da się zrobić żadnego narzędzia.

Wynik z audytu dla `PART_BINDING_STRING.getRecipeOutput()`: PDC = `{slimefun:slimefun_item=PART_BINDING_STRING}`, brak `st_class` i `st_material`. Ścieżka `/sf cheat` (`PartTemplate.getItem()`) działa, bo stempluje PDC na prawdziwym `ItemStack`.

API `SlimefunItemStack` w SF 5.3.3.8 (`io.github.thebusybiscuit.slimefun5.api.items.SlimefunItemStack`):

| Metoda | Zachowanie |
|---|---|
| `ItemStack item()` | zwraca `delegate.clone()` (kopia, więc zapis do niej nic nie da) |
| `ItemMeta getItemMeta()` | zwraca `delegate.getItemMeta()` (kopia meta) |
| `boolean editMeta(Consumer<? super ItemMeta>)` | wywołuje refleksyjnie Paperowe `delegate.editMeta(...)` i zwraca `true` przy sukcesie |

## Do zrobienia

### 1. `compat/Pdc.java` — obsłuż `SlimefunItemStack`

**Zapis.** W `write(Object holder, Consumer<PersistentDataContainer> writer)` dodaj gałąź:
- jeśli `holder instanceof SlimefunItemStack sfis`, wywołaj `sfis.editMeta(meta -> writer.accept(meta.getPersistentDataContainer()))`;
- jeśli `editMeta` zwróci `false`, **nie zgub tego po cichu**. Zaloguj ostrzeżenie przez `SlimeTinker.getInstance().getLogger().warning(...)` (z null-checkiem instancji) albo rzuć `IllegalStateException`. Wybierz ostrzeżenie, jeśli wywołanie może nastąpić w statycznym inicjalizatorze.

**Odczyt.** W `container(Object)` i w gałęziach odczytu (`getString`, `getInt`, `getLong`, `getDouble`, `getBoolean`, `hasInt`) obsłuż `SlimefunItemStack`: czytaj z `sfis.getItemMeta().getPersistentDataContainer()`, z null-checkiem meta.

Najprościej jest dodać jedną pomocniczą metodę `private static ItemMeta metaOf(Object h)`, która obsłuży `ItemStack` i `SlimefunItemStack`, i użyć jej we wszystkich getterach. Nie zmieniaj semantyki pozostałych typów.

Import: `io.github.thebusybiscuit.slimefun5.api.items.SlimefunItemStack`. JAR Slimefun jest `compileOnly`, więc to jest bezpieczne.

### 2. Sprawdź, że template łapie PDC

Helpery w `TinkerMaterial` zapisują PDC na `SlimefunItemStack` **przed** przekazaniem go do konstruktora `PartTemplate` (wywołanie jest inline w argumentach). Po kroku 1 `itemStackTemplate`, a więc też `getRecipeOutput()`, powinien zawierać PDC.

Jeśli w jakimś miejscu stack jest tworzony po rejestracji, przenieś zapis przed konstruktor.

**Nie dodawaj** `setRecipeOutput(...)`, chyba że po kroku 1 test z sekcji „Kryteria akceptacji” nadal pokazuje brak PDC w `getRecipeOutput()`. Wtedy dla binder i gambeson w `TinkerMaterial.registerParts()` ustaw:

```java
binder.setRecipeOutput(binder.getStack(this.id, Ids.BINDING, null, getColor()));
```

i analogicznie dla gambesonu (`Ids.GAMBESON`).

### 3. `PART_TYPE` dla głowic i płyt (spójność)

`headStack(name, type, …)` i `platesStack(name, type, …)` zapisują tylko klasę i materiał. Dopisz:

```java
Pdc.setString(i, Keys.PART_TYPE.toString(), type);
```

Wartości `type` przekazywane w `registerParts()` to `"SWORD"`, `"HOE"`, `"AXE"`, `"PICK"`, `"SHOVEL"`, `"HELMET"`, `"CHESTPLATE"`, `"LEGGINGS"` i `"BOOTS"`. Są identyczne z `Ids.SWORD`, `Ids.HOE`, `Ids.AXE`, `Ids.PICKAXE`, `Ids.SHOVEL`, `Ids.HELMET`, `Ids.CHESTPLATE`, `Ids.LEGGINGS` i `Ids.BOOTS`. Upewnij się, że to wciąż prawda. Jeśli nie, zmapuj je na stałe z `Ids`.

## Czego NIE zmieniać (osobne zadania)

- `ToolTable` / `ArmourTable`: walidacji, fallbacku po ID, `getTool` (zadania C2/C3). Fallback po ID **musi zostać**, bo gracze mogą mieć w ekwipunku stare bindingi bez PDC.
- Logiki `Pdc.bukkitKey` i namespace (zadanie G) ani bezpiecznego odczytu przy złym typie danych (zadanie C1).
- Sprawdzeń `fits()` w stołach (zadania A1–A4).
- Kluczy w `utils/Keys.java`.

## Kryteria akceptacji

Projekt się buduje (`./gradlew shadowJar`).

Na serwerze testowym (kopia, nie produkcja):

| Sprawdzenie | Oczekiwany wynik |
|---|---|
| `SlimefunItem.getById("PART_BINDING_STRING").getRecipeOutput()` | ma `slimetinker:st_class=BINDING` i `slimetinker:st_material=STRING` (typ STRING) |
| `PART_GAMBESON_STRING.getRecipeOutput()` | `st_class=GAMBESON`, `st_material=STRING` |
| `PART_HEAD_PICKIRON.getRecipeOutput()` | `st_class=HEAD`, `st_material=IRON`, `st_type=PICK` |
| Craft bindingu w Tinker's Workbench (5× string w X), potem `/st inspect` | widać `PART_CLASS=BINDING PART_MATERIAL=STRING` |
| Tool Table: głowica i rod z Smeltery plus binding z Workbencha | powstaje narzędzie z `st_material_binder=STRING`, bez wyjątku w konsoli |
| Konsola przy starcie | brak nowych WARN/ERROR od SlimeTinker (w szczególności brak ostrzeżenia z nowej gałęzi `editMeta`) |

Testy z audytu (wtyczka `audit/harness/STAudit`, wyniki w `audit/results/`):

- Mają przejść z FAIL na PASS: `PDC-04e`, `PDC-06a`, `PDC-06b`, `CRAFT-03r` (oba wpisy), `REG-01w`.
- Mają nadal przechodzić: `PDC-01`, `PDC-03`, `PDC-04a/b/c`, `PDC-05`, `PDC-06c`, `CRAFT-01/02/04a/04b/05`, `REG-01`, `REG-02` (oprócz wariantu INTEGER, który należy do C1), `PERS-*`.

## Zasady

- Nie wgrywaj JAR-a na produkcję ani do `server-test/` bez zgody. Testuj na kopii serwera.
- Nie commituj ani nie pushuj bez polecenia.
- Diff ma być minimalny: `compat/Pdc.java` i `items/tinkermaterials/TinkerMaterial.java` (plus `TinkerMaterial.registerParts`, tylko jeśli potrzebny jest fallback z kroku 2).
- Na końcu pokaż diff i zapisz, czy fallback `setRecipeOutput` był potrzebny (i dlaczego).
