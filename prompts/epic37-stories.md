# Epic 37 — Implementation stories

| | |
|---|---|
| **Epic** | [prompts/epic37-archon-mode.md](epic37-archon-mode.md) (D-01 to D-10, F-1 to F-5) |
| **Created** | 2027-01-02 |
| **Status** | S01 to S08 done 2027-01-02; S09 waits for the maintainer's push and the smoke check |
| **Commits** | d0b4d74 (S01 to S08), the 5.2 commit after it (S09) |
| **Precedence** | 1. the maintainer's decisions (epic §2, §4) → 2. this file → 3. the rest of the epic |

Written for the agents that implement Epic 37 and for the maintainer who reviews them afterwards.

## 0. Rules for every story

- Java 7 source level: no lambdas, no default methods, no Java 8 API.
- A replay without archon teams gives the same result as in 5.1: every existing golden passes unchanged.
- Module texts are impersonal, with correct plurals; times only through `LarvaGameClock`, colors only from `LarvaPalette` or the replay.
- Never run a headless tool while Scelight is running; stopping Scelight to test or deploy is allowed.
- No replay of the maintainer's friends and no name from one goes into the repository (D-10).
- Publishing needs the maintainer's OK.

## 1. Story index

| Story | Title | Size | Depends on | Status |
|---|---|---|---|---|
| E37-S01 | Who plays which player | S | — | done |
| E37-S02 | The adapter: an archon replay as a game between players | M | S01 | done |
| E37-S03 | Commands of every partner | M | S02 | done |
| E37-S04 | Replays Scelight fails on | S | S02 | done |
| E37-S05 | Multi page: the Archon choice | M | S02 | done |
| E37-S06 | Fixtures, dump and golden | S | S03, S04 | done |
| E37-S07 | Help, knowhow | S | S05 | done |
| E37-S08 | Checks | S | S03 to S07 | done |
| E37-S09 | Release 5.2 | S | S08 | committed, not pushed |

## 2. Stories

### E37-S01 Who plays which player

**Files:** `archon/ArchonTeams.java` (new), test `archon/ArchonTeamsTest.java`.

