#!/usr/bin/env bash
# Larva leaks analysis ("when do I forget to spend larva"), end to end. Method and output: knowhow/forget-analysis.md
#
# usage:
#   run_forget_analysis.sh --out <dir> --replays <folder|zip|file>... --find-players [--from yyyy-mm-dd] [--to yyyy-mm-dd]
#   run_forget_analysis.sh --out <dir> --replays <folder|zip|file>... --players <key,key> [--from d] [--to d] [--focus d]
#
#   --out        output folder (created): replays/ (extracted zips), forget.csv, forget.err, forget.json, report.html,
#                report-artifact.html
#   --replays    folders are searched recursively; zips are extracted into <out>/replays/<zip name>/ first
#   --players    identity keys (region-S2-realm-id) of the player's accounts, comma separated; find them with --find-players
#   --from/--to  game dates (local date of the game), both included
#   --focus      date the player started working on something; marked on the charts, before/after compared
#   --scelight   Scelight install folder (default: $SCELIGHT_HOME)
#   --java       Java 8 binary (default: /usr/lib/jvm/java-8-openjdk-amd64/bin/java)
#
# Scelight must not be running: the CLI boots Scelight's runtime, which allows one instance only. A second instance exits
# with code 0 and no output.
set -euo pipefail

HERE="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO="$(cd "$HERE/../../.." && pwd)"
MODULE="$REPO/LarvaSecondsLostExtMod"
JAVA8="/usr/lib/jvm/java-8-openjdk-amd64/bin/java"
SCELIGHT="${SCELIGHT_HOME:-}"
OUT="" PLAYERS="" FIND=0 FROM="" TO="" FOCUS=""
REPLAYS=()

die() { echo "ERROR: $*" >&2; exit 1; }

while [ $# -gt 0 ]; do
  case "$1" in
    --out) OUT="$2"; shift 2 ;;
    --players) PLAYERS="$2"; shift 2 ;;
    --find-players) FIND=1; shift ;;
    --from) FROM="$2"; shift 2 ;;
    --to) TO="$2"; shift 2 ;;
    --focus) FOCUS="$2"; shift 2 ;;
    --scelight) SCELIGHT="$2"; shift 2 ;;
    --java) JAVA8="$2"; shift 2 ;;
    --replays) shift; while [ $# -gt 0 ] && [[ "$1" != --* ]]; do REPLAYS+=("$1"); shift; done ;;
    -h|--help) sed -n '2,20p' "$0"; exit 0 ;;
    *) die "unknown argument $1 (see --help)" ;;
  esac
done

[ -n "$OUT" ] || die "--out is required"
[ ${#REPLAYS[@]} -gt 0 ] || die "--replays is required"
[ "$FIND" = 1 ] || [ -n "$PLAYERS" ] || die "--players or --find-players is required"
[ -n "$SCELIGHT" ] && [ -d "$SCELIGHT/mod" ] || die "Scelight install not found; set SCELIGHT_HOME or pass --scelight"
[ -x "$JAVA8" ] || die "Java 8 not found at $JAVA8 (pass --java)"
# Only real JVMs (process name java), so a shell whose command line merely mentions these names does not count.
if pgrep -a java 2>/dev/null | grep -q 'hu\.sllauncher\.ScelightLauncher\|io\.github\.minetonight\.larvasecondslostextmod\.'; then
  die "a Scelight JVM is running (pgrep -a java); stop it first, it holds Scelight's single-instance lock"
fi

mkdir -p "$OUT/replays"
OUT="$(cd "$OUT" && pwd)"
INPUTS=()
for r in "${REPLAYS[@]}"; do
  if [[ "$r" == *.zip ]]; then
    dest="$OUT/replays/$(basename "$r" .zip)"
    mkdir -p "$dest"
    echo "extracting $r"
    unzip -q -n "$r" -d "$dest"
    INPUTS+=("$dest")
  else
    INPUTS+=("$(cd "$(dirname "$r")" && pwd)/$(basename "$r")")
  fi
done

echo "compiling the module"
(cd "$MODULE" && ant -q COMPILE >/dev/null) || die "ant COMPILE failed in $MODULE"

CP="$MODULE/bin:$REPO/ScelightExtModSDK/Scelight-ext-mod-api/1.5.2/lib/scelight-ext-mod-api-1.5.2.jar"
for jar in "$MODULE"/lib/*.jar "$SCELIGHT"/mod/app/*/*.sldat "$SCELIGHT"/mod/app-libs/*/*.sldat "$SCELIGHT"/mod/launcher/*/*.sldat \
           "$SCELIGHT"/mod/sc2-t/*/*.sldat "$SCELIGHT"/mod/sc2-bd/*/*.sldat; do
  CP="$CP:$jar"
done

ARGS=(--scelight-app-dir "$SCELIGHT" --replays "${INPUTS[@]}")
[ -n "$FROM" ] && ARGS+=(--from "$FROM")
[ -n "$TO" ] && ARGS+=(--to "$TO")
if [ "$FIND" = 1 ]; then ARGS+=(--find-players); else ARGS+=(--players "$PLAYERS"); fi

echo "running LarvaForgetContextDumpCli (about 0.3 s per replay)"
# The module folder holds boot-settings.xml, which Scelight's bootstrap reads from the working directory.
(cd "$MODULE" && "$JAVA8" -Xmx3g -cp "$CP" io.github.minetonight.larvasecondslostextmod.LarvaForgetContextDumpCli "${ARGS[@]}") \
  > "$OUT/forget.csv" 2> "$OUT/forget.err" || die "the CLI failed, see $OUT/forget.err"

echo "skipped files by reason:"
grep '^# ' "$OUT/forget.csv" | sed -E 's/.*: ([^(]*).*/\1/' | sort | uniq -c | sort -rn || true

if [ "$FIND" = 1 ]; then
  echo; echo "Zerg players in the ladder 1v1 games (identity key, name, games):"
  grep '^player,' "$OUT/forget.csv" | sort -t, -k4 -rn | cut -d, -f2- | head -20
  exit 0
fi

GAMES=$(grep -c '^game,' "$OUT/forget.csv" || true)
[ "$GAMES" -gt 0 ] || die "no games analysed: check the identity keys, the dates and $OUT/forget.err"
echo "$GAMES games analysed"

AN=("$OUT/forget.csv" "$OUT/forget.json")
[ -n "$FOCUS" ] && AN+=(--focus "$FOCUS")
python3 -I "$HERE/analyze.py" "${AN[@]}" > "$OUT/analyze.log"
python3 -I "$HERE/extras.py" "$OUT/forget.csv" "$OUT/forget.json" > "$OUT/extras.log"
python3 -I "$HERE/build_report.py" "$OUT/forget.json" "$OUT/report-artifact.html" "$OUT/report.html"
echo "done: $OUT/report.html"
