"""The Bluetooth Connect panel speaks every language the launcher does.

`addons/bluetooth-connect` is the panel the launcher's Bluetooth button opens, and its own resources are
what Android reads once the TV is set to a language: a string missing from `values-<locale>` falls back to
English, which is how the row still said "Connect" on a TV set to Spanish. Nothing read the add-on's
folders, so a language could land in `launcher/` alone and leave the panel in English.

The launcher's own recipe (`docs/workflows/translation.md`) applies here unchanged: a language is a folder
named for the qualifier Android reads, `values-pt` is Brazilian Portuguese beside the European
`values-pt-rPT`, and the two Chinese scripts and Latin American Spanish ship whole because Android never
falls back from them into a language folder that does not exist.

Run from the repository root: python3 -m unittest discover -s tests -v
"""
import unittest
import xml.etree.ElementTree as ET
from pathlib import Path


ROOT = Path(__file__).resolve().parents[1]
ADDON = ROOT / "addons" / "bluetooth-connect" / "app" / "src" / "main" / "res"
LAUNCHER = ROOT / "launcher" / "app" / "src" / "main" / "res"
EUROPEAN_PORTUGUESE = "values-pt-rPT"


def read(folder, res=ADDON):
    """{name: text} for the `<string>` entries of one strings.xml, as aapt reads them."""
    root = ET.parse(res / folder / "strings.xml").getroot()
    return {node.get("name"): (node.text or "") for node in root if node.tag == "string"}


def locales(res):
    """The `values-*` folders a project ships strings in, English excluded."""
    return {path.parent.name for path in res.glob("values-*/strings.xml")}


class BluetoothConnectStringsTest(unittest.TestCase):
    def test_a_folder_for_every_language_the_launcher_ships(self):
        self.assertEqual(locales(ADDON), locales(LAUNCHER),
                         "the panel is missing a launcher language, or has one the launcher does not")

    def test_every_language_has_every_string(self):
        english = read("values")
        for folder in sorted(locales(ADDON) - {EUROPEAN_PORTUGUESE}):
            with self.subTest(folder=folder):
                self.assertEqual(sorted(read(folder)), sorted(english))

    def test_no_translation_is_empty(self):
        for folder in sorted(locales(ADDON)):
            for name, text in read(folder).items():
                with self.subTest(folder=folder, string=name):
                    self.assertTrue(text.strip(), "an empty string shows a blank row")

    def test_european_portuguese_only_lists_what_differs(self):
        english = read("values")
        brazilian = read("values-pt")
        european = read(EUROPEAN_PORTUGUESE)
        self.assertLessEqual(set(european), set(english), "an override names a string values/ does not have")
        for name, text in european.items():
            with self.subTest(string=name):
                if brazilian[name] != english[name]:
                    self.assertNotEqual(text, english[name],
                                        "an override that copies the English text hides the Brazilian one")
                self.assertNotEqual(text, brazilian[name],
                                    "an override that repeats values-pt changes nothing")