**Do:** pure logic on plain values, no Scelight types: from the lobby slots (index, user id, tandem leader, team) and the setup events (player id, user id, slot index), give each tracker player with its members in lobby order and its leader. Without tracker events (Scelight's cache has none) group the slots by their tandem leader, with ids in lobby order.

**Done when:** tests cover 1 against 2, 2 against 2, four partners, player ids against the lobby order, a computer player, an observer, and the grouping without setup events.

**Done:** 2027-01-02. As described. A seat without a user is a computer player.

### E37-S02 The adapter: an archon replay as a game between players

**Files:** `archon/InterfaceView.java`, `archon/ArchonGame.java`, `archon/ArchonAwareParserEngine.java` (new); `ReplaySummaryService.java` uses the engine; tests. The command-line tools behind the bands keep Scelight's engine, so that archon games cannot enter the corpus through them.

**Do:**
- `ArchonAwareParserEngine` wraps the `IRepParserEngine` the module uses. A replay without a tandem leader in its slots is returned as it came, the same object.
- For an archon replay it returns a view of the processor: `getUsersByPlayerId()` has one user per tracker player, `getUsersByUserId()` gives that same user for every partner, `getReplay().getDetails().getPlayerList()` has one entry per player, `getPlayersGrouped()` and `getWinnersString()` use the team names. Everything else goes to Scelight's object.
- The team's user: name (D-04), player, slot, MMR and region of the leader, the latest command loop of all partners.

**Done when:** tests with fake API objects cover the views; names, races, colors, matchups and MMR of a team are right; and a 1v1 replay keeps its processor object.

**Done:** 2027-01-02. As described. `ArchonGame` holds the views and `asProcessor` wraps them, because the unit tests cannot load a fake `IRepProcessor` (Scelight's `IResult` constants need its runtime); the processor's view is covered by the goldens. Without tracker events, a computer seat that is missing in the replay's player list is dropped (`anArchonTeamOfTheComputerIsOnePlayer`): S08 found five games where the A.I. is an archon team.

### E37-S03 Commands of every partner

**Files:** `queens/ReplayCommandStream.java`, `production/TerranProtossReplayAnalyzer.java`, `LarvaReplayAnalyzer.java` (Terran/Protoss players, Zerg research, leave loop); tests.

**Do:** a player has all its user ids. The command stream keeps one selection per person and hands each command on under the player's first user id, so the collectors of casts, warp-ins and research stay as they are. A team leaves when its last partner leaves (D-07).

**Done when:** a test with two users of one player finds the casts, warp-ins and research orders of both; a partner's selection does not change the other's; the chronos of the maintainer's last two games are on the nexuses.

**Done:** 2027-01-02. `ReplayCommandStream.ofPlayers` hands on every partner's commands under the first partner's id, with one selection per person. The chronos of the maintainer's last games are on the nexuses and equal a Python count.

### E37-S04 Replays Scelight fails on

**Files:** `archon/ArchonAwareParserEngine.java`, `archon/ArchonGame.java`, `ReflectiveScelightRepParserEngine.java`; tests.

**Do:** when Scelight returns no processor, take `parseReplay`; if it is an archon replay, build the view without a processor. A replay that is not archon, or cannot be parsed, fails as today.

**Done when:** all 558 archon games open; a broken file still says that it could not be parsed.

**Done:** 2027-01-02. All 558 open. `ReflectiveScelightRepParserEngine` now returns null when Scelight's constructor throws, as Scelight's own engine does.

### E37-S05 Multi page: the Archon choice

**Files:** `LarvaGameKindFilter.java`, `LarvaEligibility.java`, `LarvaEligibilityFilter.java`, `LarvaFilterSummary.java`, `LarvaAggregationGameRecord.java`, `LarvaAggregationPlayerRecord.java`, `LarvaAggregationRecordBuilder.java`, `LarvaTrackedPlayerSelector.java`, `LarvaHubPageComp.java`; tests.

**Do:**
- `ARCHON( "Archon" )` accepts games with exactly two tracker players of which at least one is a team; the others reject them with the reason *archon*. Under *Archon* any other game is excluded as *not archon*.
- A team's identity is the sorted account ids of its members, so names and lobby order do not matter.
- Only teams of a target race are tracked.
- The summary line names the archon count only when there is one, so today's texts do not change.

**Done when:** tests cover the four choices with solo and archon games, the same team under other names, another partner as another team, and a solo opponent who is not tracked.

**Done:** 2027-01-02. As described. The count of archon games stands in the summary line only if there are any.

### E37-S06 Fixtures, dump and golden

**Files:** `benchmark-data/archon-fixtures/` (seven corpus replays), `LarvaArchonDumpCli.java` (new), `build.xml` (`GOLDEN_ARCHON_RUN`, `TEST_GOLDEN_ARCHON`, `GOLDEN_ARCHON_REGENERATE`), `test/golden/epic37-archon.txt`, `knowhow/testing.md`.

**Do:** one line per tracker player: id, race, number of partners, matchup, end loop, and the counts of hatcheries, injects, casts by ability, warp-ins, trained units, research and supply blocks. No names (D-10).

**Done when:** `ant TEST_GOLDEN_ARCHON` passes, two of the fixtures are games Scelight fails on, and the cast counts equal a separate Python count of both partners' commands.

**Done:** 2027-01-02. Seven fixtures, 14 players, two of the games are ones Scelight fails on. The golden's chronos equal the Python count.

### E37-S07 Help, knowhow

**Files:** `help/larva-module-help.html`, `knowhow/replay-tracker-facts.md`, `.claude/docs/ARCHITECTURE_GUIDE.md` if it lists the layers.

**Do:** the help says what an archon team is on the page, that ranks compare it with solo players (D-06), and how the Archon choice counts teams. The knowhow file gets F-2 and F-4.

**Done when:** the texts are in, impersonal, and `ant TEST` passes.

**Done:** 2027-01-02. Help and the multi page's tip, `knowhow/replay-tracker-facts.md` and `knowhow/testing.md`. The architecture guide has no list of layers, so it did not change.

### E37-S08 Checks

**Do:**
- `ant TEST` and the ten golden targets; the nine older ones unchanged.
- All 558 archon games through the analysis: none fails, every Terran or Protoss team has its block, and names and races equal a separate Python reading.
- In Scelight: the maintainer's last two games, an archon Zerg, an archon Terran, a double archon and a game of 5.1's crash list, by eye; a multi analysis with *Archon*; a 1v1 page equal to 5.1, pixel for pixel.

**Done when:** all pass, and the results stand in the epic's §6.

**Done:** 2027-01-02. All pass; numbers in the epic's §6. The check in Scelight found the A.I. archon teams (S02).

### E37-S09 Release 5.2

**Files:** `release/release.properties`, `release/site/index-template.html`, `release/resources/Scelight-mod-x-manifest-template.xml`.

**Do:** the flow of `RELEASING.md`: `BUILD_RELEASE`; after the maintainer confirms, `PUBLISH_RELEASE` and a commit in the Pages clone; the maintainer pushes; `SMOKE_CHECK_RELEASE`; the "released" commit and the merge into `main`.

**Done when:** the smoke check is OK, and both files' Status say released.

**Done:** — (committed here and in the Pages clone 2027-01-02; push and smoke check are open)
