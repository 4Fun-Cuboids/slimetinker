#!/usr/bin/env python3
"""Compare SlimeTinker registered IDs vs languages/*/items.yml keys (en + pl).

Run with: python -I audit/tools/check-item-i18n.py

Runtime tool/armour/part *display names* for material variants are composed by
`i18n/TinkerNameComposer.java` (PDC materials + part type). Those do not need
per-material rows in items.yml. This script checks registered Slimefun item IDs
from audit/results/build-jar/slimetinker-item-ids.txt.
"""
from __future__ import annotations

import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
IDS_FILE = ROOT / "audit" / "results" / "build-jar" / "slimetinker-item-ids.txt"
LANG_ROOT = ROOT / "ports" / "SlimeTinker" / "src" / "main" / "resources" / "languages"

KEY_RE = re.compile(r"""^("([^"]+)"|'([^']+)'|([A-Za-z0-9_+\-!?,.'™()]+))\s*:""")


def load_ids() -> list[str]:
    if not IDS_FILE.is_file():
        sys.exit(f"missing ids file: {IDS_FILE}")
    return [ln.strip() for ln in IDS_FILE.read_text(encoding="utf-8").splitlines() if ln.strip()]


def load_yml_keys(path: Path) -> set[str]:
    keys: set[str] = set()
    if not path.is_file():
        return keys
    for line in path.read_text(encoding="utf-8").splitlines():
        m = KEY_RE.match(line)
        if not m:
            continue
        keys.add(m.group(2) or m.group(3) or m.group(4))
    return keys


def main() -> int:
    ids = load_ids()
    exit_code = 0
    for lang in ("en", "pl"):
        keys = load_yml_keys(LANG_ROOT / lang / "items.yml")
        missing = [i for i in ids if i not in keys]
        print(f"=== {lang} ===")
        print(f"ids={len(ids)} yml_keys={len(keys)} missing={len(missing)}")
        for m in missing:
            print(f"  MISSING {m}")
        if missing:
            exit_code = 1
    return exit_code


if __name__ == "__main__":
    raise SystemExit(main())
