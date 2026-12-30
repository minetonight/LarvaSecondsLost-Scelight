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


if __name__ == "__main__":
    unittest.main()
