"""Regression tests for readable Java code fence formatting."""
import unittest
from format_snippets import expand_java, format_compact_java_blocks

class FormattingTests(unittest.TestCase):
    def test_conditional_loop_and_strings(self):
        original='public static int sum(int[] a){int v=0;for(int i=0;i<a.length;i++){v+=a[i];}return v;}'
        rendered=expand_java(original)
        self.assertIn('for(int i=0;i<a.length;i++) {', rendered)
        self.assertIn('\n        v+=a[i];\n', rendered)
        self.assertGreaterEqual(rendered.count('\n'), 4)

    def test_quotes_keep_semicolon_and_brace(self):
        original='public String url(){return "https://example.com/a;{b}";}'
        rendered=expand_java(original)
        self.assertIn('"https://example.com/a;{b}"', rendered)

    def test_preformatted_code_stays_intact(self):
        original="```java\nclass A {\n    int x;\n}\n```"
        self.assertEqual(original, format_compact_java_blocks(original))

    def test_unrelated_languages_untouched(self):
        original="```sql\nselect * from t;\n```"
        self.assertEqual(original, format_compact_java_blocks(original))

    def test_compact_java_expands(self):
        original="```java\npublic int f(){return 7;}\n```"
        self.assertIn('\n    return 7;\n', format_compact_java_blocks(original))

if __name__ == "__main__":
    unittest.main()
