#!/usr/bin/env python3
"""Stage the existing handbook for MkDocs without changing GitHub Markdown."""
from pathlib import Path, PurePosixPath
import posixpath
import re
import shutil
from format_snippets import format_compact_java_blocks

ROOT = Path(__file__).resolve().parents[1]
DEST = ROOT / ".site-docs"
ROOT_FILES = ("README.md","QUESTIONS.md","ROADMAP.md","SOLID_ACID_ARCHITECTURE.md","CI.md","DISCOVERABILITY.md")
EXCLUDED_DIRS = {"target", ".git", ".github", "__pycache__", ".site-docs", ".site-out", ".venv"}
EXCLUDED_EXT = {".class", ".jar", ".pyc", ".zip", ".db", ".sqlite"}
LINK = re.compile(r"(\]\()([^\s)]+)(\))")

def rewrite_markdown(content: str, relative_file: Path) -> str:
    """Rewrite only links that differ between repository and MkDocs layout.

    MkDocs reserves root index.md, rather than README.md, as the home page.
    Source links to .github code should open GitHub because hidden directories
    aren't pages in the generated documentation site.
    """
    def replace(match: re.Match) -> str:
        raw = match.group(2)
        target, separator, fragment = raw.partition("#")
        if not target or "://" in target or target.startswith(("/", "mailto:", "data:")):
            return match.group(0)
        normalized = posixpath.normpath(
            posixpath.join(relative_file.parent.as_posix(), target)
        )
        if normalized == "README.md":
            target = posixpath.join(posixpath.dirname(target), "index.md")
            if target.startswith("index.md") and "/" not in match.group(2):
                target = "index.md"
        elif normalized.startswith(".github/"):
            target = "https://github.com/Srinjay-hack/handbook/blob/main/" + normalized
        else:
            return match.group(0)
        return match.group(1) + target + (separator + fragment if separator else "") + match.group(3)
    return LINK.sub(replace, content)

# The original chapters were authored with GitHub-specific TOC fragments.
# MkDocs uses a different heading slug algorithm, so preserve the authored
# fragment IDs explicitly in generated docs (without modifying GitHub text).
TOC_QUESTION = re.compile(r"\[[^\]\n]*?\bQ0*(\d{1,3})\b[^\]\n]*\]\(#([a-z0-9-]+)\)")
QUESTION_HEADING = re.compile(r"(?m)^(#{2,3}\s+Q0*(\d{1,3})\.[^\n]*?)(?:\s+\{#[^}]+\})?$")

def preserve_question_anchors(content: str) -> str:
    anchors = {}
    for match in TOC_QUESTION.finditer(content):
        anchors.setdefault(int(match.group(1)), match.group(2))

    def tag_heading(match: re.Match) -> str:
        anchor = anchors.get(int(match.group(2)))
        return match.group(1) + (" {#" + anchor + "}" if anchor else "")
    return QUESTION_HEADING.sub(tag_heading, content)

def copy_doc(source: Path, destination: Path, virtual_path: Path) -> None:
    destination.parent.mkdir(parents=True, exist_ok=True)
    if source.suffix.lower() == ".md":
        destination.write_text(
            format_compact_java_blocks(preserve_question_anchors(rewrite_markdown(source.read_text(encoding="utf-8"), virtual_path))),
            encoding="utf-8",
        )
    else:
        shutil.copy2(source, destination)

def main() -> None:
    if DEST.exists():
        shutil.rmtree(DEST)
    DEST.mkdir(parents=True)
    for name in ROOT_FILES:
        if name == "README.md":
            continue
        copy_doc(ROOT / name, DEST / name, Path(name))
    # Do not stage a second root README.md: MkDocs excludes it as an index collision.
    copy_doc(ROOT / "README.md", DEST / "index.md", Path("index.md"))
    copy_doc(ROOT / "site/README.md", DEST / "site/README.md", Path("site/README.md"))
    copy_doc(ROOT / "site/assets/stylesheets/code.css", DEST / "assets/stylesheets/code.css", Path("assets/stylesheets/code.css"))
    copy_doc(ROOT / "site/assets/stylesheets/study-fonts.css", DEST / "assets/stylesheets/study-fonts.css", Path("assets/stylesheets/study-fonts.css"))
    copy_doc(ROOT / "site/assets/stylesheets/progress.css", DEST / "assets/stylesheets/progress.css", Path("assets/stylesheets/progress.css"))
    for name in ("progress-config.js", "progress.js", "progress-auth.js"):
        copy_doc(ROOT / "site/assets/javascripts" / name, DEST / "assets/javascripts" / name, Path("assets/javascripts") / name)
    copy_doc(ROOT / "site/study-progress.md", DEST / "study-progress.md", Path("study-progress.md"))
    copy_doc(ROOT / "site/AUTH_SETUP.md", DEST / "site/AUTH_SETUP.md", Path("site/AUTH_SETUP.md"))
    copy_doc(ROOT / "site/sql/study_progress.sql", DEST / "site/sql/study_progress.sql", Path("site/sql/study_progress.sql"))
    from generate_progress_manifest import main as generate_progress_manifest
    generate_progress_manifest()
    copied = 0
    for folder in ("chapters", "examples"):
        base = ROOT / folder
        if not base.is_dir():
            raise RuntimeError("Missing source directory: " + folder)
        for src in base.rglob("*"):
            if not src.is_file() or EXCLUDED_DIRS.intersection(src.relative_to(base).parts):
                continue
            if src.suffix.lower() in EXCLUDED_EXT:
                continue
            rel = src.relative_to(ROOT)
            copy_doc(src, DEST / rel, rel)
            copied += 1
    print(f"Staged {copied} chapter/example files + root homepage for MkDocs")

if __name__ == "__main__":
    main()
