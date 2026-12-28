import { readFileSync, readdirSync } from "node:fs";
import { join, relative } from "node:path";
import { JSDOM } from "jsdom";

// Mermaid's flowchart/class sanitizer needs a browser DOM even for parsing.
// Initialize DOM before dynamically importing Mermaid; otherwise the Node
// module exposes an uninitialized DOMPurify factory (no addHook method).
const browser = new JSDOM("<!doctype html><html><body></body></html>");
globalThis.window = browser.window;
globalThis.document = browser.window.document;
globalThis.navigator = browser.window.navigator;
globalThis.Element = browser.window.Element;
const { default: mermaid } = await import("mermaid");

const root = process.argv[2] || ".site-docs";
const files = [];
function walk(folder) {
  for (const item of readdirSync(folder, { withFileTypes: true })) {
    const path = join(folder, item.name);
    if (item.isDirectory()) walk(path);
    else if (item.isFile() && item.name.endsWith(".md")) files.push(path);
  }
}
walk(root);
const fences = /^[ \t]*```mermaid[^\n]*\n([\s\S]*?)^[ \t]*```[ \t]*$/gm;
let total = 0;
let invalid = 0;
for (const file of files) {
  const markdown = readFileSync(file, "utf8");
  for (const match of markdown.matchAll(fences)) {
    total++;
    const line = markdown.slice(0, match.index).split("\n").length;
    const source = match[1].trim();
    try {
      const result = await mermaid.parse(source, { suppressErrors: false });
      if (result === false) {
        invalid++;
        console.error("INVALID MERMAID: " + relative(root, file) + ":" + line);
        console.error(source.slice(0, 1800));
      }
    } catch (error) {
      invalid++;
      console.error("INVALID MERMAID: " + relative(root, file) + ":" + line);
      console.error(String(error?.message || error).slice(0, 2200));
      console.error(source.slice(0, 600));
    }
  }
}
console.log("Mermaid v11.17.2 validation: " + total + " diagrams checked, " + invalid + " invalid.");
if (invalid) process.exitCode = 1;
