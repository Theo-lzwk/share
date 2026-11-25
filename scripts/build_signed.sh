#!/bin/sh
set -eu

project_dir=$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)
android_sdk_dir=${ANDROID_SDK_ROOT:-/Users/chenzezeya/Library/Android/sdk}
build_tools_dir=${BUILD_TOOLS_DIR:-$android_sdk_dir/build-tools/36.0.0}
keystore_password=${SHARE_KEYSTORE_PASSWORD:?Set SHARE_KEYSTORE_PASSWORD from signing/Share_release_签名说明.md}
# Project version, e.g. 4.0.0 or 4.0.1-rc.1. A legacy suffix such as foldable.1-rc.2
# is still accepted and prefixed with the upstream version (see docs/VERSIONING.md).
build_version=${SHARE_BUILD_VERSION:?Set SHARE_BUILD_VERSION, e.g. 4.0.1-rc.1 (see docs/VERSIONING.md)}
upstream_version=$(sed -n 's/^ *versionName: *//p' "$project_dir/decoded/share_full/apktool.yml" | tr -d "'\"\r")
case "$build_version" in
  [0-9]*) project_version=$build_version ;;
  *) project_version=$upstream_version-$build_version ;;
esac

# Release key. From 4.0.1 on, builds are signed with this key only.
# 4.0.0 was the bridge release: it also carried the old key's rotation proof, so
# copies signed with the old key could update in place. To re-sign such a bridge
# build, set SHARE_SIGNING_LINEAGE=signing/Share_rotation.lineage and
# SHARE_OLD_KEYSTORE_PASSWORD; the old key then signs v1/v2 and the new key v3.
keystore=${SHARE_KEYSTORE:-$project_dir/signing/Share_release.keystore}
key_alias=${SHARE_KEY_ALIAS:-share-release}
lineage=${SHARE_SIGNING_LINEAGE:-}
old_keystore=${SHARE_OLD_KEYSTORE:-$project_dir/signing/Share_floating_navigation.keystore}
old_key_alias=${SHARE_OLD_KEY_ALIAS:-share-floating}

unsigned_apk="$project_dir/decoded/share_full/dist/Share_unsigned.apk"
aligned_apk="$project_dir/decoded/share_full/dist/Share_aligned.apk"
output_dir="$project_dir/output/release"
output_apk="$output_dir/Share-$project_version.apk"

if [ -e "$output_apk" ]; then
  echo "Refusing to overwrite $output_apk; bump the version instead (docs/VERSIONING.md)." >&2
  exit 1
fi
if [ -n "$lineage" ]; then
  [ -f "$lineage" ] || { echo "SHARE_SIGNING_LINEAGE points to a missing file: $lineage" >&2; exit 1; }
  : "${SHARE_OLD_KEYSTORE_PASSWORD:?Set SHARE_OLD_KEYSTORE_PASSWORD: $lineage rotates from the old key, which still signs}"
fi
mkdir -p "$output_dir"

# Windows (Git Bash): build-tools ships apksigner.bat instead of a shell script.
apksigner="$build_tools_dir/apksigner"
[ -e "$apksigner" ] || apksigner="$build_tools_dir/apksigner.bat"
# Read passwords from the environment so they never appear on a command line.
[ -n "$keystore_password" ] && export SHARE_KEYSTORE_PASSWORD

printf '%s\n' "$project_version" > "$project_dir/decoded/share_full/assets/foldable_version.txt"
java -jar "$project_dir/tools/apktool.jar" b "$project_dir/decoded/share_full" -o "$unsigned_apk" -f
"$build_tools_dir/zipalign" -f -p 4 "$unsigned_apk" "$aligned_apk"
if [ -n "$lineage" ]; then
  export SHARE_OLD_KEYSTORE_PASSWORD
  "$apksigner" sign \
    --ks "$old_keystore" \
    --ks-key-alias "$old_key_alias" \
    --ks-pass env:SHARE_OLD_KEYSTORE_PASSWORD \
    --key-pass env:SHARE_OLD_KEYSTORE_PASSWORD \
    --next-signer \
    --ks "$keystore" \
    --ks-key-alias "$key_alias" \
    --ks-pass env:SHARE_KEYSTORE_PASSWORD \
    --key-pass env:SHARE_KEYSTORE_PASSWORD \
    --lineage "$lineage" \
    --rotation-min-sdk-version 28 \
    --v1-signing-enabled true \
    --v2-signing-enabled true \
    --v3-signing-enabled true \
    --v4-signing-enabled false \
    --out "$output_apk" \
    "$aligned_apk"
else
  "$apksigner" sign \
    --ks "$keystore" \
    --ks-key-alias "$key_alias" \
    --ks-pass env:SHARE_KEYSTORE_PASSWORD \
    --key-pass env:SHARE_KEYSTORE_PASSWORD \
    --v1-signing-enabled true \
    --v2-signing-enabled true \
    --v3-signing-enabled true \
    --v4-signing-enabled false \
    --out "$output_apk" \
    "$aligned_apk"
fi
"$build_tools_dir/zipalign" -c 4 "$output_apk"
"$apksigner" verify --verbose --print-certs "$output_apk"
shasum -a 256 "$output_apk" 2>/dev/null || sha256sum "$output_apk"
