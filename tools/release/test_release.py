#!/usr/bin/env python3
"""Tests for the release scripts (version numbers from tags, manifest -> uploads, changelog). No network, no Gradle.

    python tools/release/test_release.py        (the build workflows run this too)
"""
import io
import json
import sys
import tempfile
import unittest
from contextlib import redirect_stdout
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import changelog  # noqa: E402
import dry_run  # noqa: E402
import publish  # noqa: E402
import version as v  # noqa: E402


class FullVersions(unittest.TestCase):
    def test_full(self):
        self.assertEqual(v.full_version("1.5.0", "beta", 3), "1.5.0-beta.3")
        self.assertEqual(v.full_version("1.5.0", "alpha", 1), "1.5.0-alpha.1")
        self.assertEqual(v.full_version("1.5.0", "release"), "1.5.0")
        self.assertEqual(v.full_version("1.5.0"), "1.5.0-dev")
        with self.assertRaises(ValueError):
            v.full_version("1.5.0", "beta")
        with self.assertRaises(ValueError):
            v.full_version("1.5.0", "rc", 1)
        with self.assertRaises(ValueError):
            v.full_version("1.5", "release")

    def test_parse(self):
        self.assertEqual(v.parse_full("1.5.0-beta.3"), {"base": "1.5.0", "channel": "beta", "number": 3})
        self.assertEqual(v.parse_full("1.5.0")["channel"], "release")
        self.assertEqual(v.parse_full("1.5.0-dev")["channel"], "dev")
        for bad in ("1.5.0-beta", "1.5.0-beta.0", "v1.5.0", "1.5.0-rc.1", "1.5.0-beta.3-neoforge"):
            with self.assertRaises(ValueError, msg=bad):
                v.parse_full(bad)

    def test_parse_tag(self):
        self.assertEqual(v.parse_tag("v1.5.0-alpha.2")["number"], 2)
        self.assertEqual(v.parse_tag("v1.5.0")["channel"], "release")
        for t in ("1.5.0", "v1.5.0-rc.1", "v1.5.0-beta", "nightly", "v1.5.0-beta.01", "mc1.21.1-1.5.0"):
            self.assertIsNone(v.parse_tag(t), t)

    def test_order(self):
        order = ["1.4.9", "1.5.0-dev", "1.5.0-alpha.1", "1.5.0-alpha.10", "1.5.0-beta.1", "1.5.0-beta.2", "1.5.0",
                 "1.5.1-alpha.1", "1.10.0"]
        self.assertEqual(sorted(reversed(order), key=v.sort_key), order)

    def test_bumped(self):
        self.assertEqual(v.bumped("1.5.0", "patch"), "1.5.1")
        self.assertEqual(v.bumped("1.5.3", "minor"), "1.6.0")
        self.assertEqual(v.bumped("1.5.3", "major"), "2.0.0")
        self.assertEqual(v.bumped("1.5.3", "none"), "1.5.3")
        self.assertEqual(v.bumped("1.6.0-beta.1", "none"), "1.6.0")


