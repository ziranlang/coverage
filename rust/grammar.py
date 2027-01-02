"""Inventory productions from the Rust 1.95 Reference grammar summary."""

import re
from pathlib import Path


SUMMARY_URL = "https://doc.rust-lang.org/1.95.0/reference/grammar.html"


def features(root: Path) -> list[dict[str, str]]:
    summary = (root / "reference" / "grammar.html").read_text(encoding="utf-8")
    names = re.findall(r'id="grammar-summary-([^"]+)"', summary)
    if not names or len(names) != len(set(names)):
        raise ValueError("Missing or duplicate Rust grammar production anchors")
    return [
        {
            "id": f"grammar/{name}",
            "name": name,
            "category": "grammar",
            "url": f"{SUMMARY_URL}#grammar-summary-{name}",
        }
        for name in sorted(names)
    ]
