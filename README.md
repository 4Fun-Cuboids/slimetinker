# SlimeTinker — Paper 26.3 + Slimefun 5

Port addonu **SlimeTinker** (Tinker's Construct w Slimefunie) na **Paper 26.3** i **Slimefun 5.3.3.8** dla serwerów Mercaria / Cuboids.

Oryginał: [Sefiraat/SlimeTinker](https://github.com/Sefiraat/SlimeTinker) · baza SF5: [Slimefun5/SlimeTinker](https://github.com/Slimefun5/SlimeTinker)

## Szybki start

1. Zbuduj JAR (sekcja [Build](#build)): `build/libs/SlimeTinker-1.1.3.2.14-MERCARIA.jar`.
2. Zatrzymaj serwer i zrób kopię `plugins/` oraz świata.
3. Usuń z `plugins/` **wszystkie** inne JAR-y SlimeTinker i wgraj nowy.
4. Uruchom serwer. W logu powinno być `Enabling SlimeTinker v1.1.3.2.14-MERCARIA` bez `ERROR`.

| Wymaganie | Wersja |
|---|---|
| Serwer | Paper 26.3 |
| Slimefun | 5.3.3.8. Na 5.3.3 brakuje `AddonMessageService` i plugin się nie włączy. |
| Java | 25+ |

Na Slimefun 5.3.3 użyj poprzedniej wersji: `SlimeTinker-1.0.0-UNOFFICIAL.jar` z wydania [**v1.0.0-audit-2026-12-12**](https://github.com/4Fun-Cuboids/slimetinker/releases/tag/v1.0.0-audit-2026-12-12) (MD5: `ffb3bc3fc731a3fe9ae367b41e5e64ac`).

## Branche

| Branch | Do czego |
|---|---|
| **`main`** | Wersja na serwer: upstream `development` ze [Slimefun5/SlimeTinker](https://github.com/Slimefun5/SlimeTinker) z poprawkami z audytu. |
| `port/paper26-dev-fixes` | Ten sam kod (stan `d863c00`), z osobnym commitem na każdą poprawkę. |

## Co zostało naprawione

Audyt poprzedniej wersji: [docs/audit/RAPORT-AUDYT.md](docs/audit/RAPORT-AUDYT.md). Poprawki są przeniesione na obecny kod.

| Problem na Paper 26 / SF 5.3 | Naprawa |
|---|---|
| Stół „nie widział” części, bo dane PDC lądowały w złym namespace | `compat/Pdc.java`: klucze w `slimetinker:`, małe litery |
| Zajęte wyjście: Tool Table, Armour Table, Repair Bench i Swapping Station **zjadały części / narzędzie** | Sprawdzenie `fits()` przed zużyciem |
| Niepełna część (bez typu, z nieznanym materiałem): wyjątek w podglądzie, a Slimefun **usuwał stół** | `utils/PartValidation.java`. Wiązania i gambesony bez danych części są rozpoznawane po ID. |
| Ogniwa kolczugi z odlewni nie były przedmiotem Slimefuna i traciły dane | Zarejestrowany szablon ogniw |
| Wyjątek w Swapping Station dla narzędzia bez ID Slimefun | Takie narzędzie nie jest traktowane jako wybuchowe, a jego ID zostaje bez zmian |
| Podgląd działał tylko w ostatnio załadowanym Armour Table | Każdy stół ma własny podgląd |
| Kilka stacji w guide z tym samym kluczem | Każda stacja ma własny typ receptury |

## Komendy

Wymagają uprawnienia `SlimeTinker.Admin`.

| Komenda | Opis |
|---|---|
| `/st AddExp <ilość>` | Dodaje doświadczenie trzymanemu narzędziu albo zbroi |
| `/st GenerateItem Tool <typ> <głowica> <wiązanie> <rękojeść>` | Tworzy narzędzie z podanych materiałów |
| `/st GenerateItem Armour <typ> <płyta> <gambeson> <ogniwa>` | Tworzy element zbroi z podanych materiałów |

Aliasy: `/slimetinker`, `/st`, `/tinker`.

## Build

```bash
./gradlew shadowJar
```

Wynik: `build/libs/SlimeTinker-1.1.3.2.14-MERCARIA.jar`.

Gradle pobiera z wydań na GitHubie Slimefun 5.3.3.8 (`sfCoreVersion` w `gradle.properties`), SlimefunMetrics i InfinityLib. Kompiluje na JDK 27 (inny JDK: `-PbuildJdk=<wersja>`), bytecode jest w wersji 21.

## Dokumentacja

- [docs/audit/](docs/audit/) — raport audytu poprzedniej wersji, porównanie z upstreamem, opisy pakietów poprawek A–J, wtyczka testowa `STAudit` i wyniki testów.

## Autorzy

- Oryginalny addon: **Sefiraat**
- Port SF5: **Slimefun5/SlimeTinker**
- Poprawki dla Paper 26 i SF 5.3.3.8: **Cuboids / Mercaria**
