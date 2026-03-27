#!/bin/bash
shopt -s globstar nullglob
# Run all semantic analyzer tests and report pass/fail with diffs.
# Usage: ./run_tests.sh [filter]
#   filter: optional substring to filter test paths (e.g. "WHILE" or "ASSIGN")

PASS=0
FAIL=0
SKIP=0
FILTER="${1:-}"

cd firstname_lastname || { echo "ERROR: firstname_lastname/ not found"; exit 1; }

if [ ! -f luca_sem ]; then
   echo "ERROR: luca_sem not found. Run 'make' inside firstname_lastname/ first."
   exit 1
fi

for luc in tests/**/*.luc; do
   [ -f "$luc" ] || continue
   out="${luc%.luc}.out"
   [ -f "$out" ] || { SKIP=$((SKIP+1)); continue; }

   if [ -n "$FILTER" ] && [[ "$luc" != *"$FILTER"* ]]; then
      continue
   fi

   actual=$(./luca_sem "$luc" 2>/dev/null)
   expected=$(cat "$out")

   if [ "$actual" = "$expected" ]; then
      PASS=$((PASS+1))
   else
      FAIL=$((FAIL+1))
      echo "FAIL: $luc"
      diff <(echo "$expected") <(echo "$actual")
      echo "---"
   fi
done

echo ""
echo "Results: $PASS passed, $FAIL failed, $SKIP skipped (no .out file)"
