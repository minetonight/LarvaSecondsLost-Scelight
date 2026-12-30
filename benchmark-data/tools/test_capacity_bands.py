"""Tests of capacity_bands.py (Epic 30, 4.7): python3 -m unittest test_capacity_bands (from benchmark-data/tools)."""

import csv
import tempfile
import unittest
from pathlib import Path

import capacity_bands as cb

LEAGUES = [("Silver", 0.70, 2500), ("Gold", 0.80, 3000), ("Platinum", 0.86, 3500), ("Diamond", 0.91, 4200), ("Master", 0.95, 5000),
           ("GrandMaster", 0.98, 6000)]


def write_csv(path: Path, rows: list) -> None:
    with path.open("w", encoding="utf-8", newline="") as handle:
        writer = csv.writer(handle)
        writer.writerow(["file", "cohort", "matchup", "player", "phase", "capacity", "moneyForLarva"])
        writer.writerows(rows)


class CapacityBandsTest(unittest.TestCase):

    def games(self, spread: float):
        """25 games per league around its ratio (spread: the share of a game's ratio that is noise) and 25 pro games at 100%."""
        rows, mmr = [], {}
        for cohort, ratio, rating in LEAGUES:
            for i in range(25):
                name = "%s-%d.SC2Replay" % (cohort, i)
                value = ratio + spread * ((i % 5) - 2) / 10.0
                rows.append([name, cohort, "ZvT", "p", "EARLY", "%.4f" % (value * 1000), "1000"])
                mmr[(name, "p")] = rating + i
        rows += [["pro-%d.SC2Replay" % i, "pro", "ZvT", "p", "EARLY", "%.4f" % (1000 + (i % 3) - 1), "1000"] for i in range(25)]
        rows.append(["broke.SC2Replay", "pro", "ZvT", "p", "EARLY", "500", "0"])  # no income left for larva: left out
        return rows, mmr

    def compute(self, spread: float) -> dict:
        rows, mmr = self.games(spread)
        with tempfile.TemporaryDirectory() as folder:
            path = Path(folder) / "rates.csv"
            write_csv(path, rows)
            return cb.compute(cb.read(path), mmr)

    def test_a_phase_that_separates_the_leagues_is_rated(self):
        result = self.compute(0.05)
        early = result["EARLY"]
        self.assertTrue(early["rated"])
        self.assertAlmostEqual(early["target"], 1000.0)
        self.assertLess(early["rho"], -cb.RHO_MIN)
        lines = cb.property_lines(result)
        self.assertIn("capacitytarget.EARLY=1000", lines)
        band = [line for line in lines if line.startswith("capacitydist.EARLY=")][0]
        starts = [float(tier.split(":")[1]) for tier in band.split("=")[1].split(",")]
        self.assertEqual(starts, sorted(starts, reverse=True))  # weakest first, lower is better
        self.assertTrue(band.split("=")[1].startswith("silver:"))
        self.assertFalse(result["MID"]["rated"])  # no games in Mid
        self.assertFalse(any(line.startswith("capacitydist.MID") for line in lines))

    def test_noise_that_hides_the_leagues_is_not_rated(self):
        result = self.compute(4.0)
        self.assertFalse(result["EARLY"]["rated"])
        self.assertEqual([line for line in cb.property_lines(result) if not line.startswith("#")], [])
        self.assertIn("| EARLY |", "\n".join(cb.report_lines(result)))


if __name__ == "__main__":
    unittest.main()