class NextNumber(unittest.TestCase):
    TAGS = ["v0.5.0", "v1.0.0", "v1.5.0-alpha.1", "v1.5.0-alpha.2", "v1.5.0-beta.1", "v1.6.0-beta.7",
            "nightly", "v1.5.0-rc.1"]

    def test_no_tags(self):
        p = v.plan("1.5.0", [])
        self.assertEqual((p["alpha"], p["beta"], p["release"]), ("1.5.0-alpha.1", "1.5.0-beta.1", "1.5.0"))
        self.assertFalse(p["base_changed"])

    def test_counts_per_channel(self):
        tags = ["v1.0.0", "v1.5.0-alpha.1", "v1.5.0-alpha.2", "v1.5.0-beta.1"]
        self.assertEqual(v.next_version("1.5.0", "alpha", tags)["version"], "1.5.0-alpha.3")
        self.assertEqual(v.next_version("1.5.0", "beta", tags)["version"], "1.5.0-beta.2")
        self.assertEqual(v.next_version("1.5.0", "release", tags)["version"], "1.5.0")
        self.assertIsNone(v.next_version("1.5.0", "release", tags)["number"])

    def test_gaps_and_order_of_tags(self):
        tags = ["v1.5.0-beta.9", "v1.5.0-beta.2", "v1.5.0-beta.10"]
        self.assertEqual(v.next_number("1.5.0", "beta", tags), 11)

    def test_other_bases_ignored(self):
        tags = ["v1.4.0-beta.5", "v1.4.0"]
        self.assertEqual(v.next_version("1.5.0", "beta", tags)["version"], "1.5.0-beta.1")

    def test_released_base_moves_to_next_patch(self):
        tags = ["v1.5.0-beta.1", "v1.5.0"]
        p = v.plan("1.5.0", tags)
        self.assertEqual(p["base"], "1.5.1")
        self.assertTrue(p["base_changed"])
        self.assertEqual(p["beta"], "1.5.1-beta.1")
        self.assertEqual(p["release"], "1.5.1")
        tags += ["v1.5.1-beta.1", "v1.5.1-beta.2", "v1.5.1"]
        self.assertEqual(v.plan("1.5.0", tags)["alpha"], "1.5.2-alpha.1")

    def test_open_prerelease_line_continues(self):
        # a bump to 1.6.0 was used for 1.6.0-beta.7 but not committed / mod_version is still 1.5.0
        p = v.plan("1.5.0", self.TAGS)
        self.assertEqual(p["base"], "1.6.0")
        self.assertEqual(p["beta"], "1.6.0-beta.8")
        self.assertEqual(p["alpha"], "1.6.0-alpha.1")
        self.assertEqual(p["latest_tag"], "v1.6.0-beta.7")
        self.assertEqual(p["latest_release_tag"], "v1.0.0")

    def test_mod_version_raised_by_hand_wins(self):
        self.assertEqual(v.plan("2.0.0", self.TAGS)["beta"], "2.0.0-beta.1")

    def test_bump(self):
        tags = ["v1.5.0"]
        self.assertEqual(v.next_version("1.5.0", "beta", tags, "minor")["version"], "1.6.0-beta.1")
        self.assertEqual(v.next_version("1.5.0", "release", tags, "major")["version"], "2.0.0")
        self.assertEqual(v.next_version("1.5.0", "release", tags, "patch")["version"], "1.5.1")
        self.assertEqual(v.next_version("1.5.0", "alpha", [], "patch")["version"], "1.5.1-alpha.1")

    def test_cli(self):
        with tempfile.TemporaryDirectory() as d:
            tf = Path(d) / "tags.txt"
            tf.write_text("v1.5.0\nv1.5.1-beta.3\n")
            gh = Path(d) / "out.txt"
            buf = io.StringIO()
            with redirect_stdout(buf):
                v.main(["next", "beta", "--mod-version", "1.5.0", "--tags-file", str(tf), "--github-output", str(gh)])
            self.assertEqual(buf.getvalue().strip(), "1.5.1-beta.4")
            out = dict(l.split("=", 1) for l in gh.read_text().splitlines())
            self.assertEqual(out["tag"], "v1.5.1-beta.4")
            self.assertEqual(out["number"], "4")
            self.assertEqual(out["prerelease"], "true")
            buf = io.StringIO()
            with redirect_stdout(buf):
                v.main(["split", "1.5.1-beta.4"])
            self.assertEqual(buf.getvalue().split(), ["1.5.1", "beta", "4"])


def write_manifest(folder: Path, version: str, loaders=("neoforge", "fabric", "forge"), mcs=("1.21.1",),
                   make_jars=True) -> Path:
    """mcs: Minecraft versions or version groups ("1.21.2-1.21.3" = a jar for 1.21.2 and 1.21.3)."""
    entries = []
    for mc in mcs:
        lo_v, _, hi_v = mc.partition("-")
        gv = [lo_v, hi_v] if hi_v else [lo_v]
        for lo in loaders:
            e = {"loader": lo, "mc": gv[-1], "java": "21", "game_versions": gv, "display_loader": publish.LOADERS[lo]}
            jar = folder / publish.expected_name(e, version)
            if make_jars:
                jar.write_bytes(b"jar")
            e["file"] = str(jar)
            entries.append(e)
    m = folder / "manifest.json"
    m.write_text(json.dumps(entries))
    return m


