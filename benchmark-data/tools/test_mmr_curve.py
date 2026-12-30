"""Tests of mmr_curve (Epic 27, S07). Run: python3 -m unittest test_mmr_curve"""
import random
import unittest

import mmr_curve as mc

LEAGUES = {  # two leagues of three tiers, the Americas 100 lower and narrower
    "Gold 3": {"Europe": [2400, 2500], "Americas": [2300, 2380]},
    "Gold 2": {"Europe": [2500, 2600], "Americas": [2380, 2460]},
    "Gold 1": {"Europe": [2600, 2700], "Americas": [2460, 2540]},
    "Master 3": {"Europe": [2700, 2800], "Americas": [2540, 2640]},
    "Master 2": {"Europe": [2800, 2900], "Americas": [2640, 2740]},
    "Master 1": {"Europe": [2900, 3000], "Americas": [2740, 2840]},
}


class ScaleTest(unittest.TestCase):

    def test_europe_is_unchanged(self):
        self.assertEqual(2450.0, mc.europe_scale(2450, "Europe", LEAGUES))

    def test_americas_limits_map_onto_europe_limits(self):
        self.assertEqual(2400.0, mc.europe_scale(2300, "Americas", LEAGUES))
        self.assertEqual(2700.0, mc.europe_scale(2540, "Americas", LEAGUES))
        self.assertAlmostEqual(2450.0, mc.europe_scale(2340, "Americas", LEAGUES))

    def test_outside_the_limits_shifts_by_the_end_offset(self):
        self.assertEqual(2200.0, mc.europe_scale(2100, "Americas", LEAGUES))
        self.assertEqual(3260.0, mc.europe_scale(3100, "Americas", LEAGUES))

    def test_gm_joins_the_scale_with_its_top_only(self):
        leagues = dict(LEAGUES)
        leagues["GrandMaster"] = {"Europe": [2850, 3200], "Americas": [2500, 3100]}  # GM's lowest MMR lies inside master
        self.assertAlmostEqual(2450.0, mc.europe_scale(2340, "Americas", leagues))
        self.assertEqual(2700.0, mc.europe_scale(2540, "Americas", leagues))
        self.assertEqual(3200.0, mc.europe_scale(3100, "Americas", leagues))
        self.assertAlmostEqual(3100.0, mc.europe_scale(2970, "Americas", leagues))

    def test_league_starts(self):
        leagues = dict(LEAGUES)
        for name in ("Silver 3", "Platinum 3", "Diamond 3"):
            leagues[name] = {"Europe": [0, 1], "Americas": [0, 1]}
        starts = mc.league_starts(leagues)
        self.assertEqual(2400.0, starts["Gold"])
        self.assertEqual(2700.0, starts["Master"])
        self.assertEqual(3000.0, starts["GrandMaster"])


class IsotonicTest(unittest.TestCase):

    def test_monotone_input_is_kept(self):
        self.assertEqual([1, 2, 3], mc.isotonic([1, 2, 3], [1, 1, 1], True))

    def test_violators_are_pooled_by_weight(self):
        self.assertEqual([1.0, 2.5, 2.5, 4.0], mc.isotonic([1, 3, 2, 4], [1, 1, 1, 1], True))
        self.assertEqual([1.0, 2.75, 2.75], mc.isotonic([1, 3, 2], [1, 3, 1], True))

    def test_decreasing(self):
        self.assertEqual([3.0, 2.5, 2.5, 1.0], mc.isotonic([3, 2, 3, 1], [1, 1, 1, 1], False))


