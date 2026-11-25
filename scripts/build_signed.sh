#!/bin/sh
set -eu

project_dir=$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)
android_sdk_dir=${ANDROID_SDK_ROOT:-/Users/chenzezeya/Library/Android/sdk}
build_tools_dir=${BUILD_TOOLS_DIR:-$android_sdk_dir/build-tools/36.0.0}
keystore_password=${SHARE_KEYSTORE_PASSWORD:?Set SHARE_KEYSTORE_PASSWORD from signing/Share_floating_navigation_签名说明.md}
# Project version suffix, e.g. foldable.1-rc.2 (see docs/VERSIONING.md).
build_version=${SHARE_BUILD_VERSION:?Set SHARE_BUILD_VERSION, e.g. foldable.1-rc.2 (see docs/VERSIONING.md)}
upstream_version=$(sed -n 's/^ *versionName: *//p' "$project_dir/decoded/share_full/apktool.yml" | tr -d "'\"\r")

unsigned_apk="$project_dir/decoded/share_full/dist/Share_unsigned.apk"
aligned_apk="$project_dir/decoded/share_full/dist/Share_aligned.apk"
output_dir="$project_dir/output/release"
output_apk="$output_dir/Share-$upstream_version-$build_version.apk"

if [ -e "$output_apk" ]; then
  echo "Refusing to overwrite $output_apk; bump the rc number instead (docs/VERSIONING.md)." >&2
  exit 1
fi
mkdir -p "$output_dir"

# Windows (Git Bash): build-tools ships apksigner.bat instead of a shell script.
apksigner="$build_tools_dir/apksigner"
[ -e "$apksigner" ] || apksigner="$build_tools_dir/apksigner.bat"
# Read the password from the environment so it never appears on a command line.
[ -n "$keystore_password" ] && export SHARE_KEYSTORE_PASSWORD

printf '%s-%s\n' "$upstream_version" "$build_version" > "$project_dir/decoded/share_full/assets/foldable_version.txt"
java -jar "$project_dir/tools/apktool.jar" b "$project_dir/decoded/share_full" -o "$unsigned_apk" -f
"$build_tools_dir/zipalign" -f -p 4 "$unsigned_apk" "$aligned_apk"
"$apksigner" sign \
  --ks "$project_dir/signing/Share_floating_navigation.keystore" \
  --ks-key-alias share-floating \
  --ks-pass env:SHARE_KEYSTORE_PASSWORD \
  --key-pass env:SHARE_KEYSTORE_PASSWORD \
  --v1-signing-enabled true \
  --v2-signing-enabled true \
  --v3-signing-enabled true \
  --v4-signing-enabled false \
  --out "$output_apk" \
  "$aligned_apk"
"$build_tools_dir/zipalign" -c 4 "$output_apk"
"$apksigner" verify --verbose --print-certs "$output_apk"
shasum -a 256 "$output_apk" 2>/dev/null || sha256sum "$output_apk"
