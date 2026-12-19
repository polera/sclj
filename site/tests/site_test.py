import unittest
from html.parser import HTMLParser
from pathlib import Path
from urllib.parse import unquote, urlsplit


PUBLIC = Path(__file__).resolve().parents[1] / "public"


class PageParser(HTMLParser):
    def __init__(self):
        super().__init__()
        self.ids = set()
        self.links = []
        self.resources = []
        self.scripts = []
        self.h1_count = 0
        self.main_count = 0

    def handle_starttag(self, tag, attrs):
        attributes = dict(attrs)
        if "id" in attributes:
            self.ids.add(attributes["id"])
        if tag == "a" and "href" in attributes:
            self.links.append(attributes["href"])
        if tag == "link" and "href" in attributes:
            self.resources.append(attributes["href"])
        if tag == "script":
            self.scripts.append(attributes)
        if tag == "h1":
            self.h1_count += 1
        if tag == "main":
            self.main_count += 1


class SiteTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.index = PUBLIC / "index.html"
        cls.parser = PageParser()
        cls.parser.feed(cls.index.read_text())

    def test_page_has_one_heading_and_main_landmark(self):
        self.assertEqual(self.parser.h1_count, 1)
        self.assertEqual(self.parser.main_count, 1)

    def test_no_scripts_loaded(self):
        self.assertEqual(self.parser.scripts, [])

    def test_canonical_url_targets_production_domain(self):
        self.assertIn("https://sclj.ipx.dev/", self.parser.resources)

    def test_internal_anchors_resolve(self):
        for link in self.parser.links:
            parsed = urlsplit(link)
            if parsed.path in {"", "/"} and parsed.fragment:
                with self.subTest(anchor=parsed.fragment):
                    self.assertIn(parsed.fragment, self.parser.ids)

    def test_internal_resources_exist(self):
        for resource in self.parser.resources:
            parsed = urlsplit(resource)
            if parsed.scheme or parsed.netloc or not parsed.path.startswith("/"):
                continue
            with self.subTest(resource=resource):
                path = PUBLIC / unquote(parsed.path).lstrip("/")
                if parsed.path.endswith("/"):
                    path = path / "index.html"
                self.assertTrue(path.is_file(), f"Missing generated resource: {resource}")


if __name__ == "__main__":
    unittest.main()
