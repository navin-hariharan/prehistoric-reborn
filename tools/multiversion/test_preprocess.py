#!/usr/bin/env python3
"""Unit tests for preprocess.py (python3 tools/multiversion/test_preprocess.py)."""
import json
import sys
import tempfile
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import preprocess as pp  # noqa: E402

MASTER = """class A {
    //#if MC >= 12102
    //$$ void newer() {}
    //#elseif MC >= 12100
    void current() {}
    //#else
    //$$ void old() {}
    //#endif
    //#if FORGE
    //$$ void forgeOnly() {}
    //#endif
}"""


def env(mc, loader="fabric"):
    return pp.make_env(mc, loader)


class VersionNumbers(unittest.TestCase):
    def test_scheme(self):
        self.assertEqual(pp.mc_int("1.20.1"), 12001)
        self.assertEqual(pp.mc_int("1.21"), 12100)
        self.assertEqual(pp.mc_int("1.21.11"), 12111)
        self.assertEqual(pp.mc_int("26.1"), 260100)
        self.assertEqual(pp.mc_int("26.3"), 260300)
        self.assertLess(pp.mc_int("1.21.11"), pp.mc_int("26.1"))
        with self.assertRaises(ValueError):
            pp.mc_int("1.21-pre1")


class Conditions(unittest.TestCase):
    def test_ops(self):
        e = env("1.20.1", "forge")
        self.assertTrue(pp.evaluate("MC < 12100", e))
        self.assertTrue(pp.evaluate('LOADER == "forge" && MC == 12001', e))
        self.assertTrue(pp.evaluate("!(FABRIC || NEOFORGE)", e))
        self.assertFalse(pp.evaluate("MC >= 12005 || FABRIC", e))
        self.assertTrue(pp.evaluate("(MC >= 12005 || FORGE) && !NEOFORGE", e))

    def test_errors(self):
        with self.assertRaises(pp.PreprocessError):
            pp.evaluate("MC >= ", env("1.20.1"))
        with self.assertRaises(pp.PreprocessError):
            pp.evaluate("MINECRAFT >= 1", env("1.20.1"))
        with self.assertRaises(pp.PreprocessError):
            pp.evaluate('LOADER > "a"', env("1.20.1"))


class Blocks(unittest.TestCase):
    def test_master_is_identity(self):
        self.assertEqual(pp.process_text(MASTER, env("1.21.1"), "A.java"), MASTER)

    def test_old(self):
        out = pp.process_text(MASTER, env("1.20.1", "forge"), "A.java")
        self.assertIn("\n    void old() {}", out)
        self.assertIn("\n    //$$ void current() {}", out)
        self.assertIn("\n    void forgeOnly() {}", out)
        self.assertIn("\n    //$$ void newer() {}", out)

    def test_new(self):
        out = pp.process_text(MASTER, env("26.3"), "A.java")
        self.assertIn("\n    void newer() {}", out)
        self.assertIn("\n    //$$ void current() {}", out)
        self.assertIn("\n    //$$ void old() {}", out)

    def test_idempotent_and_reversible(self):
        for mc in ("1.20.1", "1.21.1", "1.21.4", "26.3"):
            once = pp.process_text(MASTER, env(mc), "A.java")
            self.assertEqual(pp.process_text(once, env(mc), "A.java"), once)
            # going back to the master's version gives the master again
            self.assertEqual(pp.process_text(once, env("1.21.1"), "A.java"), MASTER)

    def test_nested(self):
        src = "//#if MC >= 12100\na\n//#if FORGE\nb\n//#else\nc\n//#endif\n//#else\n//$$ d\n//#endif"
        out = pp.process_text(src, env("1.20.1", "forge"), "x.java")
        self.assertEqual(out.split("\n"), ["//#if MC >= 12100", "//$$ a", "//#if FORGE", "//$$ b", "//#else",
                                           "//$$ c", "//#endif", "//#else", "d", "//#endif"])

    def test_unbalanced(self):
        for bad in ("//#if MC > 1\na", "a\n//#endif", "//#else\n", "//#elseif MC > 1\n"):
            with self.assertRaises(pp.PreprocessError):
                pp.process_text(bad, env("1.20.1"), "x.java")

    def test_hash_style(self):
        src = "##if MC < 12100\n#$$ accessible field A b\n##endif\nkeep"
        out = pp.process_text(src, env("1.20.1"), "x.accesswidener")
        self.assertEqual(out, "##if MC < 12100\naccessible field A b\n##endif\nkeep")

    def test_other_comments_untouched(self):
        src = "//#region x\n//#if MC < 1\nfoo\n//#endif"
        self.assertEqual(pp.process_text(src, env("1.21.1"), "x.java"), "//#region x\n//#if MC < 1\n//$$ foo\n//#endif")


class Trees(unittest.TestCase):
    def test_tree_overrides_renames(self):
        with tempfile.TemporaryDirectory() as t:
            t = Path(t)
            (t / "src/a").mkdir(parents=True)
            (t / "src/a/A.java").write_text("x(ResourceLocation.fromNamespaceAndPath(a, b));\n//#if MC < 12100\n//$$ old();\n//#endif\n")
            (t / "src/a/B.java").write_text("master B")
            (t / "src/a/C.java").write_text("master C")
            (t / "src/img.png").write_bytes(b"\x89PNG")
            (t / "ov/a").mkdir(parents=True)
            (t / "ov/a/B.java").write_text("override B")
            (t / "ov/a/C.java.remove").write_text("")
            (t / "renames.json").write_text(json.dumps({"rules": [
                {"below": "1.21", "find": "ResourceLocation.fromNamespaceAndPath(", "replace": "new ResourceLocation("}]}))
            r = pp.process_tree(t / "src", t / "out", "1.20.1", "forge", [t / "ov"], t / "renames.json")
            self.assertEqual(r["files"], 3)
            self.assertEqual((t / "out/a/A.java").read_text(), "x(new ResourceLocation(a, b));\n//#if MC < 12100\nold();\n//#endif\n")
            self.assertEqual((t / "out/a/B.java").read_text(), "override B")
            self.assertFalse((t / "out/a/C.java").exists())
            self.assertEqual((t / "out/img.png").read_bytes(), b"\x89PNG")
            # second run writes nothing; stale files go
            (t / "out/stale.java").write_text("x")
            r = pp.process_tree(t / "src", t / "out", "1.20.1", "forge", [t / "ov"], t / "renames.json")
            self.assertEqual(r["written"], 0)
            self.assertFalse((t / "out/stale.java").exists())
            # 1.21.1: no renames
            pp.process_tree(t / "src", t / "out2", "1.21.1", "forge", [], t / "renames.json")
            self.assertIn("fromNamespaceAndPath", (t / "out2/a/A.java").read_text())

    def test_check_master(self):
        with tempfile.TemporaryDirectory() as t:
            t = Path(t)
            (t / "A.java").write_text(MASTER)
            self.assertEqual(pp.check_master([t]), [])
            (t / "B.java").write_text("//#if MC < 12100\nnot_commented();\n//#endif\n")
            self.assertEqual(len(pp.check_master([t])), 1)


if __name__ == "__main__":
    unittest.main()
