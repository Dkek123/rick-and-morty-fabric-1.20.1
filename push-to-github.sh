#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "$0")" && pwd)"
REPO_URL="https://github.com/Dkek123/rick-and-morty-fabric-1.20.1.git"
UPDATE_BRANCH="upgrade/v0.3.0"
command -v git >/dev/null 2>&1 || { echo "Git is not installed." >&2; exit 1; }
TMP="$(mktemp -d)"
trap 'rm -rf "$TMP"' EXIT

git clone "$REPO_URL" "$TMP/repo"
cd "$TMP/repo"
BASE_BRANCH="$(git branch --show-current)"
if [[ -z "$BASE_BRANCH" ]]; then
  git checkout -B main
  TARGET_BRANCH=main
else
  if git ls-remote --exit-code --heads origin "$UPDATE_BRANCH" >/dev/null 2>&1; then
    git fetch origin "+refs/heads/$UPDATE_BRANCH:refs/remotes/origin/$UPDATE_BRANCH"
    git checkout -B "$UPDATE_BRANCH" "origin/$UPDATE_BRANCH"
  else
    git checkout -b "$UPDATE_BRANCH"
  fi
  TARGET_BRANCH="$UPDATE_BRANCH"
fi

# Overlay the mod files on a fresh clone. Existing main stays untouched;
# non-empty repos receive a review branch instead of a direct main push.
tar -C "$ROOT" \
  --exclude=.git --exclude=.gradle --exclude=build --exclude=out --exclude=run --exclude=.idea \
  -cf - . | tar -C "$TMP/repo" -xf -
rm -f \
  "$TMP/repo/src/main/java/dev/dkk/rickmorty/entity/PortalCloudEntity.java" \
  "$TMP/repo/src/main/java/dev/dkk/rickmorty/entity/FreezeProjectileEntity.java"

git add --all
if ! git diff --cached --quiet; then
  git commit -m "Upgrade Rick and Morty Fabric mod to v0.3.0"
fi
git push --set-upstream origin "$TARGET_BRANCH"
if [[ "$TARGET_BRANCH" == "$UPDATE_BRANCH" ]]; then
  echo "Pushed to $UPDATE_BRANCH. Review the branch and open a Pull Request into main."
else
  echo "Repository was empty: pushed project to main. Check GitHub Actions."
fi
