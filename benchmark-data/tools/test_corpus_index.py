"""Unit tests of the corpus index rules (Epic 27, S01). Run from benchmark-data/tools: python3 -m unittest test_corpus_index"""

import tempfile
import unittest
from pathlib import Path
from unittest import mock

import corpus_index as ci

LEAGUES = {name: {"Europe": [low, low + 99], "Americas": [low - 50, low + 49]}
           for name, low in zip(ci.bb.TABLE_ROWS[1:], range(5000, 5000 - 100 * 18, -100))}


def player(toon="2-S2-1-1", race="Zerg", mmr=4000, server="Europe", rnd=False, human=True):
    return {"toon": toon, "race": race, "mmr": mmr, "server": server, "random": rnd, "human": human,
            "tier": "Diamond 2" if mmr else None}


def game(players=None, **over):
    base = {"type": "1v1", "speed": "Faster", "ladder": True, "startWorkers": [12, 12], "date": "2026-11-01",
            "lengthLoops": 20000, "role": "ladder", "file": "f", "players": players or [player(), player("2-S2-1-2", "Terran", 4100)]}
    base.update(over)
    return base


class RaceNames(unittest.TestCase):

    def test_english_and_russian(self):
        self.assertEqual("Zerg", ci.race_name("Zerg"))
        self.assertEqual("Protoss", ci.race_name("Протоссы"))
        self.assertEqual("Terran", ci.race_name("Терраны"))
        self.assertEqual("Zerg", ci.race_name("Зерг"))

    def test_unknown_is_none(self):
        self.assertIsNone(ci.race_name("저그"))
        self.assertIsNone(ci.race_name(None))


class Tiers(unittest.TestCase):

    def test_tier_by_server(self):
        master1 = LEAGUES["Master 1"]["Europe"][0]
        self.assertEqual("Master 1", ci.tier_of(master1, "Europe", LEAGUES))
        self.assertEqual("GrandMaster", ci.tier_of(LEAGUES["Master 1"]["Europe"][1], "Europe", LEAGUES))
        self.assertEqual("Master 1", ci.tier_of(master1 - 10, "Americas", LEAGUES))

    def test_below_everything_is_bronze(self):
        self.assertEqual("Bronze 3", ci.tier_of(0, "Europe", LEAGUES))


class LadderRules(unittest.TestCase):

    def reason(self, g, i=0, best=None):
        return ci.ladder_reason(g, g["players"][i], g["players"][1 - i], best or {})

    def test_a_clean_game_counts(self):
        self.assertIsNone(self.reason(game()))

    def test_each_rule(self):
        cases = [
            (game(type="2v2"), "not 1v1 between humans"),
            (game(players=[player(), player("x", "Terran", 4000, human=False)]), "not 1v1 between humans"),
            (game(speed="Normal"), "not Faster"),
            (game(ladder=False), "not ladder"),
            (game(startWorkers=[8, 8]), "not 12 starting workers"),
            (game(date="2024-11-25"), "before 5.0.14"),
            (game(lengthLoops=4 * 1344 - 1), "shorter than 4:00"),
            (game(players=[player(), player("x", "Terran", None)]), "MMR missing"),
            (game(players=[player(server="Korea"), player("x", "Terran")]), "server Korea"),
            (game(players=[player(), player("x", "Terran", rnd=True)]), "Random"),
            (game(players=[player(), player("x", None)]), "race name unknown"),
            (game(players=[player(mmr=4000), player("x", "Terran", 4301)]), "MMR gap above 300"),
        ]
        for g, expected in cases:
            self.assertEqual(expected, self.reason(g))

    def test_gap_of_exactly_300_counts(self):
        self.assertIsNone(self.reason(game(players=[player(mmr=4000), player("x", "Terran", 4300)])))

    def test_four_minutes_count(self):
        self.assertIsNone(self.reason(game(lengthLoops=4 * 1344)))

    def test_off_race(self):
        best = {"2-S2-1-1": {"Zerg": 4000, "Protoss": 4400}}
        self.assertEqual("off-race", self.reason(game(), best=best))
        best = {"2-S2-1-1": {"Zerg": 4000, "Protoss": 4399}}
        self.assertIsNone(self.reason(game(), best=best))

    def test_own_race_peak_is_not_off_race(self):
        best = {"2-S2-1-1": {"Zerg": 4800}}
        self.assertIsNone(self.reason(game(), best=best))

    def test_off_race_evidence_only_inside_the_window(self):
        old = game(date="2020-01-01", players=[player(race="Protoss", mmr=5000), player("x", "Terran", 5000)])
        best = ci.off_race_best([old, game()])
        self.assertEqual({"Zerg": 4000}, best["2-S2-1-1"])


class ProRules(unittest.TestCase):

    def test_pro_needs_no_mmr_or_ladder(self):
        g = game(role="pro", ladder=False, players=[player(mmr=None, server=None), player("x", "Terran", None, None)])
        self.assertIsNone(ci.pro_reason(g, g["players"][0], g["players"][1]))

    def test_pro_keeps_workers_and_date(self):
        g = game(role="pro", startWorkers=[8, 8])
        self.assertEqual("not 12 starting workers", ci.pro_reason(g, g["players"][0], g["players"][1]))


class PlayerGames(unittest.TestCase):

    def test_both_players_with_matchup_and_cohort(self):
        rows = ci.player_games([game()])
        self.assertEqual(["ZvT", "TvZ"], [r["matchup"] for r in rows])
        self.assertEqual(["Diamond", "Diamond"], [r["cohort"] for r in rows])

    def test_pro_cohort(self):
        rows = ci.player_games([game(role="pro")])
        self.assertEqual(["pro", "pro"], [r["cohort"] for r in rows])


class Sources(unittest.TestCase):

    def test_inbox_is_ladder_and_pro_inbox_is_pro(self):
        with tempfile.TemporaryDirectory() as tmp:
            ladder, pro = Path(tmp, "inbox"), Path(tmp, "pro")
            ladder.mkdir()
            pro.mkdir()
            Path(ladder, "a.SC2Replay").write_bytes(b"")
            Path(pro, "b.SC2Replay").write_bytes(b"")
            Path(pro, "notes.txt").write_bytes(b"")
            with mock.patch.object(ci, "MANIFESTS", ()), mock.patch.object(ci, "INBOX", ladder), \
                    mock.patch.object(ci, "PRO_INBOX", pro):
                found = [(source, role, path.name) for source, role, path in ci.sources()]
        self.assertEqual([("inbox", "ladder", "a.SC2Replay"), ("pro-inbox", "pro", "b.SC2Replay")], found)


if __name__ == "__main__":
    unittest.main()
