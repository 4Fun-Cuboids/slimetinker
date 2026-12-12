# Slimefun config — wyłączenie runtime downloadów (pakiet I)

**Nie edytuj produkcji / `server-test/` bez okna serwisowego i zgody admina.** Ten katalog zawiera tylko propozycję.

## Co zmienia główny diff

Plik: `slimefun-config.diff` względem `server-test/plugins/Slimefun/config.yml`.

| Klucz | Było | Propozycja |
|---|---|---|
| `options.auto-update` | `true` | `false` |
| `metrics.auto-update` | `true` | `false` |

Opcjonalne (zakomentowane w diffa): `metrics.analytics`, `options.metrics-service`, `bug-reports.enabled`, oraz `plugins/bStats/config.yml`.

## Procedura wdrożenia

1. **Backup:** skopiuj `plugins/Slimefun/config.yml` (np. `config.yml.bak-YYYYMMDD`).
2. **Edycja:** ręcznie ustaw klucze jak w tabeli albo `git apply --check audit/config-changes/slimefun-config.diff` z katalogu serwera i potem `git apply` / `patch -p1`. **Nie** używaj `/sf config` do tych flag, chyba że admin świadomie tak woli (łatwiej przeoczyć komentarze YAML).
3. **Restart** serwera (wymaga okna serwisowego).
4. **Weryfikacja w logu startu:**
   - **nie ma** `# Starting download of MetricsModule`;
   - może pojawić się komunikat o wyłączonych Auto-Updates (oczekiwane dla unofficial build).

## Weryfikacja w kodzie Slimefun 5.3.x

Źródło: `extracted/Slimefun5/Slimefun5-main/core/src/main/java/io/github/thebusybiscuit/slimefun5/core/services/MetricsService.java`.

- `hasAutoUpdates()` (ok. linii 510–512) czyta wyłącznie `metrics.auto-update`.
- W `start()` (ok. 156): pętla „jest nowsza wersja → `download` → `start()` ponownie” jest **za`gated`** przez `hasAutoUpdates()`. Przy `false` ta ścieżka nie odpala.
- **Provisioning** na początku `start()` (ok. 124–133): gdy brak pliku w `cache/modules` albo bundlowany jar się różni, SF najpierw woła `extractBundledModule()` (offline fallback z jara Slimefun). Dopiero gdy extract się nie uda **i** nie ma cache, woła `download(getLatestVersion())` — **niezależnie** od `metrics.auto-update`. Stąd linia `# Starting download of MetricsModule` (metoda `download`, ok. 333) może nadal pojawić się przy „zimnym” cache i braku bundla.
- Wniosek: `metrics.auto-update: false` **wyłącza auto-aktualizacje modułu**, ale nie gwarantuje braku jednego downloadu przy pierwszym provisioningu. Na typowym serwerze z bundlem / istniejącym `MetricsModule.jar` w cache download się nie wykona; moduł i tak jest ładowany lokalnie (`URLClassLoader` z pliku cache) i odpala `MetricsModule.start()`.

`options.auto-update: false` dotyczy aktualizacji samego jara Slimefun (osobna ścieżka); w tym unofficial buildzie i tak bywa zablokowane komunikatem „not considered safe”, ale flaga warto mieć na `false`.
