#!/usr/bin/env bash
# Creates your upload key + keystore.properties. Run once, then BACK UP the .jks file and passwords.
set -euo pipefail
cd "$(dirname "$0")"
if [ -f upload-keystore.jks ]; then echo "upload-keystore.jks already exists"; exit 1; fi
read -rsp "Choose a keystore password (min 6 chars): " PW; echo
keytool -genkeypair -v -keystore upload-keystore.jks -keyalg RSA -keysize 2048 -validity 10000 \
  -alias upload -storepass "$PW" -keypass "$PW"
cat > keystore.properties <<PROPS
storeFile=upload-keystore.jks
storePassword=$PW
keyAlias=upload
keyPassword=$PW
PROPS
echo "Done. keystore.properties and upload-keystore.jks are git-ignored. Back them up somewhere safe."
