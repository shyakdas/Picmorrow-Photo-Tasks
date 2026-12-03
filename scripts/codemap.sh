#!/usr/bin/env bash
# Prints a compact map of the Kotlin sources: one line per file with its
# top-level declarations. Use it instead of opening files one by one.
#
#   scripts/codemap.sh              # main sources
#   scripts/codemap.sh test         # unit tests (src/test)
#   scripts/codemap.sh androidTest  # instrumented tests
#   scripts/codemap.sh main home    # only paths containing "home"
#
# Works with the stock macOS (BSD) and Linux tools: bash, find, awk, sort.
set -euo pipefail

root="$(cd "$(dirname "$0")/.." && pwd)"
source_set="${1:-main}"
filter="${2:-}"

# Every module's src/<set>/ dir (app today; shared/androidApp after KMP).
dirs=$(find "$root" -type d -path "*/src/$source_set" -not -path "*/build/*" | sort)
if [ -z "$dirs" ]; then
  echo "No src/$source_set directories found." >&2
  exit 1
fi

for dir in $dirs; do
  module="${dir#"$root"/}"
  module="${module%%/src/*}"
  echo "## $module/src/$source_set"
  find "$dir" -name '*.kt' -not -path '*/build/*' | sort | while read -r file; do
    rel="${file#"$dir"/}"
    rel="${rel#java/}"
    rel="${rel#kotlin/}"
    rel="${rel#com/picmorrow/}"
    if [ -n "$filter" ] && [[ "$rel" != *"$filter"* ]]; then
      continue
    fi
    decls=$(awk '
      /^(@[A-Za-z]+(\([^)]*\))? *)*((public|internal|private|abstract|sealed|data|enum|open|fun|value|inline|annotation) +)*(class|interface|object|fun|val|typealias) / {
        line = $0
        sub(/^(@[A-Za-z]+(\([^)]*\))? *)*/, "", line)
        n = split(line, w, /[ (<:={]+/)
        for (i = 1; i <= n; i++) {
          if (w[i] ~ /^(class|interface|object|fun|val|typealias)$/) {
            name = w[i + 1]
            if (name ~ /^</) name = w[i + 2]
            if (line ~ /^private /) break
            out = out (out ? ", " : "") name
            break
          }
        }
      }
      END { print out }
    ' "$file")
    lines=$(wc -l < "$file" | tr -d ' ')
    printf '%s (%s) : %s\n' "$rel" "$lines" "$decls"
  done
  echo
done
