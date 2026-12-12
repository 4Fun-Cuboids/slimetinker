# Audyt SlimeTinker na Paper 26.3 + Slimefun 5.3.3.x (12.12.2026)

## Zawartość

| Ścieżka | Opis |
|---|---|
| `RAPORT-AUDYT.md` | Pełny raport audytu: inwentarz, PDC, crafting, stoły, integracja, lista błędów P0–P3. |
| `RAPORT-UPSTREAM-DIFF.md` | Porównanie upstream `Slimefun5/SlimeTinker` (`main`, `development`) z linią Cuboids. |
| `prompt-cursor-*.md` | Opisy pakietów poprawek A–J. |
| `config-changes/` | Proponowane zmiany konfiguracji Slimefun (pakiet I). Do zatwierdzenia, nie zostały wdrożone. |
| `harness/` | Wtyczka testowa `STAudit` (źródło) i skrypty uruchamiające izolowaną kopię serwera w dwóch fazach. |
| `results/` | Wyniki testów i logi startu z audytu, sprzed poprawek. |
| `tools/` | Skrypty pomocnicze do tłumaczeń. |

## Gotowy JAR

Gotowy JAR z poprawkami A–J jest w wydaniu
[`v1.0.0-audit-2026-12-12`](https://github.com/4Fun-Cuboids/slimetinker/releases/tag/v1.0.0-audit-2026-12-12).

## Testy

Skrypty testowe wymagają zmiennych środowiskowych:
- `AUDIT_ROOT`: folder zawierający `server-test`;
- `AUDIT_SCRATCH`: katalog roboczy na kopie serwera.

Przed uruchomieniem `prep.sh` zbuduj `STAudit.jar` z `harness/src` do `$AUDIT_SCRATCH/harness/`.
