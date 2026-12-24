"""Verify TV labels, including keys supplied indirectly by the illustrated guide."""
from pathlib import Path
import re
import unittest

SOURCE = Path(__file__).resolve().parents[1] / 'src/com/netodia/tv'


class TranslationTests(unittest.TestCase):
    def test_coverage(self):
        translations = (SOURCE / 'TvLanguage.java').read_text(encoding='utf-8')
        pairs = re.findall(r'case "(.*?)": return japanese \? "(.*?)" : "(.*?)";', translations)
        labels = {key for key, _, _ in pairs}
        for key, ja, en in pairs:
            self.assertTrue(ja.strip(), key)
            # English uses a prefix only for page numbers and saved account counts.
            if key not in (' 页', ' 个账号'):
                self.assertTrue(en.strip(), key)
            self.assertNotRegex(en, r'[一-龥ぁ-ヿ]', key)
        for source in SOURCE.glob('*.java'):
            if source.name == 'TvLanguage.java':
                continue
            text = source.read_text(encoding='utf-8')
            for key in re.findall(r'tr\("([^"]+)"\)', text):
                self.assertIn(key, labels, source.name)
            if source.name == 'RemoteGuide.java':
                entries = re.findall(r'item\([^,]+, "([^"]+)", "([^"]+)"\)', text)
                self.assertTrue(entries)
                for title, body in entries:
                    self.assertIn(title, labels)
                    self.assertIn(body, labels)
