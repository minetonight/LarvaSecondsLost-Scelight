"""Tests of corpus_outliers.py (Epic 27, S06): python3 -m unittest test_corpus_outliers (from benchmark-data/tools)."""

import unittest

import corpus_outliers as co

L = co.LOOPS_PER_SECOND


def game(season_games=50, before_games=10, rating=3000, mmr=3000, other_races=None, others=None):
    own = {"10": {"Zerg": [season_games, rating]}, "9": {"Zerg": [before_games, 2900]} if before_games else {}}
    own["10"].update(other_races or {})
    return {"season": 10, "character": 1, "race": "Zerg", "mmr": mmr, "own": own, "others": others or []}


class HistoryTest(unittest.TestCase):

    def test_a_settled_account_has_no_flag(self):
        self.assertEqual(co.history_reasons(game()), [])

    def test_few_games_and_none_before_is_provisional(self):
        self.assertIn("provisional", co.history_reasons(game(season_games=12, before_games=0)))
        self.assertNotIn("provisional", co.history_reasons(game(season_games=12, before_games=5)))

    def test_a_season_rating_far_above_the_game_is_climbing(self):
        self.assertIn("climbing", co.history_reasons(game(rating=3600, mmr=3000)))
        self.assertNotIn("climbing", co.history_reasons(game(rating=3400, mmr=3000)))

    def test_a_higher_race_or_account_is_main_elsewhere(self):
        self.assertIn("main-elsewhere", co.history_reasons(game(other_races={"Protoss": [80, 3800]})))
        self.assertIn("main-elsewhere", co.history_reasons(game(others=[{"10": {"Terran": [40, 4000]}}])))
        self.assertNotIn("main-elsewhere", co.history_reasons(game(others=[{"9": {"Terran": [40, 4000]}}])))

    def test_no_season_or_character_gives_nothing(self):
        self.assertEqual(co.history_reasons(dict(game(), season=None)), [])
        self.assertEqual(co.history_reasons(dict(game(), character=None)), [])


def row(stem, player, length, last=None, drones=None):
    return {"stem": stem, "player": player, "replayLoops": length, "lastCmdLoop": last, "drones44": drones}


class WeirdTest(unittest.TestCase):

    def test_a_normal_game_has_no_flag(self):
        out = co.weird_reasons([row("g", "a", int(15 * 60 * L), int(15 * 60 * L) - 10, int(5 * 60 * L)),
                                row("g", "b", int(15 * 60 * L), int(15 * 60 * L) - 50, int(5.5 * 60 * L))])
        self.assertEqual(dict(out), {})

    def test_short_game_flags_both_players(self):
        out = co.weird_reasons([row("g", "a", int(6 * 60 * L)), row("g", "b", int(6 * 60 * L))])
        self.assertEqual(out[("g", "a")], ["short"])
        self.assertEqual(out[("g", "b")], ["short"])

    def test_idle_player(self):
        length = int(12 * 60 * L)
        out = co.weird_reasons([row("g", "a", length, length - int(61 * L), int(5 * 60 * L)), row("g", "b", length, length, int(5 * 60 * L))])
        self.assertIn("idle", out[("g", "b")])

    def test_one_sided_openings(self):
        length = int(12 * 60 * L)
        apart = co.weird_reasons([row("g", "a", length, None, int(4 * 60 * L)), row("g", "b", length, None, int(8.1 * 60 * L))])
        self.assertIn("one-sided", apart[("g", "a")])
        one = co.weird_reasons([row("g", "a", length, None, int(5 * 60 * L)), row("g", "b", length, None, None)])
        self.assertIn("one-sided", one[("g", "b")])
        close = co.weird_reasons([row("g", "a", length, None, int(4 * 60 * L)), row("g", "b", length, None, int(7.9 * 60 * L))])
        self.assertEqual(dict(close), {})

    def test_one_late_44_is_low_league_play_not_a_weird_game(self):
        length = int(12 * 60 * L)
        late = co.weird_reasons([row("g", "a", length, None, int(7 * 60 * L)), row("g", "b", length, None, None)])
        self.assertEqual(dict(late), {})


class MacroTest(unittest.TestCase):

    def test_the_median_level_needs_eight_values(self):
        self.assertIsNone(co.macro_level([3000.0] * 7))
        self.assertEqual(co.macro_level([1000.0, 2000.0] + [3000.0] * 7), 3000.0)

    def test_macro_far_counts_only_play_above_the_own_mmr(self):
        import mmr_curve as mc
        from collections import namedtuple
        Obs = namedtuple("Obs", "x value")
        Item = namedtuple("Item", "key games ids")
        curve = mc.Curve([1000.0, 5000.0], [10.0, 50.0], [10.0, 50.0], [0.0, 0.0])   # value v reads as level 100 * v
        curves = {"k": (curve, True)}
        above = [Item("k", [Obs(2000.0, 35.0)] * 8, [("g", "a")] * 8)]
        below = [Item("k", [Obs(4000.0, 25.0)] * 8, [("g", "b")] * 8)]
        self.assertEqual(co.macro_reasons(above, curves), {("g", "a"): ["macro-far"]})
        self.assertEqual(co.macro_reasons(below, curves), {})


if __name__ == "__main__":
    unittest.main()
