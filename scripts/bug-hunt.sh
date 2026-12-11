#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
CHALLENGES="$ROOT/challenges"
BUILD_ROOT="$ROOT/.bug-hunt/build"
LEVELS=(easy medium hard)

usage() {
  cat <<'EOF'
Wild Bug Hunt: Java

Usage:
  ./scripts/bug-hunt.sh list
  ./scripts/bug-hunt.sh check <slug>
  ./scripts/bug-hunt.sh hint <slug> [1-3]
  ./scripts/bug-hunt.sh test
  ./scripts/bug-hunt.sh validate
  ./scripts/bug-hunt.sh solution <slug>
  ./scripts/bug-hunt.sh result
  ./scripts/bug-hunt.sh share
EOF
}

metadata() {
  local file="$1" key="$2"
  sed -n "s/.*\"$key\": \"\\([^\"]*\\)\".*/\\1/p" "$file" | head -1
}

test_class() {
  metadata "$1/challenge.json" testClass
}

compile_challenge() {
  local dir="$1" slug="$2"
  local out="$BUILD_ROOT/$slug"
  rm -rf "$out"
  mkdir -p "$out"
  mapfile -t files < <(find "$ROOT/shared/src" "$dir/src" "$dir/tests" -name '*.java')
  if [ "${#files[@]}" -eq 0 ]; then
    echo "no Java files found for $slug" >&2
    return 1
  fi
  javac --release 21 -d "$out" "${files[@]}"
}

find_challenge() {
  local slug="$1"
  local dir="$CHALLENGES/$slug"
  if [ ! -d "$dir" ]; then
    echo "unknown challenge: $slug" >&2
    exit 2
  fi
  printf '%s\n' "$dir"
}

