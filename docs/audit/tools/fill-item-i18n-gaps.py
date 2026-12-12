#!/usr/bin/env python3
"""Append missing registered SlimeTinker IDs to en/pl items.yml (J2 helper)."""
from __future__ import annotations

import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
IDS_FILE = ROOT / "audit" / "results" / "build-jar" / "slimetinker-item-ids.txt"
LANG_ROOT = ROOT / "ports" / "SlimeTinker" / "src" / "main" / "resources" / "languages"

KEY_RE = re.compile(r"""^("([^"]+)"|'([^']+)'|([A-Za-z0-9_]+))\s*:""")

TEMPLATE_EN = {
    "PART_MAIL_LINKS": ("&bMail Links", "&ePart"),
    "PART_AXE_HEAD": ("&bAxe Head", "&ePart"),
    "PART_BOOTS_PLATES": ("&bBoot Plates", "&ePart"),
    "PART_CHEST_PLATES": ("&bChestplate Plates", "&ePart"),
    "PART_HELM_PLATES": ("&bHelmet Plates", "&ePart"),
    "PART_HOE_HEAD": ("&bHoe Head", "&ePart"),
    "PART_LEG_PLATES": ("&bLegging Plates", "&ePart"),
    "PART_PICKAXE_HEAD": ("&bPickaxe Head", "&ePart"),
    "PART_REPAIR_KIT": ("&bRepair Kit", "&ePart"),
    "PART_SHOVEL_HEAD": ("&bShovel Head", "&ePart"),
    "PART_SWORD_BLADE": ("&bSword Blade", "&ePart"),
    "PART_TOOL_ROD": ("&bTool Rod", "&ePart"),
    "TOOL_AXE": ("&aTinker's Axe", "&eTinker's Tool"),
    "TOOL_AXE_EXP": ("&aTinker's Explosive Axe", "&eTinker's Tool"),
    "TOOL_HOE": ("&aTinker's Hoe", "&eTinker's Tool"),
    "TOOL_HOE_EXP": ("&aTinker's Explosive Hoe", "&eTinker's Tool"),
    "TOOL_PICKAXE": ("&aTinker's Pickaxe", "&eTinker's Tool"),
    "TOOL_PICKAXE_EXP": ("&aTinker's Explosive Pickaxe", "&eTinker's Tool"),
    "TOOL_SHOVEL": ("&aTinker's Shovel", "&eTinker's Tool"),
    "TOOL_SHOVEL_EXP": ("&aTinker's Explosive Shovel", "&eTinker's Tool"),
    "TOOL_SWORD": ("&aTinker's Sword", "&eTinker's Tool"),
    "TOOL_SWORD_EXP": ("&aTinker's Explosive Sword", "&eTinker's Tool"),
    "ARMOUR_BOOTS": ("&aTinker's Boots", "&eTinker's Armour"),
    "ARMOUR_CHESTPLATE": ("&aTinker's Chestplate", "&eTinker's Armour"),
    "ARMOUR_HELM": ("&aTinker's Helmet", "&eTinker's Armour"),
    "ARMOUR_LEGGINGS": ("&aTinker's Leggings", "&eTinker's Armour"),
}