class CurveTest(unittest.TestCase):

    def test_kernel_median_of_a_constant_is_the_constant(self):
        points = [(2000 + 10 * i, 5.0, 1.0) for i in range(100)]
        value, size, width = mc.kernel_median(points, 2500)
        self.assertEqual(5.0, value)
        self.assertGreaterEqual(size, mc.MIN_KERNEL_EFFECTIVE)

    def test_kernel_widens_where_data_is_thin_and_gives_up_far_away(self):
        points = [(2000 + i, 1.0, 1.0) for i in range(40)]
        _, _, width = mc.kernel_median(points, 2300)
        self.assertGreater(width, mc.WIDTH)
        self.assertIsNone(mc.kernel_median(points, 9000)[0])

    def test_fit_recovers_a_linear_trend_and_is_monotone(self):
        rng = random.Random(1)
        points = [(x, 10.0 - x / 500.0 + rng.gauss(0, 1), 1.0) for x in (rng.uniform(2000, 5000) for _ in range(3000))]
        curve = mc.fit(points, higher_is_better=False)
        self.assertTrue(all(a >= b for a, b in zip(curve.values, curve.values[1:])))
        self.assertAlmostEqual(10.0 - 3500 / 500.0, curve.value_at(3500), delta=0.25)

    def test_value_outside_the_grid_is_none(self):
        curve = mc.Curve([100.0, 125.0], [1.0, 2.0], [1.0, 2.0], [30, 30])
        self.assertIsNone(curve.value_at(99))
        self.assertEqual(1.5, curve.value_at(112.5))

    def test_tier_starts_read_the_curve_and_add_pro_when_better(self):
        curve = mc.Curve([2400.0, 2700.0, 3000.0], [9, 8, 7], [9.0, 8.0, 7.0], [30, 30, 30])
        starts = {"Gold": 2400.0, "Master": 2700.0, "GrandMaster": 3000.0}
        got = mc.tier_starts(curve, starts, ["Gold", "Master", "GrandMaster"], False, pro_median=6.0, gm_mmr=3000.0)
        self.assertEqual([("Gold", 9.0), ("Master", 8.0), ("GrandMaster", 7.0), ("pro", 6.5)], got)
        worse_pro = mc.tier_starts(curve, starts, ["Gold"], False, pro_median=7.5, gm_mmr=3000.0)
        self.assertEqual([("Gold", 9.0)], worse_pro)



class PercentileTest(unittest.TestCase):

    def points(self, higher=True):
        rng = random.Random(3)
        out = []
        for _ in range(3000):
            x = rng.uniform(2000, 4000)
            value = (x / 100.0 if higher else -x / 100.0) + rng.gauss(0, 3)
            out.append((x, value, 1.0))
        return out

    def test_quantiles_of_a_window(self):
        pairs = [(v, 1.0) for v in range(1, 11)]
        self.assertEqual(1, mc.weighted_quantile(pairs, 0.1))
        self.assertEqual(5, mc.weighted_quantile(pairs, 0.5))
        self.assertEqual(9, mc.weighted_quantile(pairs, 0.9))

    def test_curves_are_monotone_and_ordered(self):
        for higher in (True, False):
            curves = mc.fit_percentiles(self.points(higher), higher, step=100.0)
            shares = sorted(curves.by_share)
            for q in shares:
                values = curves.by_share[q]
                for a, b in zip(values, values[1:]):
                    self.assertTrue(b >= a if higher else b <= a)
            for i in range(len(curves.xs)):
                column = [curves.by_share[q][i] for q in shares]
                self.assertEqual(sorted(column, reverse=not higher), column)

    def test_percentiles_spread_like_the_noise(self):
        curves = mc.fit_percentiles(self.points(), True, step=100.0)
        at = curves.xs.index(3000.0)
        self.assertAlmostEqual(30.0, curves.by_share[0.5][at], delta=0.8)
        self.assertAlmostEqual(30.0 + 1.2816 * 3, curves.by_share[0.9][at], delta=1.0)  # the 90th percentile of the noise

    def test_lower_is_better_reads_the_low_values_as_good(self):
        curves = mc.fit_percentiles(self.points(False), False, step=100.0)
        at = curves.xs.index(3000.0)
        self.assertLess(curves.by_share[0.9][at], curves.by_share[0.1][at])

    def test_level_reads_the_median_backwards(self):
        median = mc.Curve([1000.0, 1100.0, 1200.0, 1300.0], [], [10.0, 12.0, 12.0, 16.0], [])
        self.assertEqual((1050.0, 0), mc.level_mmr(median, 11.0, True))
        self.assertEqual((1150.0, 0), mc.level_mmr(median, 12.0, True))  # the middle of a flat stretch
        self.assertEqual((None, -1), mc.level_mmr(median, 9.0, True))
        self.assertEqual((None, 1), mc.level_mmr(median, 17.0, True))
        lower = mc.Curve([1000.0, 1100.0], [], [20.0, 10.0], [])
        self.assertEqual((1050.0, 0), mc.level_mmr(lower, 15.0, False))
        self.assertEqual((None, -1), mc.level_mmr(lower, 21.0, False))

    def test_beaten_share(self):
        shares = [0.1, 0.2, 0.3]
        self.assertEqual(0.0, mc.beaten_share(shares, [5.0, 6.0, 8.0], 4.0, True))
        self.assertEqual(1.0, mc.beaten_share(shares, [5.0, 6.0, 8.0], 9.0, True))
        self.assertAlmostEqual(0.25, mc.beaten_share(shares, [5.0, 6.0, 8.0], 7.0, True))
        self.assertAlmostEqual(0.15, mc.beaten_share(shares, [5.0, 5.0, 8.0], 5.0, True))  # a run of equal percentiles
        self.assertAlmostEqual(0.25, mc.beaten_share(shares, [8.0, 6.0, 5.0], 5.5, False))

    def test_values_at(self):
        curves = mc.PercentileCurves([1000.0, 1100.0], {0.1: [1.0, 3.0], 0.5: [2.0, 4.0]}, [], True)
        self.assertEqual([2.0, 3.0], mc.values_at(curves, 1050.0))
        self.assertIsNone(mc.values_at(curves, 900.0))



