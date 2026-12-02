#!/usr/bin/env python3
"""Compara os dados empacotados com a tabela periódica do PubChem.

Precisa de internet (roda no CI). Uso: python3 tools/crosscheck_pubchem.py
Sai com código 1 se houver divergências além da tolerância.
"""
import json
import sys
import urllib.request
from pathlib import Path

URL = "https://pubchem.ncbi.nlm.nih.gov/rest/pug/periodictable/JSON"
MASS_REL_TOL = 0.01   # PubChem arredonda massas de forma diferente da IUPAC
EN_ABS_TOL = 0.05
# Divergências conhecidas e justificadas (documente a fonte ao adicionar uma).
KNOWN_DIFFERENCES = {
    # Laurêncio: o NIST registra o estado fundamental 7s2 7p1, confirmado pela medida de
    # ionização de Sato et al., Nature 520, 209 (2015). O PubChem traz 6d1.
    (103, "configuração"),
}
STATE_MAP = {"Solid": "solid", "Liquid": "liquid", "Gas": "gas"}


def main() -> int:
    ours = json.loads(Path("app/src/main/assets/elements/elements.json").read_text(encoding="utf-8"))
    names = json.loads(Path("app/src/main/assets/elements/i18n/en.json").read_text(encoding="utf-8"))["elements"]
    with urllib.request.urlopen(URL, timeout=60) as resp:
        table = json.load(resp)["Table"]
    cols = table["Columns"]["Column"]
    remote = {}
    for row in table["Row"]:
        r = dict(zip(cols, row["Cell"]))
        remote[int(r["AtomicNumber"])] = r

    problems = []
    for e in ours["elements"]:
        z = e["atomicNumber"]
        r = remote.get(z)
        if r is None:
            problems.append(f"Z={z}: ausente no PubChem")
            continue
        if r["Symbol"] != e["symbol"]:
            problems.append(f"Z={z}: símbolo {e['symbol']} x {r['Symbol']}")
        if r["Name"].lower() not in {names[str(z)]["name"].lower(), "aluminum" if z == 13 else "", "cesium" if z == 55 else "", "sulphur" if z == 16 else ""}:
            problems.append(f"Z={z}: nome {names[str(z)]['name']} x {r['Name']}")
        if r.get("AtomicMass"):
            pm = float(r["AtomicMass"])
            if abs(pm - e["atomicMass"]) / pm > MASS_REL_TOL:
                problems.append(f"Z={z}: massa {e['atomicMass']} x {pm}")
        pen = r.get("Electronegativity")
        if pen and e["electronegativityPauling"] is not None:
            if abs(float(pen) - e["electronegativityPauling"]) > EN_ABS_TOL:
                problems.append(f"Z={z}: eletronegatividade {e['electronegativityPauling']} x {pen}")
        elif pen and e["electronegativityPauling"] is None:
            problems.append(f"Z={z}: PubChem tem eletronegatividade {pen}, nós não")
        elif not pen and e["electronegativityPauling"] is not None:
            problems.append(f"Z={z}: nós temos eletronegatividade {e['electronegativityPauling']}, PubChem não")
        for ours_key, theirs_key in (("densityGPerCm3", "Density"), ("meltingPointK", "MeltingPoint"),
                                     ("boilingPointK", "BoilingPoint"), ("vanDerWaalsRadiusPm", "AtomicRadius")):
            theirs = r.get(theirs_key)
            mine = e.get(ours_key)
            if bool(theirs) != (mine is not None) or (theirs and abs(float(theirs) - mine) > 1e-6 * max(1.0, abs(mine))):
                problems.append(f"Z={z}: {ours_key} {mine} x {theirs}")
        st = STATE_MAP.get(r.get("StandardState", ""))
        if st and e["standardState"] != "unknown" and st != e["standardState"]:
            problems.append(f"Z={z}: estado {e['standardState']} x {st}")
        pc = (r.get("ElectronConfiguration") or "").split("(")[0].strip()
        if pc and (z, "configuração") not in KNOWN_DIFFERENCES:
            theirs = sorted(pc.replace("]", "] ").split())
            if theirs != sorted(e["electronConfiguration"].split()):
                problems.append(f"Z={z}: configuração '{e['electronConfiguration']}' x '{pc}'")

    for p in problems:
        print("DIVERGÊNCIA:", p)
    print(f"{len(problems)} divergência(s) com o PubChem.")
    return 1 if problems else 0


if __name__ == "__main__":
    sys.exit(main())
