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
REQUIRED_LOCALES = ["pt-BR", "en", "es", "zh-CN", "hi", "ja", "de", "fr", "it", "ko"]
TEXT_FIELDS = ["name", "appearance", "uses", "occurrence", "industry", "natureAndLife", "curiosity", "everyday"]
PLACEHOLDER = re.compile(r"%(?:\d+\$)?[sdf]")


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


def read_strings(path: Path) -> dict:
    import xml.etree.ElementTree as ET
    out = {}
    for node in ET.parse(path).getroot().findall("string"):
        if node.get("translatable") != "false":
            out[node.get("name")] = "".join(node.itertext())
    return out


def check_strings(res: Path) -> list:
    """Todas as pastas values-* têm as mesmas chaves e os mesmos marcadores (%1$s, %d…) do inglês."""
    errors = []
    base = read_strings(res / "values/strings.xml")
    for path in sorted(res.glob("values-*/strings.xml")):
        other = read_strings(path)
        folder = path.parent.name
        for key in sorted(base.keys() - other.keys()):
            errors.append(f"{folder}: falta a string {key}")
        for key in sorted(other.keys() - base.keys()):
            errors.append(f"{folder}: string sobrando {key}")
        for key in base.keys() & other.keys():
            if sorted(PLACEHOLDER.findall(base[key])) != sorted(PLACEHOLDER.findall(other[key])):
                errors.append(f"{folder}: marcadores diferentes em {key}")
    return errors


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
        texts = json.loads(path.read_text(encoding="utf-8"))
        if texts.get("locale") != locale:
            errors.append(f"{path.name}: locale deveria ser {locale}")
        for z in range(1, 119):
            entry = texts["elements"].get(str(z), {})
            empty = [f for f in TEXT_FIELDS if not str(entry.get(f) or "").strip()]
            if empty:
                errors.append(f"{locale} Z={z}: campos vazios {empty}")

    errors.extend(check_strings(root.parent / "res"))

    for err in errors:
        print("ERRO:", err)
    print(f"{len(elements)} elementos verificados, {len(errors)} erro(s).")
    return 1 if errors else 0


if __name__ == "__main__":
    sys.exit(main())
