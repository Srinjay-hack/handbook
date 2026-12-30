"""Build-time invariants for the 486-question resume/progress manifest."""
import json
import unittest
from pathlib import Path
from generate_progress_manifest import main, ROOT


class ProgressManifestTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        main()
        cls.data = json.loads((ROOT / ".site-docs/assets/data/questions.json").read_text(encoding="utf-8"))
        cls.questions = cls.data["questions"]

    def test_all_486_unique_questions_are_present(self):
        self.assertEqual(len(self.questions), 486)
        self.assertEqual([x["id"] for x in self.questions], list(range(1, 487)))

    def test_every_question_links_to_a_real_chapter(self):
        for q in self.questions:
            self.assertTrue(q["path"].startswith("chapters/"), q)
            chapter_path = ROOT / q["path"].rstrip("/")
            if chapter_path.is_dir():
                self.assertTrue((chapter_path / "README.md").exists(), q)
            else:
                self.assertTrue(chapter_path.with_suffix(".md").exists(), q)
            self.assertTrue(q["anchor"], q)

    def test_hld_case_study_has_resume_anchor(self):
        self.assertEqual(self.questions[263]["anchor"], "q264")
        self.assertIn("13-hld/01-url-shortener/", self.questions[263]["path"])

    def test_groups_and_titles_exist(self):
        for q in self.questions:
            self.assertTrue(q["group"] and q["topic"] and q["title"], q)


if __name__ == "__main__":
    unittest.main()
