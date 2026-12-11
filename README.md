# Wild Bug Hunt: Java

Nine small, deliberately broken Java projects for IT learners. Each challenge
has exactly one bug and a failing test. You repair the code until the tests
pass.

This is the Java sibling of the JavaScript and Python tracks. The challenge
IDs, levels, and scenarios are the same.

## Requirements

- JDK 21 or newer
- Bash
- Nothing else

No Maven, Gradle, JUnit, Docker, account, or backend is required. The tests use
a tiny local harness so a fresh checkout runs with `javac` and `java` only.

## Quick start

```bash
./scripts/bug-hunt.sh list
./scripts/bug-hunt.sh check 01-pagination-off-by-one
```

Open `challenges/<slug>/README.md` for the scenario, expected behavior and
hints. German translations are in `README.de.md`.

## Commands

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

`check` compiles the challenge's `src/` and `tests/` together with the shared
test support into `.bug-hunt/build/<slug>` and runs the test class named in
`challenge.json`.

## Challenges

| Level | Challenge |
| --- | --- |
| easy | 01-pagination-off-by-one |
| easy | 02-cache-race |
| easy | 03-lost-update |
| medium | 04-wrong-status-code |
| medium | 05-duplicate-slug |
| medium | 06-retry-duplicate |
| medium | 07-timezone-boundary |
| hard | 08-partial-transaction |
| hard | 09-auth-after-write |

## Branches

`main` is intentionally red: all nine challenges fail. The reference fixes live
on the `solutions` branch. Do not merge `solutions` into `main`.

A fresh clone is expected to show failing tests. A green checkout means the
challenge is solved.

## Layout

```text
challenges/<slug>/src/     broken production code
challenges/<slug>/tests/   visible tests, one test class per challenge
challenges/<slug>/README.md
shared/src/bughunt/        tiny test harness used by every challenge
scripts/bug-hunt.sh        local runner
```

## Test harness

The harness is intentionally small: `TestSupport.equal`, `TestSupport.check`,
`TestSupport.throwsException`, and `TestSupport.finish`. It prints one line per
assertion and exits non-zero on failure. JUnit can be added later without
changing the challenge code.

## License

MIT