class Manifest(unittest.TestCase):
    def test_matrix(self):
        with tempfile.TemporaryDirectory() as d:
            m = write_manifest(Path(d), "1.5.0-beta.3", mcs=("1.21.1", "1.20.1", "1.21.2-1.21.3"))
            entries = publish.load_manifest(m)
            self.assertEqual(publish.check(entries, "1.5.0-beta.3"), [])
            mx = publish.matrix(entries, "1.5.0-beta.3", "beta", "dist")["include"]
            self.assertEqual(len(mx), 9)
            names = [j["name"] for j in mx]
            self.assertEqual(names[:3], ["1.5.0-beta.3+mc1.21.2-1.21.3-fabric", "1.5.0-beta.3+mc1.21.2-1.21.3-forge",
                                         "1.5.0-beta.3+mc1.21.2-1.21.3-neoforge"])   # newest Minecraft first
            grp = next(j for j in mx if j["name"] == "1.5.0-beta.3+mc1.21.2-1.21.3-neoforge")
            self.assertEqual(grp["file"], "dist/prehistoricreborn-1.5.0-beta.3+mc1.21.2-1.21.3-neoforge.jar")
            self.assertEqual(grp["game_versions"], "1.21.2\n1.21.3")                    # every version of the group
            neo = next(j for j in mx if j["name"] == "1.5.0-beta.3+mc1.21.1-neoforge")
            self.assertEqual(neo["file"], "dist/prehistoricreborn-1.5.0-beta.3+mc1.21.1-neoforge.jar")
            self.assertEqual((neo["loaders"], neo["game_versions"], neo["java"], neo["version_type"]),
                             ("neoforge", "1.21.1", "21", "beta"))
            fab = next(j for j in mx if j["name"] == "1.5.0-beta.3+mc1.21.1-fabric")
            deps = fab["dependencies"].splitlines()
            self.assertIn("fabric-api(required){curseforge:fabric-api}{modrinth:fabric-api}", deps)
            self.assertFalse(any("forge-config-api-port" in d for d in deps))   # the mod's own config code: nothing to install
            self.assertIn("jei(optional){curseforge:jei}{modrinth:jei}", deps)
            self.assertNotIn("fabric-api", neo["dependencies"])
            json.dumps({"include": mx})   # fits a GitHub output

    def test_check_catches_overlapping_groups(self):
        with tempfile.TemporaryDirectory() as d:
            m = write_manifest(Path(d), "1.5.0", loaders=("fabric",), mcs=("1.21.2-1.21.3", "1.21.3"))
            probs = publish.check(publish.load_manifest(m), "1.5.0")
            self.assertTrue(any("also has another fabric jar" in p for p in probs))

    def test_names(self):
        self.assertEqual(publish.mc_label(["1.20.1"]), "mc1.20.1")
        self.assertEqual(publish.mc_label(["26.1", "26.1.1", "26.1.2"]), "mc26.1-26.1.2")
        self.assertEqual(publish.mc_range(["1.21.6", "1.21.7", "1.21.8"]), "1.21.6 - 1.21.8")

    def test_check_catches_wrong_names(self):
        with tempfile.TemporaryDirectory() as d:
            m = write_manifest(Path(d), "1.5.0-dev", make_jars=False)
            probs = publish.check(publish.load_manifest(m), "1.5.0-beta.1")
            self.assertTrue(any("expected the name" in p for p in probs))
            self.assertTrue(any("missing" in p for p in probs))

    def test_manifest_variants(self):
        with tempfile.TemporaryDirectory() as d:
            p = Path(d) / "m.json"
            p.write_text(json.dumps({"files": [{"file": "x/prehistoricreborn-1.5.0+mc1.21.1-neoforge.jar",
                                                "loader": "NeoForge", "mc": "1.21.1", "java": 21,
                                                "game_versions": "1.21.1"}]}))
            e = publish.load_manifest(p)[0]
            self.assertEqual((e["loader"], e["java"], e["game_versions"], e["display_loader"]),
                             ("neoforge", "21", ["1.21.1"], "NeoForge"))
            self.assertEqual(publish.jar_path(e, "dist").as_posix(),
                             "dist/prehistoricreborn-1.5.0+mc1.21.1-neoforge.jar")

    def test_manifest_dependency_override(self):
        e = {"loader": "fabric", "dependencies": ["fabric-api(required)"]}
        self.assertEqual(publish.dep_strings("fabric", e), ["fabric-api(required)"])

    def test_run_tag(self):
        tags = {"v1.5.0": "Prehistoric Reborn 1.5.0\n\nChannel: release\nWorkflow-Run: 111\nSource: abc",
                "v1.5.1-beta.1": "Prehistoric Reborn 1.5.1-beta.1\n\nChannel: beta\nWorkflow-Run: 222\n",
                "v1.4.0": ""}
        self.assertEqual(publish.run_tag("222", tags)["channel"], "beta")
        self.assertEqual(publish.run_tag("111", tags)["tag"], "v1.5.0")
        self.assertIsNone(publish.run_tag("22", tags))
        self.assertIsNone(publish.run_tag("333", tags))


