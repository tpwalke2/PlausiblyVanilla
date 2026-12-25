#!/usr/bin/env bash
# Decides what one publish run sends, before anything is built. Run from the repo root.
#
#   publish-plan.sh <mod> <ref type> <ref name> <run number> <changelog file>
#
# Prints type=<alpha|beta|release> and version=<version, no Minecraft metadata>, one per line,
# and writes the version's changelog to <changelog file>.
# Exits non-zero with a ::error:: line when the ref, version or changelog is not publishable.
set -euo pipefail

mod="$1" ref_type="$2" ref_name="$3" run_number="$4" changelog_out="$5"

fail() {
  echo "::error::$1" >&2
  exit 1
}

# Body of "## <heading>", with or without text after the heading (a date), trimmed of blank lines around it.
changelog_section() { # <file> <heading>
  [ -f "$1" ] || return 0
  tr -d '\r' < "$1" | awk -v heading="$2" '
    /^## / { inside = ($2 == heading); next }
    inside && (started || NF) { started = 1; print }
  '
}

properties="$mod/gradle.properties"
[ -f "$properties" ] || fail "No mod '$mod': $properties not found."

mod_version="$(sed -n 's/^mod_version=//p' "$properties" | tr -d '\r')"
[[ "$mod_version" =~ ^[0-9]+\.[0-9]+\.[0-9]+$ ]] \
  || fail "mod_version '$mod_version' in $properties is not plain semver."

release_branches="releases/$mod/"
release_tag="$mod-v$mod_version"
case "$ref_type:$ref_name" in
  "branch:main") type=alpha ;;
  "branch:$release_branches"?*) type=beta ;;
  "tag:$release_tag") type=release ;;
  "branch:releases/"*) fail "Branch '$ref_name' is not a $mod release branch. Expected $release_branches**." ;;
  "tag:"*) fail "Tag '$ref_name' does not match. Expected exactly $release_tag." ;;
  *) fail "Ref '$ref_name' ($ref_type) is not publishable. Use main, $release_branches** or tag $release_tag." ;;
esac

changelog="$mod/CHANGELOG.md"
if [ "$type" = alpha ]; then
  notes="$(changelog_section "$changelog" Unreleased)"
  notes="${notes:-Alpha build. No changelog entry yet.}"
else
  notes="$(changelog_section "$changelog" "$mod_version")"
  [ -n "$notes" ] || fail "$changelog has no section '## $mod_version', or it is empty. A $type needs one."
fi
printf '%s\n' "$notes" > "$changelog_out"

if [ "$type" = release ]; then
  version="$mod_version"
else
  version="$mod_version-$type.$run_number"
fi

echo "type=$type"
echo "version=$version"
