#!/usr/bin/env bash
# Merges the 1.20.4 mob translator cases into the stock Fountain bridge jar.
#
# Why: the shipped server_jars/fountain-0.0.1 jar comes from Apace-Rework and
# carries the RemotePlayer classes (multiplayer - kicking the second player is
# the 27.11 incident). The fork builds do NOT have them, so a fork jar must
# never ship as-is. The mob support is a single-file change (EntityTranslator:
# sniffer/camel through the generic Mob pair), so the correct content-channel
# artifact is the STOCK jar + EntityTranslator recompiled against the stock
# jar itself (linkage guaranteed) and overlaid.
#
# The overlay source is the pre-migration EntityTranslator (steveice10
# packages, as bundled in the stock jar) with the sniffer/camel cases from
# the fork's fefed52.
#
# Usage: merge_bridge_jar.sh <stock.jar> <overlay-dir> <output.jar>
#   overlay-dir contains EntityTranslator.java (the stock-adapted source)
# Environment: JAVAC/JAR (default: PATH, then /tmp/jdk21), ANNOTATIONS_JAR
set -euo pipefail

STOCK="$1"
OVERLAY_DIR="$2"
OUT="$3"

# Absolutyzacja wszystkich sciezek: jar uf uruchamia sie po cd do $WORK/classes,
# wiec wzgledne OUT (jak w CI: target/...) nie istnieje z tamtad i padal na
# createTempFileInSameDirectoryAs. OUT_DIR gwarantuje katalog docelowy.
STOCK=$(readlink -f "$STOCK")
OVERLAY_DIR=$(readlink -f "$OVERLAY_DIR")
OUT_DIR=$(dirname "$OUT")
mkdir -p "$OUT_DIR"
OUT=$(cd "$OUT_DIR" && pwd)/$(basename "$OUT")

SCRIPT_DIR=$(cd "$(dirname "$0")" && pwd)
ANNOTATIONS_JAR=${ANNOTATIONS_JAR:-$(dirname "$(readlink -f "$0")")/annotations.jar}
JAVAC=${JAVAC:-$(command -v javac || echo /tmp/jdk21/bin/javac)}
JAR=${JAR:-$(command -v jar || echo /tmp/jdk21/bin/jar)}

WORK=$(mktemp -d)
trap 'rm -rf "$WORK"' EXIT

# compile the overlay against the stock jar's own classes: everything it
# references resolves exactly as it will at runtime
mkdir -p "$WORK/classes"
"$JAVAC" --release 17 -nowarn -cp "$STOCK:$ANNOTATIONS_JAR" -d "$WORK/classes" \
    "$OVERLAY_DIR/EntityTranslator.java"

# the class + its synthetic switch-map inner classes (string + enum switch,
# one or two depending on the javac version)
find "$WORK/classes" -name 'EntityTranslator*.class' | wc -l | grep -qE '^[23]$' \
    || { echo "unexpected EntityTranslator class file count" >&2; exit 1; }

cp "$STOCK" "$OUT"
cd "$WORK/classes"
"$JAR" uf "$OUT" $(find micheal65536/fountain/utils -name 'EntityTranslator*.class')

echo "OK: $OUT"
