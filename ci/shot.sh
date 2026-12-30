#!/bin/bash
set -e
mkdir -p shots
adb exec-out screencap -p > "shots/$1.png"
echo "shot $1"
