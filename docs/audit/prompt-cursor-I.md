# Zadanie: Slimefun — wyłączenie pobierania kodu w runtime (pakiet I, P2, konfiguracja)

## WAŻNE: tylko propozycja zmian, bez wprowadzania

To jest zmiana konfiguracji serwera. **Nie edytuj** żadnego `config.yml` na produkcji ani w `server-test/`.

Twoim zadaniem jest przygotować:
- diff do zatwierdzenia;
- plik z instrukcją wdrożenia.

Wprowadzenie zrobi administrator po akceptacji.

## Kontekst

Slimefun 5.3.3.8 (fork, „unofficially modified build”) przy każdym starcie:
- **pobiera z GitHuba plik JAR modułu metryk i go ładuje**; log startu z `server-test`: `[Slimefun] # Starting download of MetricsModule build: #13` … `Successfully downloaded SlimefunMetrics build: #13`;
- przy `options.auto-update: true` próbuje automatycznie aktualizować sam plugin. W tym buildzie jest to zablokowane komunikatem „Auto-Updates have been disabled, this build is not considered safe”, ale flaga nadal jest włączona.

Pobieranie i ładowanie kodu w runtime to ryzyko supply-chain: serwer wykonuje kod, którego nikt nie zweryfikował przed startem. Wyniki analityki trafiają do zewnętrznych usług.

Plik: `plugins/Slimefun/config.yml`. Ścieżki YAML i obecne wartości (z `server-test`):

| Ścieżka | Obecnie | Proponowane | Uzasadnienie |
|---|---|---|---|
| `options.auto-update` | `true` | `false` | Brak automatycznej podmiany pluginu; aktualizacje tylko ręcznie i po teście. |
| `metrics.auto-update` | `true` | `false` | **Główny punkt**: brak pobierania i ładowania `MetricsModule.jar` przy starcie. |
| `metrics.analytics` | `true` | `false` (do decyzji) | Osobna usługa analityczna. Wyłączyć, jeśli serwer nie chce wysyłać danych. |
| `options.metrics-service` | `true` | do decyzji | bStats (anonimowe statystyki). Niskie ryzyko, ale też wysyłka danych. |
| `bug-reports.enabled` | `true` | do decyzji | Relay zgłoszeń do zewnętrznego Discorda / GitHuba. |

Dodatkowo `plugins/bStats/config.yml` zawiera `enabled: true` (globalnie dla wszystkich pluginów). To decyzja administratora.

## Do zrobienia

1. Przygotuj plik `audit/config-changes/slimefun-config.diff` w formacie unified diff względem `server-test/plugins/Slimefun/config.yml`, ze zmianami z wierszy oznaczonych jako „Proponowane”. Pozycje „do decyzji” umieść w osobnym bloku diffa, opisanym w komentarzu. Zachowaj komentarze i wcięcia YAML. Nie zmieniaj niczego poza wymienionymi kluczami.
2. Przygotuj `audit/config-changes/README.md` z procedurą:
   - kopia zapasowa `config.yml`;
   - wprowadzenie zmian (edycja ręczna; **nie** przez `/sf config`, chyba że admin tak woli);
   - restart serwera (wymaga okna serwisowego i zgody);
   - weryfikacja w logu startu:
     - **nie ma** linii `Starting download of MetricsModule`;
     - jest ostrzeżenie Slimefun o wyłączonych auto-update (to oczekiwane).
3. Sprawdź w kodzie Slimefun (`extracted/Slimefun5/Slimefun5-main/core/src/main/java`), czy `metrics.auto-update: false` faktycznie wyłącza pobieranie. Szukaj klas `MetricsService` i `MetricsModule`, użycia `metrics.auto-update` oraz `"Starting download"`. Opisz, czy przy `false` moduł jest ładowany z lokalnej kopii lub bundla („offline fallback”), czy w ogóle nie jest ładowany. Wpisz wynik do README.

## Kryteria akceptacji

- Powstały 2 pliki w `audit/config-changes/`. Żaden plik konfiguracyjny serwera nie został zmieniony.
- Diff aplikuje się czysto do `server-test/plugins/Slimefun/config.yml` (`git apply --check` albo `patch --dry-run`).
- README zawiera wynik weryfikacji z punktu 3 z odwołaniem do konkretnej klasy i metody.

## Zasady

- Bez restartów, bez zmian w `server-test/` i na produkcji, bez commitów i pushy.
- Nie kopiuj do plików żadnych tokenów ani webhooków. W `config.yml` są pola `token` i `webhook-url`; nie przenoś ich wartości.