TEMPLATE_PL = {
    "PART_MAIL_LINKS": ("&bSploty kolczugi", "&eCzęść"),
    "PART_AXE_HEAD": ("&bGłowica siekiery", "&eCzęść"),
    "PART_BOOTS_PLATES": ("&bPłyty butów", "&eCzęść"),
    "PART_CHEST_PLATES": ("&bPłyty napierśnika", "&eCzęść"),
    "PART_HELM_PLATES": ("&bPłyty hełmu", "&eCzęść"),
    "PART_HOE_HEAD": ("&bGłowica motyki", "&eCzęść"),
    "PART_LEG_PLATES": ("&bPłyty nogawic", "&eCzęść"),
    "PART_PICKAXE_HEAD": ("&bGłowica kilofa", "&eCzęść"),
    "PART_REPAIR_KIT": ("&bZestaw naprawczy", "&eCzęść"),
    "PART_SHOVEL_HEAD": ("&bGłowica łopaty", "&eCzęść"),
    "PART_SWORD_BLADE": ("&bOstrze miecza", "&eCzęść"),
    "PART_TOOL_ROD": ("&bTrzonek narzędzia", "&eCzęść"),
    "TOOL_AXE": ("&aSiekiera Majsterkowicza", "&eNarzędzie"),
    "TOOL_AXE_EXP": ("&aWybuchowa siekiera Majsterkowicza", "&eNarzędzie"),
    "TOOL_HOE": ("&aMotyka Majsterkowicza", "&eNarzędzie"),
    "TOOL_HOE_EXP": ("&aWybuchowa motyka Majsterkowicza", "&eNarzędzie"),
    "TOOL_PICKAXE": ("&aKilof Majsterkowicza", "&eNarzędzie"),
    "TOOL_PICKAXE_EXP": ("&aWybuchowy kilof Majsterkowicza", "&eNarzędzie"),
    "TOOL_SHOVEL": ("&aŁopata Majsterkowicza", "&eNarzędzie"),
    "TOOL_SHOVEL_EXP": ("&aWybuchowa łopata Majsterkowicza", "&eNarzędzie"),
    "TOOL_SWORD": ("&aMiecz Majsterkowicza", "&eNarzędzie"),
    "TOOL_SWORD_EXP": ("&aWybuchowy miecz Majsterkowicza", "&eNarzędzie"),
    "ARMOUR_BOOTS": ("&aButy Majsterkowicza", "&eZbroja"),
    "ARMOUR_CHESTPLATE": ("&aNapierśnik Majsterkowicza", "&eZbroja"),
    "ARMOUR_HELM": ("&aHełm Majsterkowicza", "&eZbroja"),
    "ARMOUR_LEGGINGS": ("&aNogawice Majsterkowicza", "&eZbroja"),
}


def load_ids() -> list[str]:
    return [ln.strip() for ln in IDS_FILE.read_text(encoding="utf-8").splitlines() if ln.strip()]


def load_yml_keys(path: Path) -> set[str]:
    keys: set[str] = set()
    for line in path.read_text(encoding="utf-8").splitlines():
        m = KEY_RE.match(line)
        if m:
            keys.add(m.group(2) or m.group(3) or m.group(4))
    return keys


def yaml_key(item_id: str) -> str:
    if re.fullmatch(r"[A-Za-z0-9_]+", item_id):
        return item_id
    return '"' + item_id.replace('"', '\\"') + '"'


def block_for(item_id: str, lang: str) -> str:
    key = yaml_key(item_id)
    table = TEMPLATE_PL if lang == "pl" else TEMPLATE_EN
    if item_id in table:
        name, tag = table[item_id]
        return (
            f"{key}:\n"
            f"  name: \"{name}\"\n"
            f"  lore:\n"
            f"    - \"&7Template / runtime stack.\"\n"
            f"    - \"\"\n"
            f"    - \"{tag}\"\n"
        )
    if "_TRAIT_" in item_id:
        trait = item_id.split("_TRAIT_", 1)[0].replace("_", " ")
        return (
            f"{key}:\n"
            f"  name: \"&aTrait : {trait}\"\n"
            f"  lore:\n"
            f"    - \"&eTrait\"\n"
        )
    return (
        f"{key}:\n"
        f"  name: \"&7{item_id}\"\n"
        f"  lore:\n"
        f"    - \"&eItem\"\n"
    )


def main() -> None:
    ids = load_ids()
    for lang in ("en", "pl"):
        path = LANG_ROOT / lang / "items.yml"
        missing = [i for i in ids if i not in load_yml_keys(path)]
        if not missing:
            print(f"{lang}: nothing to add")
            continue
        text = "\n# --- filled by audit/tools/fill-item-i18n-gaps.py (J2) ---\n"
        text += "".join(block_for(i, lang) for i in missing)
        with path.open("a", encoding="utf-8", newline="\n") as f:
            f.write(text)
        print(f"{lang}: appended {len(missing)}")


if __name__ == "__main__":
    main()
