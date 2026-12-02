#!/usr/bin/env python3
"""Valida os dados científicos empacotados no app (sem acesso à internet).

Uso: python3 tools/validate_data.py [app/src/main/assets]
Falha (exit 1) se algum dado estiver inconsistente.
"""
import json
import re
import sys
from pathlib import Path

CATEGORIES = {
    "alkali_metal", "alkaline_earth_metal", "transition_metal", "post_transition_metal",
    "metalloid", "nonmetal", "halogen", "noble_gas", "lanthanide", "actinide",
}
STATES = {"solid", "liquid", "gas", "unknown"}
CORES = {"[He]": 2, "[Ne]": 10, "[Ar]": 18, "[Kr]": 36, "[Xe]": 54, "[Rn]": 86}
SUBSHELL_CAPACITY = {"s": 2, "p": 6, "d": 10, "f": 14}
REQUIRED_LOCALES = ["en", "pt-BR"]


def electrons_in(config: str) -> int:
    total = 0
    for token in config.split():
        if token in CORES:
            total += CORES[token]
            continue
        m = re.fullmatch(r"(\d)([spdf])(\d+)", token)
        if not m:
            raise ValueError(f"token inválido '{token}'")
        count = int(m.group(3))
        if count > SUBSHELL_CAPACITY[m.group(2)]:
            raise ValueError(f"subcamada acima da capacidade '{token}'")
        total += count
    return total


def main() -> int:
    root = Path(sys.argv[1] if len(sys.argv) > 1 else "app/src/main/assets")
    doc = json.loads((root / "elements/elements.json").read_text(encoding="utf-8"))
    errors = []
    elements = doc["elements"]
    if not isinstance(doc.get("dataVersion"), int) or doc["dataVersion"] < 1:
        errors.append("dataVersion ausente ou inválida")
    if len(elements) != 118:
        errors.append(f"esperados 118 elementos, encontrados {len(elements)}")
    source_ids = {s["id"] for s in doc["sources"]}
    for field, sid in doc["fieldSources"].items():
        if sid not in source_ids:
            errors.append(f"fonte '{sid}' do campo {field} não declarada")

    symbols, positions = set(), set()
    for i, e in enumerate(elements, start=1):
        z = e["atomicNumber"]
        tag = f"Z={z} ({e.get('symbol')})"
        if z != i:
            errors.append(f"{tag}: fora de ordem, esperado {i}")
        if not re.fullmatch(r"[A-Z][a-z]?", e["symbol"]):
            errors.append(f"{tag}: símbolo inválido")
        if e["symbol"] in symbols:
            errors.append(f"{tag}: símbolo duplicado")
        symbols.add(e["symbol"])
        if e["category"] not in CATEGORIES:
            errors.append(f"{tag}: categoria inválida {e['category']}")
        if e["standardState"] not in STATES:
            errors.append(f"{tag}: estado inválido {e['standardState']}")
        if not e["atomicMass"] > 0:
            errors.append(f"{tag}: massa atômica inválida")
        en = e.get("electronegativityPauling")
        if en is not None and not 0.5 <= en <= 4.0:
            errors.append(f"{tag}: eletronegatividade fora do intervalo")
        try:
            n = electrons_in(e["electronConfiguration"])
            if n != z:
                errors.append(f"{tag}: configuração soma {n} elétrons")
        except ValueError as ex:
            errors.append(f"{tag}: {ex}")
        in_f_row = 57 <= z <= 71 or 89 <= z <= 103
        if in_f_row:
            if e["group"] is not None or e["block"] != "f":
                errors.append(f"{tag}: lantanídeo/actinídeo deve ter grupo nulo e bloco f")
        else:
            pos = (e["group"], e["period"])
            if not (1 <= e["group"] <= 18 and 1 <= e["period"] <= 7):
                errors.append(f"{tag}: posição inválida {pos}")
            if pos in positions:
                errors.append(f"{tag}: posição repetida {pos}")
            positions.add(pos)

    for locale in REQUIRED_LOCALES:
        path = root / f"elements/i18n/{locale}.json"
        if not path.exists():
            errors.append(f"tradução ausente: {path}")
            continue
        names = json.loads(path.read_text(encoding="utf-8"))["elements"]
        missing = [z for z in range(1, 119) if not names.get(str(z), {}).get("name")]
        if missing:
            errors.append(f"{locale}: sem nome para Z={missing}")

    for err in errors:
        print("ERRO:", err)
    print(f"{len(elements)} elementos verificados, {len(errors)} erro(s).")
    return 1 if errors else 0


if __name__ == "__main__":
    sys.exit(main())
