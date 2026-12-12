# Zadanie: SlimeTinker — klucz PDC bez namespace trafia do `minecraft:` (pakiet G, P2, ukryty)

## Warunki wstępne

Ten sam plik co B i C1 (`compat/Pdc.java`). Rób to po nich i nie cofaj ich zmian.

## Kontekst

Repozytorium: `ports/SlimeTinker`.
Plik: `src/main/java/io/github/sefiraat/slimetinker/compat/Pdc.java`, metoda `bukkitKey(String k)`.

Obecny kod:

```java
NamespacedKey key = NamespacedKey.fromString(normalized);
if (key != null) {
    return key;
}
// Bare key -> slimetinker namespace (never minecraft:)
int colon = normalized.indexOf(':');
if (colon < 0) {
    return new NamespacedKey("slimetinker", normalized);
}
return null;
```

`org.bukkit.NamespacedKey.fromString("st_class")` dla klucza **bez dwukropka** zwraca `minecraft:st_class`, a nie `null`. Fallback do `slimetinker` jest więc nieosiągalny.

Audyt (test `PDC-04d`) potwierdził to na Paper 26.3: `Pdc.setString(item, "st_class", "HEAD")` zapisuje `minecraft:st_class=HEAD`, a stoły czytają `slimetinker:st_class`. To dokładnie ta klasa błędu, która wcześniej psuła rozpoznawanie części („wygląda dobrze, stół nie widzi PART_CLASS”).

Dziś żaden wywołujący nie podaje gołego klucza (wszyscy używają `Keys.X.toString()`, które ma namespace). Błąd jest więc ukryty, ale odpali przy pierwszym nowym wywołaniu bez namespace.

## Do zrobienia

1. W `bukkitKey`, po normalizacji (`toLowerCase(Locale.ROOT)`), **najpierw** sprawdź, czy klucz zawiera `':'`:
   - nie zawiera: `return new NamespacedKey("slimetinker", normalized);`
   - zawiera: `return NamespacedKey.fromString(normalized);` (zwraca `null` dla niepoprawnego formatu).
2. Owiń tworzenie klucza w `try { … } catch (IllegalArgumentException e) { return null; }`. Paper rzuca wyjątek dla niedozwolonych znaków. Lepiej zwrócić `null` (zapis i odczyt zostaną pominięte jak dotychczas) niż wyrzucić wyjątek w evencie. Przy zwróceniu `null` zaloguj **jednorazowo** dany klucz na poziomie `warning`, np. przez `Set<String>` już zalogowanych kluczy. Ma to uniknąć cichej utraty danych bez spamowania logu.
3. Zaktualizuj komentarz Javadoc klasy, żeby opisywał rzeczywiste zachowanie.

## Czego NIE zmieniać

- Normalizacji do małych liter.
- Zachowania dla kluczy z namespace, w tym `slimefun:slimefun_item` i `slimetinker:*`.
- Obsługi typów holderów i zapisu (pakiet B) ani odczytu odpornego na typ (C1).

## Kryteria akceptacji

- Projekt się buduje (`./gradlew shadowJar`).
- Test `PDC-04d` z `audit/harness/STAudit` przechodzi z FAIL na PASS: goły klucz `st_class` trafia do `slimetinker:st_class`, a nie do `minecraft:`.
- Nadal przechodzą `PDC-01`, `PDC-03`, `PDC-04a/b/c/e`, `PDC-05`, `PDC-06*`, `REG-*` i `PERS-*`.
- Przy kluczu z niedozwolonym znakiem (np. `"slimetinker:zły klucz"`) jest jeden WARN w logu i brak wyjątku.

## Zasady

- Nie wgrywaj na produkcję ani do `server-test/` bez zgody. Nie commituj ani nie pushuj bez polecenia.
- Plik w diffie: `compat/Pdc.java`. Na końcu pokaż diff.
