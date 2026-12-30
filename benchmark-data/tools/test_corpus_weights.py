#!/usr/bin/env python3
"""Unit tests of corpus_weights (Epic 27, S03): python3 -m unittest test_corpus_weights (in benchmark-data/tools)."""

import io
import unittest

import corpus_weights as cw


def row(person, tier="Diamond 1", server="Europe", cohort="Diamond", race="Zerg", file=None):
    return {"file": file or "x/%s-%s.SC2Replay" % (person, id(object())), "name": person, "race": race, "matchup": "ZvT",
            "cohort": cohort, "tier": tier, "server": server, "person": person}


def shares(rows, weights, key):
    out = {}
    for r, w in zip(rows, weights):
        out[r[key]] = out.get(r[key], 0.0) + w
    return out


class WeightsTest(unittest.TestCase):

    def test_equal_players_equal_weights(self):
        rows = [row("p%d" % i, server="Europe" if i % 2 else "Americas") for i in range(30)]
        weights = cw.cell_weights(rows)
        self.assertAlmostEqual(sum(weights), 1.0)
        self.assertAlmostEqual(min(weights), max(weights))
        self.assertIsNone(cw.cell_problem(rows, weights))

    def test_tiers_count_the_same(self):
        rows = [row("a%d" % i, tier="Diamond 1", server="Europe" if i % 2 else "Americas") for i in range(30)]
        rows += [row("b%d" % i, tier="Diamond 3", server="Europe" if i % 2 else "Americas") for i in range(10)]
        weights = cw.cell_weights(rows)
        tiers = shares(rows, weights, "tier")
        self.assertAlmostEqual(tiers["Diamond 1"], 0.5, places=4)
        self.assertAlmostEqual(tiers["Diamond 3"], 0.5, places=4)

    def test_one_player_at_most_ten_percent(self):
        rows = [row("big", server="Europe" if i % 2 else "Americas") for i in range(40)]
        rows += [row("p%d" % i, server="Europe" if i % 2 else "Americas") for i in range(30)]
        weights = cw.cell_weights(rows)
        self.assertLessEqual(shares(rows, weights, "person")["big"], 0.10 + 1e-6)
        self.assertIsNone(cw.cell_problem(rows, weights))

    def test_one_server_at_most_65_percent(self):
        rows = [row("eu%d" % i, server="Europe") for i in range(40)] + [row("na%d" % i, server="Americas") for i in range(10)]
        weights = cw.cell_weights(rows)
        self.assertAlmostEqual(shares(rows, weights, "server")["Europe"], 0.65, places=4)
        self.assertIsNone(cw.cell_problem(rows, weights))

    def test_fewer_than_ten_players_fail(self):
        rows = [row("p%d" % (i % 8), server="Europe" if i % 2 else "Americas") for i in range(40)]
        weights = cw.cell_weights(rows)
        self.assertIn("one player holds 12 %", cw.cell_problem(rows, weights))  # 8 players cannot each stay at 10 %

    def test_one_server_only_fails(self):
        rows = [row("eu%d" % i, server="Europe") for i in range(40)]
        weights = cw.cell_weights(rows)
        self.assertIn("server", cw.cell_problem(rows, weights))

    def test_small_cell_fails_on_effective_size(self):
        rows = [row("p%d" % i, server="Europe" if i % 2 else "Americas") for i in range(12)]
        self.assertIn("effective size 12.0", cw.cell_problem(rows, cw.cell_weights(rows)))

    def test_zerg_pros_a_quarter_each(self):
        rows = [row(p, tier=None, cohort="pro") for p in ("Serral",) * 50 + ("Reynor",) * 30 + ("Lambo",) * 10 + ("Solar",) * 10]
        weights = cw.cell_weights(rows, pro_quarters=True)
        for pro in cw.ZERG_PROS:
            self.assertAlmostEqual(shares(rows, weights, "person")[pro], 0.25)
        self.assertIsNone(cw.cell_problem(rows, weights, pro_quarters=True))

    def test_zerg_pro_missing_fails(self):
        rows = [row(p, tier=None, cohort="pro") for p in ("Serral",) * 40 + ("Reynor",) * 40]
        weights = cw.cell_weights(rows, pro_quarters=True)
        self.assertIn("Lambo, Solar", cw.cell_problem(rows, weights, pro_quarters=True) or "effective")


class RowsTest(unittest.TestCase):

    def test_pro_names_lose_the_clan(self):
        self.assertEqual("Solar", cw.pro_name("FalconsSolar"))
        self.assertEqual("Clem", cw.pro_name("LiquidClem"))
        self.assertEqual("maru", cw.pro_name("VITmaru"))
        self.assertEqual("Serral", cw.pro_name("Serral"))

    def test_zerg_pro_tier_is_four_players(self):
        self.assertTrue(cw.is_pro_row("Zerg", "FalconsSolar"))
        self.assertFalse(cw.is_pro_row("Zerg", "Dark"))
        self.assertTrue(cw.is_pro_row("Terran", "Cure"))

    def test_weigh_and_failing(self):
        good = [row("p%d" % i, server="Europe" if i % 2 else "Americas") for i in range(30)]
        bad = [dict(row("q%d" % i), matchup="ZvZ") for i in range(5)]
        weights, problems = cw.weigh(good + bad, lambda r: (r["matchup"], r["cohort"]))
        self.assertEqual(35, len(weights))
        self.assertEqual([("ZvZ", "Diamond")], list(problems))
        self.assertEqual([], cw.failing(problems, [("ZvT", "Diamond")]))
        failures = cw.failing(problems, [("ZvT", "Diamond"), ("ZvZ", "Diamond")])
        self.assertEqual([("ZvZ", "Diamond")], [cell for cell, _ in failures])
        out = io.StringIO()
        cw.warn_failing(failures, out)
        self.assertIn("('ZvZ', 'Diamond'): effective size 5.0", out.getvalue())


class MedianTest(unittest.TestCase):

    def test_equal_weights_match_the_plain_median(self):
        self.assertEqual(3, cw.weighted_median([5, 1, 3], [1, 1, 1]))
        self.assertEqual(2.5, cw.weighted_median([4, 1, 3, 2], [1, 1, 1, 1]))

    def test_weights_move_the_median(self):
        self.assertEqual(1, cw.weighted_median([1, 2, 3], [0.6, 0.2, 0.2]))
        self.assertEqual(3, cw.weighted_median([1, 2, 3], [0.2, 0.2, 0.6]))

    def test_quantile(self):
        self.assertEqual(1, cw.weighted_quantile([1, 2, 3, 4], [1, 1, 1, 1], 0.1))
        self.assertEqual(4, cw.weighted_quantile([1, 2, 3, 4], [1, 1, 1, 1], 0.9))


if __name__ == "__main__":
    unittest.main()
