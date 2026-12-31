#!/bin/bash
# Answers the current quiz section all the way through, then leaves the result screen on.
for n in $(seq 1 15); do
  python3 ci/tap.py tap-option || true
  sleep 1
  python3 ci/tap.py tap "السؤال اللي بعده" || python3 ci/tap.py tap "شوف النتيجة" || true
  sleep 1
done