class OutcomeBalanceTest(unittest.TestCase):
    """S10: wins and losses weigh half each inside a key's cohort."""

    @staticmethod
    def game(weight, cohort="Gold"):
        import curve_inputs as cin
        return cin.Obs(None, 1.0, weight, "p", ("ZvT", cohort), cohort)

    def test_three_wins_and_one_loss_weigh_half_each_and_keep_the_total(self):
        import curve_inputs as cin
        games = [self.game(1.0), self.game(1.0), self.game(1.0), self.game(1.0)]
        out = cin.balance_outcomes(games, [cin.WIN, cin.WIN, cin.WIN, cin.LOSS])
        self.assertAlmostEqual(sum(g.weight for g in out[:3]), 2.0)
        self.assertAlmostEqual(out[3].weight, 2.0)

    def test_ratios_inside_an_outcome_stay(self):
        import curve_inputs as cin
        out = cin.balance_outcomes([self.game(1.0), self.game(3.0), self.game(2.0)], [cin.WIN, cin.WIN, cin.LOSS])
        self.assertAlmostEqual(out[1].weight / out[0].weight, 3.0)
        self.assertAlmostEqual(sum(g.weight for g in out), 6.0)

    def test_cohorts_balance_apart_and_a_one_sided_cohort_keeps_its_weights(self):
        import curve_inputs as cin
        games = [self.game(1.0), self.game(3.0), self.game(5.0, "pro"), self.game(7.0, "pro")]
        out = cin.balance_outcomes(games, [cin.WIN, cin.LOSS, cin.WIN, cin.WIN])
        self.assertEqual([g.weight for g in out], [2.0, 2.0, 5.0, 7.0])

    def test_ties_and_unknown_results_keep_their_weights(self):
        import curve_inputs as cin
        out = cin.balance_outcomes([self.game(1.0), self.game(3.0), self.game(4.0)], [cin.WIN, cin.LOSS, "Tie"])
        self.assertEqual([g.weight for g in out], [2.0, 2.0, 4.0])


if __name__ == "__main__":
    unittest.main()
