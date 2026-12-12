# Zadanie: SlimeTinker — odporna walidacja części (pakiety C1–C3, P2)

## Warunki wstępne

Zrób to **po** pakietach A1–A4 (sprawdzenia `fits()` w stołach) i B (PDC na `SlimefunItemStack`).

C2 i C3 zmieniają te same pliki co A1 i A2 (`ToolTable.java`, `ArmourTable.java`). Pracuj na wersji, która ma już A i B, i nie cofaj ich zmian.

## Kontekst

Repozytorium: `ports/SlimeTinker` (Slimefun 5.3.3.8, Paper 26.3).
Ścieżki poniżej są względne do `src/main/java/io/github/sefiraat/slimetinker/`.

Audyt na żywym Paper 26.3 wykazał, że uszkodzone lub niepełne części powodują wyjątki zamiast zostać odrzucone:

| Test | Przypadek | Obecny wynik |
|---|---|---|
| `REG-02 INTEGER` | `slimetinker:st_class` zapisany jako INTEGER | `Pdc.getString` rzuca `IllegalArgumentException: The found tag instance (IntTag) cannot store String` |
| `REG-03` / `CRAFT-16` | głowica z `st_class=HEAD`, ale bez `st_type` | walidacja przepuszcza, `getTool` → NPE w `switch` na `null` |
| `REG-04` | binding rozpoznany tylko po ID `PART_BINDING_*`, bez PDC | walidacja przepuszcza, `getTool` → NPE `TinkerMaterialManager.getById(null).getColor()` |
| `REG-05` | `st_material=NOT_A_MATERIAL` | walidacja przepuszcza, `getTool` → NPE `getById(...)` zwraca `null` |

Wyjątek leci z handlera kliknięcia `craft()`. W `previewCraft()` (ticker) powtarza się co tick, dopóki ktoś ma otwarte GUI stołu.

---

## C1 — `compat/Pdc.java`: odczyt odporny na zły typ danych

Obecnie gettery (`getString`, `getInt`, `getLong`, `getDouble`, `getBoolean`) robią `pdc.get(key, TYPE)` bez sprawdzenia typu. Paper rzuca `IllegalArgumentException`, gdy tag ma inny typ.

Zmiana:
- W każdym getterze najpierw `pdc.has(key, TYPE)`. Na Paper 26.3 zwraca `true` tylko przy zgodnym typie. Dopiero potem `get`. Przy niezgodności zwróć `null` albo wartość domyślną, tak jak przy braku klucza.
- Dodatkowo owiń `get` w `try { … } catch (IllegalArgumentException e) { return def; }` jako zabezpieczenie przed innymi implementacjami.
- Najlepiej zrób jedną prywatną metodę generyczną `private static <T> T read(PersistentDataContainer pdc, NamespacedKey key, PersistentDataType<?, T> type)` i użyj jej we wszystkich getterach. Gałęzie dla `ItemStack`, `ItemMeta`, `PersistentDataHolder` i `SlimefunItemStack` (z pakietu B) mają zostać.
- `hasString` / `hasInt` mają zwracać `false` przy złym typie, bez wyjątku.

**Nie zmieniaj** `bukkitKey`, normalizacji kluczy ani zapisu (to zadania G i B).

---

## Wspólny helper dla C2 i C3: nowa klasa `utils/PartValidation.java`

Żeby nie dublować logiki w dwóch stołach, utwórz klasę narzędziową (`final`, prywatny konstruktor):

```java
/** Zwraca materiał części, jeśli przedmiot jest poprawną częścią klasy expectedClass, inaczej null. */
@Nullable static String material(@Nullable ItemStack item, String expectedClass)

/** Zwraca typ części (np. "PICK", "HELMET"), jeśli jest jednym z dozwolonych, inaczej null. */
@Nullable static String type(@Nullable ItemStack item, Set<String> allowed)
```

Reguły dla `material(...)`:

