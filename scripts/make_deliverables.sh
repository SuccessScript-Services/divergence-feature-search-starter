#!/bin/bash
# Build ~/Documents/Deliverables.zip after the recording, in one command:
#     bash scripts/make_deliverables.sh
#
# Deliverables/
#   input 1/             the repo exactly as committed (git HEAD): the team's starter experiment
#   final output 1/      the same repo with the experiment as saved in Weka at the end of the
#                        recording, plus the results.arff that Weka's Experimenter wrote
#   final output 2.csv   the CSV of evaluated runs saved from Weka Explorer during the recording
set -euo pipefail

PROJECT="$(cd "$(dirname "$0")/.." && pwd)"
CSV_NAME="final output 2.csv"
EXP_NAME="Divergence feature search.exp"
OUT="${OUT:-$HOME/Documents/Deliverables.zip}"
OLD="$HOME/Documents/Deliverables-old"

cd "$PROJECT"
[ -f "$CSV_NAME" ] || { echo "Missing '$CSV_NAME'. Save it from Weka Explorer first."; exit 1; }
[ -f results.arff ] || { echo "Missing results.arff. Run the experiment in Weka first."; exit 1; }
git rev-parse --git-dir >/dev/null 2>&1 || { echo "This folder is not a git repo."; exit 1; }
if git diff --quiet HEAD -- "$EXP_NAME"; then
  echo "WARNING: '$EXP_NAME' is unchanged since the commit. Did you save it in the Experimenter?"
fi

WORK="$(mktemp -d)"
trap 'rm -rf "$WORK"' EXIT
D="$WORK/Deliverables"
mkdir -p "$D/input 1" "$D/final output 1"

git archive HEAD | tar -x -C "$D/input 1"
git archive HEAD | tar -x -C "$D/final output 1"
cp -p "$EXP_NAME" "$D/final output 1/$EXP_NAME"
cp -p results.arff "$D/final output 1/results.arff"
cp -p "$CSV_NAME" "$D/$CSV_NAME"

if [ -f "$OUT" ]; then
  mkdir -p "$OLD"
  mv "$OUT" "$OLD/Deliverables-$(date +%Y%m%d-%H%M%S).zip"
fi
(cd "$WORK" && COPYFILE_DISABLE=1 zip -qrX "$OUT" Deliverables)

echo "input 1 = commit $(git rev-parse --short HEAD) ($(git log -1 --format=%s HEAD))"
echo "wrote $OUT"
unzip -l "$OUT" | tail -n +4 | sed '$d' | sed '$d'
