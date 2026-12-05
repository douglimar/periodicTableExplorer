#!/usr/bin/env bash
# Captura as telas da ficha da Play Store num emulador já ligado.
# Uso: tools/store_screenshots.sh <pasta de saída> [locales...]
# Requer o APK debug e o de testes já instalados (./gradlew installDebug installDebugAndroidTest).
set -euo pipefail

OUT="${1:?pasta de saída}"; shift
LOCALES=("$@")
[ $# -eq 0 ] && LOCALES=(en-US pt-BR)
PKG=com.periodicexplorer.debug
RUNNER=$PKG.test/androidx.test.runner.AndroidJUnitRunner
CLASS=com.periodicexplorer.store.StoreScreenshotsTest

# Sem rede: o app é offline e nenhum anúncio de teste aparece nas capturas.
adb shell cmd connectivity airplane-mode enable || true
adb shell svc wifi disable || true
adb shell svc data disable || true

# Barra de status limpa (modo demonstração).
adb shell settings put global sysui_demo_allowed 1
demo() { adb shell am broadcast -a com.android.systemui.demo -e command "$@" >/dev/null; }
demo enter
demo clock -e hhmm 1000
demo battery -e level 100 -e plugged false
demo network -e wifi show -e level 4 -e mobile hide -e airplane hide
demo notifications -e visible false

run() {
  local locale="$1" mode="$2"
  adb shell am instrument -w -e class "$CLASS" -e storeShots "$mode" "$RUNNER" | tee /tmp/instrument.log
  grep -q "OK (1 test)" /tmp/instrument.log || { echo "Falha na captura ($locale/$mode)"; exit 1; }
}

for locale in "${LOCALES[@]}"; do
  echo "== $locale =="
  adb shell pm clear "$PKG" >/dev/null
  adb shell cmd locale set-app-locales "$PKG" --locales "$locale"
  adb shell cmd uimode night no
  run "$locale" full
  adb shell cmd uimode night yes
  sleep 2
  run "$locale" dark
  adb shell cmd uimode night no

  mkdir -p "$OUT/$locale"
  for f in $(adb shell run-as "$PKG" ls files/store | tr -d '\r'); do
    adb exec-out run-as "$PKG" cat "files/store/$f" > "$OUT/$locale/$f"
  done
  ls -la "$OUT/$locale"
done
