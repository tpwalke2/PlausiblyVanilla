#!/usr/bin/env bash
# Tests publish-plan.sh through its command line, against a throwaway repo root.
# Run from anywhere: bash .github/scripts/publish-plan-test.sh
set -uo pipefail

PLAN="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)/publish-plan.sh"
ROOT="$(mktemp -d)"
trap 'rm -rf "$ROOT"' EXIT
cd "$ROOT" || exit 1

failures=0

# plan <mod> <ref type> <ref name>: runs the script as run 7, keeps exit code, stdout, stderr and changelog.
plan() {
  rm -f changelog.out
  out="$(bash "$PLAN" "$1" "$2" "$3" 7 changelog.out 2>stderr.out)"
  code=$?
  err="$(cat stderr.out)"
  notes="$(cat changelog.out 2>/dev/null)"
}

check() { # <name> <expected> <actual>
  if [ "$2" = "$3" ]; then
    echo "ok   $1"
  else
    echo "FAIL $1"
    printf '  expected: %q\n  actual:   %q\n' "$2" "$3"
    failures=$((failures + 1))
  fi
}

publishes() { # <name> <type> <version>
  check "$1" "0|type=$2"$'\n'"version=$3" "$code|$out"
}

rejects() { # <name> <text the error must contain>
  local saw="exit $code, stdout '$out', stderr '$err'"
  if [ "$code" -ne 0 ] && [ -z "$out" ] && [[ "$err" == "::error::"*"$2"* ]]; then saw=rejected; fi
  check "$1" rejected "$saw"
}

mkdir machines brewing
printf 'mod_id=plausiblyvanilla_machines\nmod_version=1.2.0\n' > machines/gradle.properties
printf 'mod_version=0.1.0\n' > brewing/gradle.properties
printf '## 1.2.0\n\n- Notes\n' > machines/CHANGELOG.md

plan machines branch main
publishes "main publishes an alpha" alpha 1.2.0-alpha.7

plan machines branch releases/machines/1.2
publishes "own release branch publishes a beta" beta 1.2.0-beta.7

plan machines tag machines-v1.2.0
publishes "own tag publishes a release" release 1.2.0

plan machines branch releases/brewing/0.1
rejects "another mod's release branch" "releases/machines/"

plan machines branch releases/1.2
rejects "release branch without a mod" "releases/machines/"

plan machines branch releases/machines-old/1.2
rejects "release branch whose mod only starts the same" "releases/machines/"

plan machines branch feature/x
rejects "any other branch" "not publishable"

plan machines tag brewing-v0.1.0
rejects "another mod's tag" "machines-v1.2.0"

plan machines tag machines-v1.2.1
rejects "tag of another version" "machines-v1.2.0"

plan machines tag machines-v1.2.0-rc1
rejects "tag with a suffix" "machines-v1.2.0"

plan machines tag main
rejects "tag named main" "machines-v1.2.0"

plan furnaces branch main
rejects "unknown mod" "furnaces"

printf 'mod_version=1.2.0-beta\n' > brewing/gradle.properties
plan brewing branch main
rejects "mod_version that is not plain semver" "1.2.0-beta"

printf 'mod_id=x\n' > brewing/gradle.properties
plan brewing branch main
rejects "missing mod_version" "mod_version"

rm machines/CHANGELOG.md
GENERIC="Alpha build. No changelog entry yet."

plan machines branch main
check "alpha without a changelog file sends the generic line" "$GENERIC" "$notes"

plan machines tag machines-v1.2.0
rejects "release without a changelog file" "machines/CHANGELOG.md"

cat > machines/CHANGELOG.md <<'MD'
# Changelog

## Unreleased

- Next thing

## 1.2.0 - 2026-12-24

### Added

- Ore Grinder

## 1.1.0

- Older thing
MD
RELEASE_NOTES=$'### Added\n\n- Ore Grinder'

plan machines branch main
check "alpha sends the Unreleased section" "- Next thing" "$notes"

plan machines branch releases/machines/1.2
check "beta sends the section of its mod_version" "$RELEASE_NOTES" "$notes"

plan machines tag machines-v1.2.0
check "release sends the section of its mod_version" "$RELEASE_NOTES" "$notes"

printf 'mod_version=1.1.0\r\n' > machines/gradle.properties
sed -i 's/$/\r/' machines/CHANGELOG.md
plan machines tag machines-v1.1.0
publishes "Windows line endings do not reach the version" release 1.1.0
check "last section, Windows line endings" "- Older thing" "$notes"

printf '## 1.2.0-beta\n\n- Beta\n\n## 1.2.01\n\n- Typo\n\n## 1x2.0\n\n- Dot\n' > machines/CHANGELOG.md
printf 'mod_version=1.2.0\n' > machines/gradle.properties
plan machines tag machines-v1.2.0
rejects "release with only lookalike sections" "1.2.0"

plan machines branch releases/machines/1.2
rejects "beta without its section" "1.2.0"

plan machines branch main
check "alpha without an Unreleased section sends the generic line" "$GENERIC" "$notes"

printf '## Unreleased\n\n## 1.2.0\n\n## 1.1.0\n\n- Older thing\n' > machines/CHANGELOG.md
plan machines tag machines-v1.2.0
rejects "release with an empty section" "1.2.0"

plan machines branch main
check "alpha with an empty Unreleased section sends the generic line" "$GENERIC" "$notes"

[ "$failures" -eq 0 ] || { echo "$failures failed"; exit 1; }
