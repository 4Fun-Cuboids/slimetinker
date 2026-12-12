# Zadanie: SlimeTinker — podgląd Armour Table per blok (pakiet E, P2)

## Warunki wstępne

Robisz to po A2 (sprawdzenie `fits()` w `ArmourTable.craft`) i C3 (walidacja przez `PartValidation`). Ten sam plik, więc nie cofaj tamtych zmian.

## Kontekst

Repozytorium: `ports/SlimeTinker`.
Plik: `src/main/java/io/github/sefiraat/slimetinker/items/workstations/armourtable/ArmourTable.java`.

`ArmourTable extends MenuBlock` (InfinityLib) ma **pole instancji** `private BlockMenu menu;`. Jest ono nadpisywane w każdym `onNewInstance(...)` (`this.menu = blockMenu;`).

Problem w tym, że `SlimefunItem` jest singletonem: jedna instancja `ArmourTable` obsługuje wszystkie postawione stoły na serwerze. Ticker dodany w konstruktorze (`addItemHandler(new BlockTicker() { … tick(Block block, …) { previewCraft(); } })`) **ignoruje** argument `block` i zawsze operuje na `menu`, czyli na ostatnio załadowanym stole.

Skutki:
- podgląd działa tylko w ostatnio załadowanym stole;
- inne stoły nigdy nie pokazują podglądu albo pokazują go z cudzego stołu;
- po wyładowaniu chunka `menu` wskazuje na nieaktualny `BlockMenu`;
- przed pierwszym `onNewInstance` jest `null`.

`ToolTable` robi to poprawnie: `extends TickingMenuBlock` i implementuje `protected void tick(Block b, BlockMenu menu)`, gdzie `menu` to menu danego bloku.

## Do zrobienia

1. Zmień `ArmourTable extends MenuBlock` na `extends TickingMenuBlock`. Import: `io.github.mooy1.infinitylib.machines.TickingMenuBlock`; Shadow relokuje to przy budowie, tak samo jak w `ToolTable`.
2. Usuń pole `private BlockMenu menu;` i ręcznie dodany `BlockTicker` z konstruktora.
3. Zaimplementuj `@Override protected void tick(@Nonnull Block block, @Nonnull BlockMenu blockMenu) { previewCraft(blockMenu); }`.
4. Zmień `previewCraft()` na `previewCraft(BlockMenu blockMenu)` i `clearPreview()` na `clearPreview(BlockMenu blockMenu)`. Wszystkie odwołania do `menu` zastąp parametrem. Zachowanie ma być jak w `ToolTable.previewCraft`:
   - liczyć tylko, gdy `blockMenu.hasViewer()`;
   - przy brakujących lub niepoprawnych częściach czyścić podgląd;
   - przy poprawnych wstawić `getTool(...)` do `PREVIEW_SLOT`.
5. W `onNewInstance` usuń `this.menu = blockMenu;`. Rejestracja handlera `CRAFT_BUTTON` zostaje bez zmian.
6. Sprawdź, czy `TickingMenuBlock` nie wymaga innego `isSynchronized`. Ticker musi działać **synchronicznie**, jak dotychczas (`isSynchronized() == true`), bo operuje na inventory.

## Czego NIE zmieniać

- `craft()`, walidacji i `getTool` (pakiety A2/C3).
- Slotów, tła GUI i `onBreak` (dropy mają zostać).
- `ToolTable` ani innych stołów.

## Kryteria akceptacji

- Projekt się buduje (`./gradlew shadowJar`). Start serwera bez nowych WARN/ERROR od SlimeTinker.
- Na kopii serwera z **dwoma** postawionymi Armour Table (A i B):
  - w A włóż poprawne płyty, gambeson i linki → podgląd w A pokazuje zbroję;
  - w B włóż inne części albo nic → B pokazuje swój stan, niezależnie od A;
  - po restarcie serwera oba stoły nadal pokazują poprawny, niezależny podgląd;
  - crafting w obu działa (`ARM-01a/b`, `ARM-02` nadal PASS).
- Test `ARM-03` w `audit/harness/STAudit.java` jest dziś tylko statyczną kontrolą pola `menu`. Po zmianie pole nie istnieje, więc test rzuci `NoSuchFieldException`. Zamień go na sprawdzenie, że `ArmourTable` nie ma pola typu `BlockMenu` (lub zgłoś to w podsumowaniu, a ja poprawię harness).

## Zasady

- Nie wgrywaj na produkcję ani do `server-test/` bez zgody. Nie commituj ani nie pushuj bez polecenia.
- Plik w diffie: `ArmourTable.java` (plus ewentualnie `audit/harness/src/audit/STAudit.java` dla `ARM-03`). Na końcu pokaż diff.