command_list() {
  printf '\nWild Bug Hunt: Java\n\n'
  printf '%-34s %-8s %s\n' 'ID' 'LEVEL' 'TITLE'
  printf '%-34s %-8s %s\n' '----------------------------------' '--------' '----------------------------------------'
  for dir in "$CHALLENGES"/*; do
    [ -d "$dir" ] || continue
    printf '%-34s %-8s %s\n' \
      "$(basename "$dir")" \
      "$(metadata "$dir/challenge.json" level)" \
      "$(metadata "$dir/challenge.json" title)"
  done
  printf '\nRun one challenge with: ./scripts/bug-hunt.sh check <slug>\n'
}

command_check() {
  local slug="${1:-}"
  [ -n "$slug" ] || { usage; exit 2; }
  local dir
  dir="$(find_challenge "$slug")"
  local class
  class="$(test_class "$dir")"
  [ -n "$class" ] || { echo "missing testClass in $slug/challenge.json" >&2; exit 2; }

  echo
  echo "Running $slug: $(metadata "$dir/challenge.json" title)"
  echo
  compile_challenge "$dir" "$slug"
  java -cp "$BUILD_ROOT/$slug" "$class"
}

command_hint() {
  local slug="${1:-}" number="${2:-1}"
  [ -n "$slug" ] || { usage; exit 2; }
  local dir
  dir="$(find_challenge "$slug")"
  awk -v wanted="$number" '
    /^## Hint / { current = $3 }
    current == wanted { print }
  ' "$dir/hints.md"
}

command_test() {
  local total=0 passed=0 failed=0
  for dir in "$CHALLENGES"/*; do
    [ -d "$dir" ] || continue
    total=$((total + 1))
    local slug
    slug="$(basename "$dir")"
    if command_check "$slug" >/tmp/wild-bug-hunt-java-"$slug".log 2>&1; then
      passed=$((passed + 1))
      printf 'PASS %s\n' "$slug"
    else
      failed=$((failed + 1))
      printf 'FAIL %s\n' "$slug"
    fi
  done
  printf '\n%d/%d challenges passed.\n' "$passed" "$total"
  if [ "$failed" -gt 0 ]; then
    echo "A fresh checkout is expected to have failing challenges."
    return 1
  fi
}

run_all() {
  TOTAL=0
  FIXED=0
  FAILED=0
  declare -gA LEVEL_TOTAL=([easy]=0 [medium]=0 [hard]=0)
  declare -gA LEVEL_FIXED=([easy]=0 [medium]=0 [hard]=0)
  declare -gA STATUS=()
  for dir in "$CHALLENGES"/*; do
    [ -d "$dir" ] || continue
    local slug level
    slug="$(basename "$dir")"
    level="$(metadata "$dir/challenge.json" level)"
    TOTAL=$((TOTAL + 1))
    LEVEL_TOTAL[$level]=$((LEVEL_TOTAL[$level] + 1))
    if command_check "$slug" >/dev/null 2>&1; then
      FIXED=$((FIXED + 1))
      LEVEL_FIXED[$level]=$((LEVEL_FIXED[$level] + 1))
      STATUS[$slug]="passed"
    else
      FAILED=$((FAILED + 1))
      STATUS[$slug]="failed"
    fi
  done
}

command_result() {
  run_all
  local out="$ROOT/.bug-hunt"
  mkdir -p "$out"
  local generated
  generated="$(date -u +%Y-%m-%dT%H:%M:%SZ)"
  {
    printf '{\n'
    printf '  "schemaVersion": 1,\n'
    printf '  "product": "Wild Bug Hunt",\n'
    printf '  "generatedAt": "%s",\n' "$generated"
    printf '  "totals": {"challenges": %d, "fixed": %d, "failed": %d, "notStarted": 0, "hintsUsed": 0},\n' "$TOTAL" "$FIXED" "$FAILED"
    printf '  "levels": {\n'
    printf '    "easy": {"fixed": %d, "total": %d},\n' "${LEVEL_FIXED[easy]}" "${LEVEL_TOTAL[easy]}"
    printf '    "medium": {"fixed": %d, "total": %d},\n' "${LEVEL_FIXED[medium]}" "${LEVEL_TOTAL[medium]}"
    printf '    "hard": {"fixed": %d, "total": %d}\n' "${LEVEL_FIXED[hard]}" "${LEVEL_TOTAL[hard]}"
    printf '  },\n  "challenges": [\n'
    local first=1
    for dir in "$CHALLENGES"/*; do
      [ -d "$dir" ] || continue
      local slug title level
      slug="$(basename "$dir")"
      title="$(metadata "$dir/challenge.json" title)"
      level="$(metadata "$dir/challenge.json" level)"
      [ "$first" -eq 1 ] || printf ',\n'
      first=0
      printf '    {"id": "%s", "title": "%s", "level": "%s", "status": "%s", "hintsUsed": 0, "attempts": 0, "elapsedMs": null}' \
        "$slug" "$title" "$level" "${STATUS[$slug]}"
    done
    printf '\n  ]\n}\n'
  } >"$out/result.json"

  {
    printf '# Wild Bug Hunt: Java\n\n'
    printf '%d/%d fixed\n\n' "$FIXED" "$TOTAL"
    printf 'Easy %d/%d · Medium %d/%d · Hard %d/%d\n\n' \
      "${LEVEL_FIXED[easy]}" "${LEVEL_TOTAL[easy]}" \
      "${LEVEL_FIXED[medium]}" "${LEVEL_TOTAL[medium]}" \
      "${LEVEL_FIXED[hard]}" "${LEVEL_TOTAL[hard]}"
    printf '| Challenge | Level | Status |\n| --- | --- | --- |\n'
    for dir in "$CHALLENGES"/*; do
      [ -d "$dir" ] || continue
      local slug title level
      slug="$(basename "$dir")"
      title="$(metadata "$dir/challenge.json" title)"
      level="$(metadata "$dir/challenge.json" level)"
      printf '| %s | %s | %s |\n' "$title" "$level" "${STATUS[$slug]}"
    done
  } >"$out/result.md"

  {
    printf '<svg xmlns="http://www.w3.org/2000/svg" width="640" height="176" viewBox="0 0 640 176" role="img" aria-label="Wild Bug Hunt: %d/%d fixed">\n' "$FIXED" "$TOTAL"
    printf '  <rect width="640" height="176" rx="14" fill="#0b0b0d"/>\n'
    printf '  <rect x="24" y="24" width="592" height="128" rx="10" fill="#111114" stroke="#2a2a31"/>\n'
    printf '  <text x="48" y="60" fill="#f4512b" font-family="Arial, Helvetica, sans-serif" font-size="14" font-weight="700" letter-spacing="2">WILD BUG HUNT</text>\n'
    printf '  <text x="48" y="106" fill="#f5f5f5" font-family="Arial, Helvetica, sans-serif" font-size="32" font-weight="700">%d/%d fixed</text>\n' "$FIXED" "$TOTAL"
    printf '  <text x="48" y="128" fill="#a4a4ad" font-family="Arial, Helvetica, sans-serif" font-size="13">Easy %d/%d · Medium %d/%d · Hard %d/%d</text>\n' \
      "${LEVEL_FIXED[easy]}" "${LEVEL_TOTAL[easy]}" "${LEVEL_FIXED[medium]}" "${LEVEL_TOTAL[medium]}" "${LEVEL_FIXED[hard]}" "${LEVEL_TOTAL[hard]}"
    printf '</svg>\n'
  } >"$out/result.svg"

  printf '\nResult written:\n\n'
  printf '  .bug-hunt/result.json\n  .bug-hunt/result.md\n  .bug-hunt/result.svg\n\n'
  printf '%d/%d fixed.\n' "$FIXED" "$TOTAL"
}

command_share() {
  run_all
  printf '\nWild Bug Hunt\n'
  printf '%d/%d fixed\n' "$FIXED" "$TOTAL"
  printf 'Easy %d/%d · Medium %d/%d · Hard %d/%d\n' \
    "${LEVEL_FIXED[easy]}" "${LEVEL_TOTAL[easy]}" \
    "${LEVEL_FIXED[medium]}" "${LEVEL_TOTAL[medium]}" \
    "${LEVEL_FIXED[hard]}" "${LEVEL_TOTAL[hard]}"
}

command_validate() {
  local problems=0 total=0
  declare -A counts=([easy]=0 [medium]=0 [hard]=0)
  for dir in "$CHALLENGES"/*; do
    [ -d "$dir" ] || continue
    total=$((total + 1))
    local slug level
    slug="$(basename "$dir")"
    level="$(metadata "$dir/challenge.json" level)"
    if [ "$(metadata "$dir/challenge.json" id)" != "$slug" ]; then
      echo "$slug: challenge.json id must match the folder" >&2
      problems=$((problems + 1))
    fi
    if [ -n "${counts[$level]+x}" ]; then
      counts[$level]=$((counts[$level] + 1))
    else
      echo "$slug: invalid level '$level'" >&2
      problems=$((problems + 1))
    fi
    for name in README.md README.de.md hints.md challenge.json; do
      [ -f "$dir/$name" ] || { echo "$slug: missing $name" >&2; problems=$((problems + 1)); }
    done
    [ -d "$dir/src" ] || { echo "$slug: missing src/" >&2; problems=$((problems + 1)); }
    if ! find "$dir/tests" -name '*Test.java' -print -quit 2>/dev/null | grep -q .; then
      echo "$slug: missing Java test classes" >&2
      problems=$((problems + 1))
    fi
    [ -n "$(test_class "$dir")" ] || { echo "$slug: missing testClass" >&2; problems=$((problems + 1)); }
    if [ "$(grep -c '^## Hint ' "$dir/hints.md" 2>/dev/null || true)" -ne 3 ]; then
      echo "$slug: expected exactly 3 hints" >&2
      problems=$((problems + 1))
    fi
    for name in README.md README.de.md; do
      if ! grep -q "bug-hunt.sh check $slug" "$dir/$name" 2>/dev/null; then
        echo "$slug: $name must name the run command" >&2
        problems=$((problems + 1))
      fi
    done
  done
  if [ "$total" -ne 9 ]; then
    echo "expected 9 challenges, found $total" >&2
    problems=$((problems + 1))
  fi
  for level in "${LEVELS[@]}"; do
    if [ "${counts[$level]}" -ne 3 ]; then
      echo "$level: expected 3 challenges, found ${counts[$level]}" >&2
      problems=$((problems + 1))
    fi
  done
  if [ "$problems" -ne 0 ]; then
    echo "Challenge validation failed." >&2
    return 1
  fi
  echo "Challenge validation passed: 9 challenges (3 easy, 3 medium, 3 hard)."
}

command_solution() {
  local slug="${1:-}"
  [ -n "$slug" ] || { usage; exit 2; }
  local dir
  dir="$(find_challenge "$slug")"
  local target="$dir/SOLUTION.md"
  if [ -f "$target" ]; then
    echo "$target already exists."
    return 0
  fi
  local title level
  title="$(metadata "$dir/challenge.json" title)"
  level="$(metadata "$dir/challenge.json" level)"
  sed -e "s/{{id}}/$slug/g" -e "s/{{title}}/$title/g" -e "s/{{level}}/$level/g" \
    "$ROOT/docs/solution-template.md" >"$target"
  echo "Created $target. Fill it in and commit it in your fork."
}

command="${1:-list}"
shift || true
case "$command" in
  list) command_list ;;
  check) command_check "$@" ;;
  hint) command_hint "$@" ;;
  test) command_test ;;
  validate) command_validate ;;
  solution) command_solution "$@" ;;
  result) command_result ;;
  share) command_share ;;
  help|-h|--help) usage ;;
  *) usage; exit 2 ;;
esac
