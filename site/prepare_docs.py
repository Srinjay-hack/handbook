#!/usr/bin/env python3
"""Stage the existing GitHub Markdown and Java examples for MkDocs."""
from pathlib import Path
import shutil

ROOT = Path(__file__).resolve().parents[1]
DEST = ROOT / ".site-docs"
ROOT_FILES = ("README.md","QUESTIONS.md","ROADMAP.md","SOLID_ACID_ARCHITECTURE.md","CI.md","DISCOVERABILITY.md")
IGNORED = {"target", ".git", ".github", "__pycache__", ".site-docs", ".site-out", ".venv"}
EXCLUDED_EXT = {".class",".jar",".pyc",".zip",".db",".sqlite"}

def main():
    if DEST.exists():
        shutil.rmtree(DEST)
    DEST.mkdir(parents=True)
    for file in ROOT_FILES:
        shutil.copy2(ROOT / file, DEST / file)
    # Both copies intentionally remain: index is Home, README keeps existing relative links alive.
    shutil.copy2(ROOT / "README.md", DEST / "index.md")
    count = 0
    for directory in ("chapters", "examples"):
        base = ROOT / directory
        if not base.is_dir():
            raise RuntimeError("Missing source directory: " + directory)
        for source in base.rglob("*"):
            if not source.is_file() or any(p in IGNORED for p in source.relative_to(base).parts):
                continue
            if source.suffix.lower() in EXCLUDED_EXT:
                continue
            target = DEST / source.relative_to(ROOT)
            target.parent.mkdir(parents=True, exist_ok=True)
            shutil.copy2(source,target)
            count += 1
    print("Staged",count,"chapter/example files and",len(ROOT_FILES)+1,"root documents")

if __name__ == "__main__":
    main()
