# Epic 27, S06: the corpus without outlier players

Question (maintainer, 2026-12-30): does the "standard macro game" look different once smurfs, provisional players and weird games
stop counting fully? Method: flag such player-games, let them weigh a quarter (not removed), rebuild the MMR curves, compare.

Tools: `benchmark-data/tools/sc2pulse_history.py` (account history), `benchmark-data/tools/corpus_outliers.py` (the flags, written
to `corpus-outlier-flags.json`), `mmr_curve_writer.py curves` (reads the flags). Ant: `CORPUS_OUTLIERS`, then `MMR_CURVES`.

Account histories: [SC2Pulse](https://sc2pulse.nephest.com) by nephest, used for this non-commercial study. 7,299 ladder
player-games asked, 7,291 matched to a character, 7,206 with a season team on the game's race. The maintainer's own accounts were
excluded from the lookup. No account ids are kept in a committed file.

## Signals

| signal | a player-game is flagged when |
|---|---|
| short | the game ended before 7:00 game clock (both players) |
| idle | a player gave no command in the last 60 s (both players) |
| one-sided | 44 workers reached 4:00 or more apart, or by one player only, by 6:00, in a game of 8:00 or more (both players) |
| provisional | fewer than 20 games on the race this season and none the season before |
| climbing | the season's rating on the race is 500 or more above the game's MMR |
| main-elsewhere | another race, or another character of the same account, rated 700 or more above the game's MMR that season |
| macro-far | 8 or more rated values whose median level is 1,000 MMR or more above the game's own MMR |

The account signals and macro-far apply to ladder games only; pro games get the three weird-game flags only.

Two signals were tightened after a first run:

- **one-sided** first used 2:30 and "one player only, at any time": it flagged a third of Silver and Gold games. A player who never
  reaches 44 workers is normal there, not a weird game.
- **macro-far** first counted both directions. Checked against the account evidence: among climbing and main-elsewhere games, 16 %
  play 1,000 or more above their MMR, against 4 % of all games, so the upward side finds smurfs four times more often than chance.
  The downward side tracked no account evidence. Macro reads a player's MMR only to about ±800, so that side was mostly noise.

## Flags

2,012 of 8,773 counted player-games (23 %) are flagged; 179 carry more than one reason.

| league | player-games | flagged | short % | idle % | one-sided % | provisional % | climbing % | main-elsewhere % | macro-far % |
|---|---|---|---|---|---|---|---|---|---|
| Silver | 415 | 169 (41 %) | 17 | 3 | 10 | 7 | 2 | 1 | 8 |
| Gold | 406 | 193 (48 %) | 16 | 6 | 13 | 6 | 3 | 1 | 14 |
| Platinum | 551 | 219 (40 %) | 21 | 5 | 8 | 3 | 0 | 1 | 9 |
| Diamond | 590 | 194 (33 %) | 20 | 3 | 3 | 1 | 0 | 0 | 9 |
| Master | 2,294 | 462 (20 %) | 13 | 0 | 2 | 2 | 0 | 0 | 3 |
| GrandMaster | 3,034 | 479 (16 %) | 12 | 0 | 1 | 2 | 0 | 0 | 0 |
| pro | 1,475 | 292 (20 %) | 15 | 2 | 2 | 0 | 0 | 0 | 0 |

Totals: short 1,270, macro-far 269, one-sided 258, provisional 193, idle 139, climbing 46, main-elsewhere 26.

## How far the curves move

For every key and league MMR range, the old median is placed on the new curve. "10 points" means the old median now beats 60 %
(or 40 %) of the games instead of 50 %: one rank step. Numbers are percentile points.

| league | key cells | typical move | 1 in 10 cells moves more than | largest | average direction |
|---|---|---|---|---|---|
| Silver | 126 | 3.5 | 10.0 | 40.0 | +2.0 (easier) |
| Gold | 136 | 2.7 | 8.8 | 18.5 | +3.0 (easier) |
| Platinum | 136 | 3.3 | 9.0 | 16.3 | +3.8 (easier) |
| Diamond | 128 | 3.0 | 10.0 | 14.0 | +3.9 (easier) |
| Master | 135 | 1.9 | 6.8 | 10.4 | +0.3 |
| GrandMaster | 134 | 1.4 | 7.5 | 20.0 | -1.3 (stricter) |

"Easier" means the cleaned median is weaker. In Silver to Diamond, 61 to 82 % of the cells move that way. Once smurfs and weird
games weigh less, the typical low-league player is a little weaker than the old curves said. Masters hardly moves; GM gets a
little stricter.

**Is it more than noise?** The same number of player-games per league was down-weighted at random, three times. That moved 19, 25 and
21 cells by 10 points or more, with no direction (every league's average within ±0.9). The real flags move **62 cells**, with a
clear direction.

**Which signal moves it?** Each signal group alone: macro-far 32 cells (269 games, the most per game), short 22, one-sided and idle
12, account history 6. All flags but macro-far: 30 cells. The account flags alone move nothing systematic: too few games, and many
confirmed smurfs play near their MMR anyway.

**Caveat.** macro-far flags games that sit high on the curves, so down-weighting them must lower the low-league medians somewhat.
Part of its effect is that mechanical pull, not proven smurfs. It is four times richer in smurfs than chance, but most of its 269
games have no account evidence.

**Keys lost.** Down-weighting lowers the effective sizes. Three Zerg milestones no longer cover three league starts and become
unrated, as other thin keys already are: DRONES_55 ZvZ, DRONES_80 ZvP, SUPPLY_200 ZvT (136 rated keys instead of 139).

**Goldens.** 14 ranks change in the golden replays, in both directions. In the low leagues they go up: Silver to Gold, Platinum to
Diamond. Master trades with Diamond and GM.

## Decision

The rule set before the run: adopt when a key's old median sits 10 or more points off over a league's range. It does (62 cells,
against about 22 at random), so the cleaned curves are `larva-mmr-curves.properties` for 5.0. `mmr_curve_writer.py curves
--no-outliers` builds the uncleaned curves.