1. Gdy `item == null` albo `!item.hasItemMeta()`, zwróć `null`.
2. `Pdc.getString(item, Keys.PART_CLASS.toString())` musi być równe `expectedClass`.
3. `mat = Pdc.getString(item, Keys.PART_MATERIAL.toString())` musi spełniać `TinkerMaterialManager.getById(mat) != null`.
4. **Ścieżka zgodności wstecznej** tylko dla `Ids.BINDING` i `Ids.GAMBESON`. Gracze mają w ekwipunku stare bindingi i gambesony z Workbencha bez PDC (sprzed pakietu B). Jeśli w PDC brak klasy i materiału:
   - weź ID Slimefun: `io.github.mooy1.infinitylib.common.StackUtils.getId(item)`, wzorzec jak w obecnym `ToolTable.validateBinder`;
   - dla BINDING prefiks to `"PART_BINDING_"`, dla GAMBESON `"PART_GAMBESON_"`;
   - `mat` = reszta ID po prefiksie, np. `PART_BINDING_DAMASCUS_STEEL` → `DAMASCUS_STEEL`;
   - zwróć `mat` tylko jeśli `TinkerMaterialManager.getById(mat) != null`. Dzięki temu `PART_BINDING_DUMMY` i `PART_BINDING_GENERAL_DISPLAY` zostaną odrzucone automatycznie;
   - **nie modyfikuj** przedmiotu gracza.
5. Dla pozostałych klas (HEAD, ROD, PLATE, LINKS) nie ma fallbacku po ID. Bez poprawnego PDC zwróć `null`.

Zbiory dozwolonych typów (stałe w klasie):
- `TOOL_HEAD_TYPES = Set.of(Ids.SHOVEL, Ids.PICKAXE, Ids.AXE, Ids.HOE, Ids.SWORD)` (uwaga: `Ids.PICKAXE == "PICK"`);
- `ARMOUR_PLATE_TYPES = Set.of(Ids.HELMET, Ids.CHESTPLATE, Ids.LEGGINGS, Ids.BOOTS)`.

---

## C2 — `items/workstations/tooltable/ToolTable.java`

1. **Walidacja.** Zastąp logikę `validateClass` i `validateBinder` wywołaniami helpera:
   - głowica jest poprawna, jeśli `material(head, Ids.HEAD) != null` **oraz** `type(head, TOOL_HEAD_TYPES) != null`;
   - binding jest poprawny, jeśli `material(binding, Ids.BINDING) != null`;
   - rod jest poprawny, jeśli `material(rod, Ids.ROD) != null`.

   Usuń stary fallback `ItemUtils.getItemName(...).startsWith("PART_BINDING_")` / `getIdOrType(...)`, bo jego rolę przejmuje punkt 4 helpera. Sygnatury `validateClass(ItemStack, String)` i `validateBinder(ItemStack)` mogą zostać (testy audytu wołają je refleksją). Niech po prostu delegują do helpera; dla `classType == Ids.HEAD` niech sprawdzają też typ.

2. **`getTool(head, binding, rod)`.** Materiały i typ bierz z helpera, a nie z gołego `Pdc.getString(...)`. Binding ze ścieżki zgodności nie ma `st_material` w PDC, a jego materiał i tak musi trafić do `ToolDefinition`. Konstrukcja ma wyglądać tak:

   ```java
   new ToolDefinition(Ids.HEAD, type(head,…), material(head, HEAD), material(binding, BINDING), material(rod, ROD))
   ```

   Gałąź `default: throw new IllegalStateException(...)` w `switch` może zostać, bo po walidacji jest nieosiągalna.

3. **`craft()` i `previewCraft()`.** Obie ścieżki mają używać tej samej walidacji. Przy niepoprawnych częściach nie rzucaj wyjątku: `craft()` wysyła obecne komunikaty diagnostyczne (`describePart`), a `previewCraft()` czyści podgląd. Kolejność z pakietu A1 (walidacja → zbudowanie wyniku → `fits()` → `pushItem` → zużycie) ma zostać.

