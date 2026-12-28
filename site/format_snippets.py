"""Readable display formatting for compact Java Markdown code fences.

Only single-line, brace-delimited Java snippets are rewritten. This is a
presentation-only transformation, not a Java compiler or full formatter.
Multi-line snippets are untouched; never change content in a string literal.
"""
import re

JAVA_BLOCK = re.compile(r"(?m)^(```java\n)([\s\S]*?)(\n```)$")

def expand_java(source: str) -> str:
    output = []
    indent = 0
    parentheses = 0
    quote = ""
    escaped = False
    line = []

    def flush():
        nonlocal line
        value = "".join(line).strip()
        if value:
            output.append("    " * max(0, indent) + value)
        line = []

    i = 0
    while i < len(source):
        char = source[i]
        if quote:
            line.append(char)
            if escaped:
                escaped = False
            elif char == "\\":
                escaped = True
            elif char == quote:
                quote = ""
        elif char in ("'", '"'):
            quote = char
            line.append(char)
        elif char == "(":
            parentheses += 1
            line.append(char)
        elif char == ")":
            parentheses -= 1
            line.append(char)
        elif char == "{":
            if line and not line[-1].isspace():
                line.append(" ")
            line.append("{")
            flush()
            indent += 1
        elif char == "}":
            flush()
            indent = max(indent - 1, 0)
            line.append("}")
            if i + 1 < len(source) and source[i + 1] == ";":
                line.append(";")
                i += 1
            flush()
        elif char == ";" and parentheses == 0:
            line.append(";")
            flush()
        else:
            line.append(char)
        i += 1
    flush()
    return "\n".join(output)


def format_compact_java_blocks(markdown: str) -> str:
    def replace(match):
        source = match.group(2)
        # Avoid changing already formatted source or comment/text-block syntax.
        if "\n" in source or "{" not in source or "//" in source or "/*" in source or '"""' in source:
            return match.group(0)
        rendered = expand_java(source)
        return match.group(1) + rendered + match.group(3)
    return JAVA_BLOCK.sub(replace, markdown)
