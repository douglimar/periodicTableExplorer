#!/usr/bin/env python3
"""Extrai do PubChem as propriedades físicas e atômicas usadas pelo app.

Uso (precisa de internet):
    python3 tools/import_pubchem.py            # atualiza app/src/main/assets/elements/elements.json
    python3 tools/import_pubchem.py --print    # só imprime os valores (uma linha JSON por elemento)

Campos importados: densidade (g/cm³), ponto de fusão e de ebulição (K), raio atômico (pm),
estados de oxidação, energia de ionização (eV), afinidade eletrônica (eV) e ano de descoberta.
Valores ausentes no PubChem ficam nulos; o app mostra "não disponível".
"""
import json
import sys
import urllib.request
from pathlib import Path

URL = "https://pubchem.ncbi.nlm.nih.gov/rest/pug/periodictable/JSON"
TARGET = Path("app/src/main/assets/elements/elements.json")
FIELDS = ("densityGPerCm3", "meltingPointK", "boilingPointK", "vanDerWaalsRadiusPm",
          "oxidationStates", "ionizationEnergyEv", "electronAffinityEv", "yearDiscovered")


def num(value):
    try:
        return float(value) if value not in (None, "") else None
    except ValueError:
        return None


def oxidation(value):
    out = []
    for part in (value or "").replace(" ", "").split(","):
        try:
            out.append(int(part.replace("+", "")))
        except ValueError:
            pass
    return out


def fetch():
    with urllib.request.urlopen(URL, timeout=60) as resp:
        table = json.load(resp)["Table"]
    cols = table["Columns"]["Column"]
    rows = {}
    for row in table["Row"]:
        r = dict(zip(cols, row["Cell"]))
        year = (r.get("YearDiscovered") or "").strip()
        if year.lower() == "ancient":
            year = "ancient"
        rows[int(r["AtomicNumber"])] = {
            "densityGPerCm3": num(r.get("Density")),
            "meltingPointK": num(r.get("MeltingPoint")),
            "boilingPointK": num(r.get("BoilingPoint")),
            "vanDerWaalsRadiusPm": num(r.get("AtomicRadius")),
            "oxidationStates": oxidation(r.get("OxidationStates")),
            "ionizationEnergyEv": num(r.get("IonizationEnergy")),
            "electronAffinityEv": num(r.get("ElectronAffinity")),
            "yearDiscovered": year or None,
        }
    return rows


def main() -> int:
    rows = fetch()
    if "--print" in sys.argv:
        for z in sorted(rows):
            print("PUBCHEM_ROW " + json.dumps({"z": z, **rows[z]}, ensure_ascii=False))
        return 0
    doc = json.loads(TARGET.read_text(encoding="utf-8"))
    for e in doc["elements"]:
        e.update(rows[e["atomicNumber"]])
    for field in FIELDS:
        doc["fieldSources"][field] = "pubchem"
    TARGET.write_text(json.dumps(doc, ensure_ascii=False, indent=1), encoding="utf-8")
    print("elements.json atualizado com dados do PubChem.")
    return 0


if __name__ == "__main__":
    sys.exit(main())
