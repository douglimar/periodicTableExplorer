#!/usr/bin/env python3
"""Confere as permissões do manifesto final (já mesclado com as dependências).

Uso: python3 tools/check_manifest.py <AndroidManifest.xml mesclado>
Falha se aparecer o identificador de publicidade ou qualquer permissão sensível.
"""
import sys
import xml.etree.ElementTree as ET

ANDROID = "{http://schemas.android.com/apk/res/android}"
FORBIDDEN_PREFIXES = (
    "com.google.android.gms.permission.AD_ID",
    "android.permission.ACCESS_ADSERVICES",
    "android.permission.ACCESS_FINE_LOCATION",
    "android.permission.ACCESS_COARSE_LOCATION",
    "android.permission.ACCESS_BACKGROUND_LOCATION",
    "android.permission.READ_CONTACTS",
    "android.permission.GET_ACCOUNTS",
    "android.permission.CAMERA",
    "android.permission.RECORD_AUDIO",
    "android.permission.READ_PHONE",
    "android.permission.CALL_PHONE",
    "android.permission.READ_EXTERNAL_STORAGE",
    "android.permission.WRITE_EXTERNAL_STORAGE",
    "android.permission.READ_MEDIA",
    "android.permission.POST_NOTIFICATIONS",
)


def main() -> int:
    root = ET.parse(sys.argv[1]).getroot()
    perms = sorted(
        p.get(f"{ANDROID}name")
        for tag in ("uses-permission", "uses-permission-sdk-23")
        for p in root.iter(tag)
    )
    print("Permissões no manifesto final:")
    for p in perms:
        print("  ", p)
    bad = [p for p in perms if p.startswith(FORBIDDEN_PREFIXES)]
    app_id = None
    for meta in root.iter("meta-data"):
        if meta.get(f"{ANDROID}name") == "com.google.android.gms.ads.APPLICATION_ID":
            app_id = meta.get(f"{ANDROID}value")
    if not app_id:
        print("ERRO: falta com.google.android.gms.ads.APPLICATION_ID")
        return 1
    for p in bad:
        print("ERRO: permissão proibida para um app usado por crianças:", p)
    return 1 if bad else 0


if __name__ == "__main__":
    sys.exit(main())
