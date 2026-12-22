#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
if ! command -v git >/dev/null 2>&1; then
  echo "Git is not installed." >&2
  exit 1
fi
if [ ! -d .git ]; then git init -b main; fi
git add .
if [ -n "$(git status --porcelain)" ]; then
  git commit -m "Initial Rick and Morty Fabric 1.20.1 mod"
fi
if ! git remote get-url origin >/dev/null 2>&1; then
  git remote add origin https://github.com/Dkek123/rick-and-morty-fabric-1.20.1.git
fi
git push -u origin main