class Changelog(unittest.TestCase):
    TEXT = changelog.HEADER + """## [Unreleased]

### Added

- New thing.

## [1.5.0] - 2026-12-04

### Added

- Old thing.

[Unreleased]: https://github.com/o/r/compare/v1.5.0...HEAD
[1.5.0]: https://github.com/o/r/releases/tag/v1.5.0
"""

    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.path = Path(self.tmp.name) / "CHANGELOG.md"
        self.path.write_text(self.TEXT)
        self._cl, self._git = changelog.CHANGELOG, changelog.git
        changelog.CHANGELOG = self.path
        self.tags = ["v1.5.0", "v1.5.1-alpha.1", "v1.5.1-beta.1", "v1.5.1-beta.2"]

        def fake_git(*args):
            if args[0] == "tag":
                return "\n".join(self.tags)
            if args[0] == "log":
                return "feat: a commit\nfix(lab): another\nchore(release): v1.5.0 [skip ci]"
            return ""
        changelog.git = fake_git

    def tearDown(self):
        changelog.CHANGELOG, changelog.git = self._cl, self._git
        self.tmp.cleanup()

    def test_previous_tag(self):
        self.assertEqual(changelog.previous_tag("1.5.1-beta.3"), "v1.5.1-beta.2")
        self.assertEqual(changelog.previous_tag("1.5.1-alpha.2"), "v1.5.1-alpha.1")
        self.assertEqual(changelog.previous_tag("1.5.1"), "v1.5.0")          # full release: previous full release
        self.assertEqual(changelog.previous_tag("1.5.1-beta.2"), "v1.5.1-beta.1")   # its own tag is skipped

    def test_prerelease_keeps_unreleased(self):
        body, changed = changelog.prepare("1.5.1-beta.3", "2026-12-05", "o/r")
        self.assertFalse(changed)
        self.assertEqual(self.path.read_text(), self.TEXT)
        self.assertIn("- New thing.", body)
        notes = changelog.notes("1.5.1-beta.3", body, "o/r")
        self.assertIn("**Beta build**", notes)
        self.assertIn("compare/v1.5.1-beta.2...v1.5.1-beta.3", notes)

    def test_prerelease_from_commits_when_unreleased_empty(self):
        self.path.write_text(self.TEXT.replace("### Added\n\n- New thing.\n\n", "", 1))
        body, _ = changelog.prepare("1.5.1-alpha.2", "2026-12-05")
        self.assertIn("- A commit", body)
        self.assertIn("**lab:** Another", body)
        self.assertNotIn("chore(release)", body)

    def test_full_release_moves_unreleased(self):
        body, changed = changelog.prepare("1.5.1", "2026-12-05", "o/r")
        self.assertTrue(changed)
        text = self.path.read_text()
        self.assertIn("## [Unreleased]\n\n## [1.5.1] - 2026-12-05\n\n### Added\n\n- New thing.", text)
        self.assertIn("[1.5.1]: https://github.com/o/r/compare/v1.5.0...v1.5.1", text)
        self.assertIn("[Unreleased]: https://github.com/o/r/compare/v1.5.1...HEAD", text)
        self.assertIn("- New thing.", body)
        # running again changes nothing
        _, changed = changelog.prepare("1.5.1", "2026-12-05", "o/r")
        self.assertFalse(changed)

    def test_notes_with_manifest(self):
        with tempfile.TemporaryDirectory() as d:
            m = write_manifest(Path(d), "1.5.1")
            notes = changelog.notes("1.5.1", "- x\n", "o/r", banner=True, manifest=str(m))
        self.assertIn("banner.png", notes)
        self.assertIn("| 1.21.1 | Fabric | `prehistoricreborn-1.5.1+mc1.21.1-fabric.jar` | Fabric API |", notes)
        self.assertIn("| 1.21.1 | Forge | `prehistoricreborn-1.5.1+mc1.21.1-forge.jar` | - |", notes)
        self.assertIn("| 1.21.1 | NeoForge | `prehistoricreborn-1.5.1+mc1.21.1-neoforge.jar` | - |", notes)
        self.assertNotIn("Beta build", notes)


