#!/usr/bin/env bash
# Builds and signs the app for Google Play on a Chromebook or another Debian computer, without Android Studio.
#
#   bash tools/chromebook.sh
#
# Safe to run again: it skips what is already there. The signing key stays in ~/amber-key and never gets into the project.
set -euo pipefail
cd "$(dirname "$0")/.."

SDK="$HOME/android-sdk"
KEY="$HOME/amber-key/upload.p12"
TOOLS="https://dl.google.com/android/repository/commandlinetools-linux-14742923_latest.zip"
BUNDLE="app/build/outputs/bundle/release/app-release.aab"

say() { printf '\n==> %s\n' "$*"; }
stop() { printf '\nSTOP: %s\n' "$*" >&2; exit 1; }

say "1/6 Checking this computer"
[ "$(uname -m)" = x86_64 ] || stop "This computer has an ARM processor. The build tools of Android need Intel or AMD."
free=$(df --output=avail -BG "$HOME" | tail -1 | tr -dc '0-9')
[ -d "$SDK/platforms" ] || [ "$free" -ge 8 ] || stop "Only $free GB free. Give Linux at least 15 GB in the ChromeOS settings."

say "2/6 Installing Java and tools (asks for nothing on a Chromebook)"
sudo apt-get update -q
java=openjdk-21-jdk-headless
[ -n "$(apt-cache search --names-only "^$java\$")" ] || java=openjdk-17-jdk-headless
sudo apt-get install -y -q curl unzip "$java"

say "3/6 Installing the Android SDK"
export ANDROID_HOME="$SDK"
manager="$SDK/cmdline-tools/latest/bin/sdkmanager"
if [ ! -x "$manager" ]; then
  work=$(mktemp -d)
  curl -fL --proto '=https' -o "$work/tools.zip" "$TOOLS"
  unzip -q "$work/tools.zip" -d "$work"
  mkdir -p "$SDK/cmdline-tools"
  rm -rf "$SDK/cmdline-tools/latest"
  mv "$work/cmdline-tools" "$SDK/cmdline-tools/latest"
  rm -rf "$work"
fi
echo "Google shows its licences now. Read them, and type y and Enter to accept each one."
"$manager" --licenses
"$manager" "platform-tools" "platforms;android-37.0" "build-tools;36.0.0"

say "4/6 Testing and building. The first time this can take a while."
./gradlew --no-daemon :app:testDebugUnitTest :app:bundleRelease

say "5/6 Signing"
if [ -f "$KEY" ]; then
  read -rsp "Password of your signing key: " KEY_PASSWORD; echo
else
  echo "You get a signing key now. Without this key and its password you cannot simply publish updates."
  echo "Think of a password of at least 12 characters and write it down. You do not see it while you type."
  read -rsp "New password: " KEY_PASSWORD; echo
  read -rsp "Once more: " again; echo
  [ "$KEY_PASSWORD" = "$again" ] || stop "The passwords are not the same. Run this again."
  [ "${#KEY_PASSWORD}" -ge 12 ] || stop "This password is too short. Run this again."
fi
# Through the environment, because other programs could read a password on the command line
export KEY_PASSWORD
if [ ! -f "$KEY" ]; then
  mkdir -p "$(dirname "$KEY")"
  chmod 700 "$(dirname "$KEY")"
  keytool -genkeypair -keystore "$KEY" -storetype PKCS12 -storepass:env KEY_PASSWORD -alias upload \
    -keyalg RSA -keysize 4096 -validity 10000 -dname "CN=NoKiBaNL"
  chmod 600 "$KEY"
fi
version=$(sed -n 's/.*versionName = "\(.*\)".*/\1/p' app/build.gradle.kts)
result="$HOME/Amber-Console-$version.aab"
jarsigner -keystore "$KEY" -storepass:env KEY_PASSWORD -sigalg SHA256withRSA -digestalg SHA-256 \
  -signedjar "$result" "$BUNDLE" upload >/dev/null || stop "Signing failed. Is the password right?"

say "6/6 Checking the signature"
case "$(jarsigner -verify "$result")" in *"jar verified"*) ;; *) stop "The signature is not right." ;; esac
echo "Done. Upload this file to Google Play: $result"
echo "In the Files app you find it under Linux files."
echo "Copy the folder amber-key to a safe place that only you can open."
