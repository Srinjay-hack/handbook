#!/usr/bin/env python3
"""Generate a navigation manifest of all numbered interview questions.

Source of truth: QUESTIONS.md; links resolve to authored question headings.
This is static, public metadata only: it contains no learner-specific data.
"""
import json
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
BANK = re.compile(r"(?m)^\s*- \[ \] Q(\d{3})\. (.+)$")
HEADING = re.compile(r"(?m)^#{2,4}\s+Q0*(\d{1,3})\.\s+(.+?)\s*(?:\{#[^}]+\})?\s*$")
TOC_QUESTION = re.compile(r"\[[^\]\n]*?\bQ0*(\d{1,3})\b[^\]\n]*\]\(#([a-z0-9-]+)\)")
LINK_SUFFIX = re.compile(r"\s*\[[^\]]+\]\([^)]+\)\s*$")
CATEGORIES = [
    (1, 35, "Java OOP & Core", "Java Foundations"),
    (36, 59, "Collections", "Java Foundations"),
    (60, 79, "Streams", "Java Foundations"),
    (80, 114, "Concurrency", "Advanced Java"),
    (115, 134, "JVM & GC", "Advanced Java"),
    (135, 158, "Modern Java", "Advanced Java"),
    (159, 187, "Spring Core & Boot", "Spring Boot"),
    (188, 208, "JPA & SQL", "Spring Boot"),
    (209, 228, "Distributed Systems", "Backend Architecture"),
    (229, 248, "Java Coding", "Backend Architecture"),
    (249, 263, "LLD", "System Design"),
    (264, 278, "HLD", "System Design"),
    (279, 398, "Java DSA", "Java DSA"),
    (399, 438, "Design Patterns & SOLID", "Design Patterns"),
    (439, 486, "Spring Boot Deep Dive", "Spring Boot Deep Dive"),
]


def slugify_heading(text):
    # Compatible with Python-Markdown toc.slugify when the docs build uses it.
    from markdown.extensions.toc import slugify
    return slugify(text, "-")

def get_path(markdown_path):
    rel = markdown_path.relative_to(ROOT).as_posix()
    if rel.endswith("/README.md"):
        return rel[:-len("README.md")]
    if rel.endswith(".md"):
        return rel[:-3] + "/"
    return rel

def main():
    from collections import Counter
    index = {}
    for path in sorted((ROOT / "chapters").rglob("*.md")):
        content = path.read_text(encoding="utf-8")
        authored_anchors = {int(m.group(1)): m.group(2) for m in TOC_QUESTION.finditer(content)}
        for match in HEADING.finditer(content):
            id_ = int(match.group(1))
            if not 1 <= id_ <= 486:
                continue
            # Existing MkDocs TOC links may supply explicit anchors at build time.
            question = f"Q{match.group(1)}. {match.group(2)}".strip()
            index.setdefault(id_, {
                "path": get_path(path),
                "anchor": authored_anchors.get(id_, slugify_heading(question)),
            })
    questions = []
    bank_items = BANK.findall((ROOT / "QUESTIONS.md").read_text(encoding="utf-8"))
    for raw_id, raw_title in bank_items:
        id_ = int(raw_id)
        title = LINK_SUFFIX.sub("", raw_title).strip()
        if id_ not in index and 264 <= id_ <= 278:
            # HLD designs are separate documents and have a numbered index
            # entry rather than an h2 Qxxx heading in their source.
            source_link = re.search(r"\[Full design\]\((chapters/13-hld/[^)]+\.md)\)", raw_title)
            if source_link:
                index[id_] = {"path": get_path(ROOT / source_link.group(1)), "anchor": "q" + str(id_)}
        if id_ not in index:
            raise ValueError(f"No authored chapter heading found for Q{id_:03}")
        label = next((name for first, last, name, group in CATEGORIES if first <= id_ <= last), None)
        group = next((group for first, last, name, group in CATEGORIES if first <= id_ <= last), None)
        questions.append({"id": id_, "title": title, "topic": label, "group": group, **index[id_]})
    counts = Counter(q["id"] for q in questions)
    expected = set(range(1, 487))
    if len(questions) != 486 or set(counts) != expected or any(v != 1 for v in counts.values()):
        raise ValueError("Expected exactly one indexed question for every Q001–Q486")
    target = ROOT / ".site-docs/assets/data/questions.json"
    target.parent.mkdir(parents=True, exist_ok=True)
    target.write_text(json.dumps({"version": 1, "questions": questions}, ensure_ascii=False, separators=(",", ":")), encoding="utf-8")
    print(f"Generated study progress manifest: {len(questions)} linked questions ({target})")

if __name__ == "__main__":
    main()
