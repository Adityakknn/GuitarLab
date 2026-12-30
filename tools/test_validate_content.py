import json
import unittest
from pathlib import Path

from validate_content import structure, validate


class ContentValidationTest(unittest.TestCase):
    def setUp(self):
        path = Path(__file__).resolve().parents[1] / "composeApp/src/androidMain/assets/lessons.v2.json"
        self.bundle = json.loads(path.read_text(encoding="utf-8"))

    def test_unknown_prerequisite(self):
        self.bundle["lessons"][0]["prerequisites"] = ["missing"]
        with self.assertRaisesRegex(ValueError, "Missing prerequisite"):
            validate(self.bundle)

    def test_cycle_is_rejected(self):
        self.bundle["lessons"][0]["prerequisites"] = ["e-minor"]
        with self.assertRaisesRegex(ValueError, "Circular prerequisites"):
            validate(self.bundle)

    def test_inconsistent_translation_key(self):
        original = structure(self.bundle)
        self.bundle["lessons"][0]["answer"] = 2
        self.assertNotEqual(original, structure(self.bundle))

    def test_requires_translated_objective(self):
        self.bundle["lessons"][0]["objective"] = " "
        with self.assertRaisesRegex(ValueError, "objective"):
            validate(self.bundle)
