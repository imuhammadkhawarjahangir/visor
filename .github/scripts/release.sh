#!/usr/bin/env bash
# Usage:
#   release.sh prepare
#     Reads PR_NUMBER, PR_TITLE, PR_BODY, HEAD_REF, REPO and OUT_DIR from the environment.
#     Picks the next version from the latest vX.Y.Z tag, writes OUT_DIR/notes.md and
#     OUT_DIR/changelog-section.md, and prints version, version_code and tag as key=value
#     lines (also appended to GITHUB_OUTPUT when it is set).
#   release.sh insert-changelog <section-file>
#     Inserts the section above the first "## [" heading of CHANGELOG.md, or appends it.
set -euo pipefail

prepare() {
    : "${PR_NUMBER:?}" "${PR_TITLE:?}" "${HEAD_REF:?}" "${REPO:?}" "${OUT_DIR:?}"
    local body="${PR_BODY:-}"

    local latest major minor patch version
    latest=$(git tag --list 'v*' | grep -E '^v[0-9]+\.[0-9]+\.[0-9]+$' | sort -V | tail -n 1 || true)
    if [[ -z "$latest" ]]; then
        major=0 minor=1 patch=0
    else
        IFS=. read -r major minor patch <<< "${latest#v}"
        case "$HEAD_REF" in
            ft/*|feature/*) minor=$((minor + 1)) patch=0 ;;
            *) patch=$((patch + 1)) ;;
        esac
    fi
    if (( minor > 999 || patch > 999 )); then
        echo "minor and patch must stay below 1000 to fit versionCode" >&2
        exit 1
    fi
    version="$major.$minor.$patch"

    local category
    case "$HEAD_REF" in
        ft/*|feature/*) category="Added" ;;
        fix/*|bugfix/*|hf/*|hotfix/*) category="Fixed" ;;
        *) category="Changed" ;;
    esac

    local entries
    entries=$(printf '%s\n' "$body" | tr -d '\r' | awk '
        /^## Changelog[[:space:]]*$/ { inside = 1; next }
        inside && /^## / { exit }
        inside { print }
    ' | sed -e '/./,$!d' | sed -e ':a' -e '/^\n*$/{$d;N;ba' -e '}')
    if [[ -z "$entries" ]]; then
        entries="- $PR_TITLE"
    fi
    if ! grep -q '^### ' <<< "$entries"; then
        entries="### $category"$'\n\n'"$entries"
    fi

    mkdir -p "$OUT_DIR"
    printf '%s\n\nPull request: #%s\n' "$entries" "$PR_NUMBER" > "$OUT_DIR/notes.md"
    printf '## [%s](https://github.com/%s/releases/tag/v%s) - %s\n\n%s\n\n' \
        "$version" "$REPO" "$version" "$(date -u +%Y-%m-%d)" "$entries" > "$OUT_DIR/changelog-section.md"

    local outputs
    outputs=$(printf 'version=%s\nversion_code=%s\ntag=v%s\n' \
        "$version" "$((major * 1000000 + minor * 1000 + patch))" "$version")
    printf '%s\n' "$outputs"
    if [[ -n "${GITHUB_OUTPUT:-}" ]]; then
        printf '%s\n' "$outputs" >> "$GITHUB_OUTPUT"
    fi
}

insert_changelog() {
    local section="${1:?section file required}"
    local changelog="CHANGELOG.md"
    local tmp
    tmp=$(mktemp)
    if grep -q '^## \[' "$changelog"; then
        awk -v section="$section" '
            !done && /^## \[/ { while ((getline line < section) > 0) print line; done = 1 }
            { print }
        ' "$changelog" > "$tmp"
    else
        { cat "$changelog"; printf '\n'; cat "$section"; } > "$tmp"
    fi
    sed -e ':a' -e '/^\n*$/{$d;N;ba' -e '}' "$tmp" > "$changelog"
    rm -f "$tmp"
}

case "${1:-}" in
    prepare) prepare ;;
    insert-changelog) insert_changelog "${2:-}" ;;
    *) echo "usage: $0 prepare | insert-changelog <section-file>" >&2; exit 2 ;;
esac
