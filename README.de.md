# Wild Bug Hunt: Java

Neun kleine, absichtlich kaputte Java-Projekte für IT-Lernende. Jede Challenge
enthält genau einen Bug und einen fehlschlagenden Test. Du reparierst den Code,
bis die Tests grün sind.

Das ist die Java-Variante der JavaScript- und Python-Tracks. Challenge-IDs und
Szenarien sind identisch.

Alle Sprach-Tracks stehen im [Wild-Bug-Hunt-Hub](https://git.wild-devs.net/WildDevs/wild-bug-hunt).

## Voraussetzungen

- JDK 21 oder neuer
- Bash unter Linux/macOS oder `cmd` unter Windows
- Sonst nichts

Kein Maven, Gradle, JUnit, Docker, Account oder Backend nötig. Die Tests nutzen
einen kleinen lokalen Harness, damit ein frischer Checkout nur `javac` und
`java` braucht. Der Runner selbst ist eine Java-Quelldatei.

## Schnellstart

```bash
./scripts/bug-hunt.sh list
./scripts/bug-hunt.sh check 01-pagination-off-by-one
```

Unter Windows: `scripts\bug-hunt.cmd list` und
`scripts\bug-hunt.cmd check 01-pagination-off-by-one`.

Öffne `challenges/<slug>/README.de.md` für Szenario, erwartetes Verhalten und
Hinweise. Die englische Fassung liegt in `README.md`.

## Befehle

```bash
./scripts/bug-hunt.sh list
./scripts/bug-hunt.sh check <slug>
./scripts/bug-hunt.sh hint <slug>
./scripts/bug-hunt.sh test
./scripts/bug-hunt.sh validate
./scripts/bug-hunt.sh solution <slug>
./scripts/bug-hunt.sh result
./scripts/bug-hunt.sh share
```

Unter Windows `./scripts/bug-hunt.sh` durch `scripts\bug-hunt.cmd` ersetzen.

`check` kompiliert `src/` und `tests/` der Challenge zusammen mit dem Test-Support
nach `.bug-hunt/build/<slug>` und startet die Testklasse aus `challenge.json`.

## Challenges

| Level | Challenge |
| --- | --- |
| easy | 01-pagination-off-by-one |
| medium | 02-cache-race |
| hard | 03-lost-update |
| easy | 04-wrong-status-code |
| easy | 05-duplicate-slug |
| medium | 06-retry-duplicate |
| medium | 07-timezone-boundary |
| hard | 08-partial-transaction |
| hard | 09-auth-after-write |

## Branches

`main` ist absichtlich rot: alle neun Challenges schlagen fehl. Die
Referenzlösungen liegen auf `solutions`. `solutions` wird nicht nach `main`
gemergt.

Ein frischer Checkout zeigt erwartungsgemäß rote Tests. Ein grüner Checkout
bedeutet, dass die Challenge gelöst ist.

## Struktur

```text
challenges/<slug>/src/     kaputter Produktionscode
challenges/<slug>/tests/   sichtbare Tests, eine Testklasse pro Challenge
challenges/<slug>/README.md
shared/src/bughunt/        kleiner Test-Harness für alle Challenges
scripts/bug-hunt.sh        lokaler Runner
```

## Test-Harness

Der Harness ist absichtlich klein: `TestSupport.equal`, `TestSupport.check`,
`TestSupport.throwsException` und `TestSupport.finish`. Er gibt eine Zeile pro
Assertion aus und beendet sich bei Fehlern mit einem Fehlercode. JUnit kann
später ergänzt werden, ohne den Challenge-Code zu ändern.

## Lizenz

[MIT](LICENSE). Siehe [LICENSE](LICENSE) für den vollständigen Text.