class Collect(unittest.TestCase):
    def test_gathers_every_version(self):
        import collect
        with tempfile.TemporaryDirectory() as d:
            root = Path(d)
            for mc in ("1.21.1", "26.3"):
                rel = root / "versions" / mc / "build" / "release"
                rel.mkdir(parents=True)
                es = []
                for loader in ("neoforge", "fabric", "forge"):
                    name = f"prehistoricreborn-1.5.0-dev+mc{mc}-{loader}.jar"
                    (rel / name).write_bytes(b"PK")
                    es.append({"file": f"build/release/{name}", "loader": loader, "mc": mc, "java": "21",
                               "game_versions": [mc], "display_loader": loader})
                (rel / "manifest.json").write_text(json.dumps(es))
            old = collect.ROOT
            collect.ROOT = root
            try:
                out = collect.collect(["1.21.1", "26.3"], root / "build" / "release")
            finally:
                collect.ROOT = old
            self.assertEqual(len(out), 6)
            self.assertEqual([e["mc"] for e in out[:3]], ["26.3"] * 3)                 # newest Minecraft first
            self.assertEqual(out[0]["file"], "build/release/prehistoricreborn-1.5.0-dev+mc26.3-fabric.jar")
            self.assertTrue(all((root / e["file"]).exists() for e in out))
            self.assertEqual(json.loads((root / "build/release/manifest.json").read_text()), out)
        self.assertLess(collect.mc_key("1.21.11"), collect.mc_key("26.1"))
        self.assertLess(collect.mc_key("1.21.1"), collect.mc_key("1.21.11"))


class DryRun(unittest.TestCase):
    def test_rehearse_each_channel(self):
        tags = ["v1.0.0", "v1.5.0", "v1.5.1-beta.2"]
        for ch, want in (("alpha", "1.5.1-alpha.1"), ("beta", "1.5.1-beta.3"), ("release", "1.5.1")):
            lines = []
            r = dry_run.rehearse(ch, tags, "1.5.0", out=lines.append)
            self.assertEqual(r["version"]["version"], want)
            self.assertEqual(r["problems"], [])
            self.assertEqual(len(r["assets"]), 3)
            self.assertEqual({j["name"] for j in r["matrix"]["include"]},
                             {f"{want}+mc1.21.1-{lo}" for lo in ("neoforge", "fabric", "forge")})
            self.assertTrue(all(j["version_type"] == ch for j in r["matrix"]["include"]))


if __name__ == "__main__":
    unittest.main(verbosity=1)