4. **Bez try/catch na całe `craft()`.** Błąd ma być niemożliwy dzięki walidacji, a nie ukryty.

---

## C3 — `items/workstations/armourtable/ArmourTable.java`

Analogicznie do C2:
- płyty są poprawne, jeśli `material(plates, Ids.PLATE) != null` **oraz** `type(plates, ARMOUR_PLATE_TYPES) != null`;
- gambeson jest poprawny, jeśli `material(gambeson, Ids.GAMBESON) != null`, z fallbackiem `PART_GAMBESON_<MAT>` w helperze;
- linki są poprawne, jeśli `material(links, Ids.LINKS) != null`.

Szczegóły:
1. Usuń stary fallback ID w `validateGambeson`. Zostaw sygnatury `validate(...)`, `validateClass(...)` i `validateGambeson(...)`, delegujące do helpera.
2. `getTool(p, g, l)` buduje `ArmourDefinition` z wartości z helpera (kolejność argumentów konstruktora: `classType, partType, plateMaterial, gambesonMaterial, linksMaterial`).
3. **Nie ruszaj** pola `menu` ani tickera (`BlockTicker` w konstruktorze). To osobne zadanie E. Zmień tylko walidację i `getTool`.

---

## Czego NIE zmieniać

- Sprawdzeń `fits()` z pakietu A (mają zostać).
- Zapisu PDC na `SlimefunItemStack` z pakietu B.
- `Pdc.bukkitKey` / namespace (G), `ItemUtils.isToolExplosive` (D), `Keys.java` (F).
- `RepairBench`, `SwappingStation` i `ModificationStation`. Mają podobne odczyty, ale to osobny zakres. Jeśli zauważysz tam ten sam problem, tylko go **wypisz** w podsumowaniu.

## Kryteria akceptacji

Projekt się buduje (`./gradlew shadowJar`).

Testy z audytu (wtyczka `audit/harness/STAudit`, wyniki w `audit/results/`):

- Mają przejść z FAIL na PASS:
  - C1: `REG-02 reject head: wrong data type st_class INTEGER`;
  - C2: `REG-03`, `REG-04` (binding bez PDC rozpoznany po ID → tool z `st_material_binder=STRING`, bez wyjątku), `REG-05` (zostaje odrzucony), `CRAFT-16`.
- Mają nadal przechodzić: `REG-01`, `REG-01w`, pozostałe `REG-02` (8 przypadków), `CRAFT-10…15`, `ARM-01a/b`, `ARM-02`, `PDC-*`, `PERS-*`.

Dla C3 harness nie ma jeszcze testów. Dopisz analogiczne do `REG-03/04/05`, albo sprawdź ręcznie na kopii serwera:

| Przypadek | Oczekiwany wynik |
|---|---|
| Płyty bez `st_type` | odrzucone, bez wyjątku |
| Gambeson bez PDC z ID `PART_GAMBESON_STRING` | zaakceptowany, zbroja ma `st_material_gambeson=STRING` |
| Płyty z `st_material=NOT_A_MATERIAL` | odrzucone |
| `PART_GAMBESON_DUMMY` w slocie gambesonu | odrzucony |

W konsoli nie może być żadnego wyjątku ze stołów przy żadnym z powyższych przypadków, także przy otwartym GUI (preview).

## Zasady

- Nie wgrywaj JAR-a na produkcję ani do `server-test/` bez zgody. Testuj na kopii serwera.
- Nie commituj ani nie pushuj bez polecenia.
- Pliki w diffie: `compat/Pdc.java`, nowy `utils/PartValidation.java`, `items/workstations/tooltable/ToolTable.java`, `items/workstations/armourtable/ArmourTable.java`.
- Na końcu pokaż diff i wypisz, jakie przypadki obsługuje ścieżka zgodności wstecznej.
