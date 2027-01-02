# Replay facts for drones and queens

What SC2 replays (as Scelight parses them) record and do not record about drones and queens. Checked event by event in Epic 19 ([prompts/epic19-drones-and-queen-injects.md](../prompts/epic19-drones-and-queen-injects.md)). Read this before you change drone counting or missed injects.

## Time

- Replays count in game loops. The in-game clock of LotV replays is loops / 22.4; Blizzard's game data counts Normal-speed seconds of 16 loops; Scelight shows loops / 16 × 26/36 (1.1 % high, game 7:51 is Scelight 7:56), or loops / 16 with its "use real time" setting off.
- The module computes in loops and shows the game clock through `LarvaGameClock` only; game-data durations are measured loop constants (larva 240, inject 641, queen 800, hatchery 1600). Rules, measured values and history: [time-management.md](time-management.md).

## Tags and coordinates

- Unit tag = `unitTagIndex << 18 | unitTagRecycle`. Command target tags and Scelight's selection tracker use the same value. As an `int` it can be negative; use `tag >>> 18` for the index.
- Tracker `x`/`y` (UnitBorn, UnitInit, UnitDied, UnitPositions) share one scale.
- Command target points: use `getX() / 4096.0` to compare with tracker x/y. `ITargetPoint.getXFloat()` is half that scale. Example: tumor `UnitInit` at (149, 76), command `getXFloat()` (74.75, 38.25).
- Target unit snapshot points (`ITargetUnit.getSnapshotPoint()`, map with `x`, `y`): same raw scale, divide by 4096.

## Drones

- The ground truth is `PlayerStats.workersActiveCount`, the value of Scelight's **Workers Active** chart (`PlayerStatsChartFactory`, `F_WORKERS_ACTIVE_COUNT`). It is sampled every 160 loops (10 game seconds, about 7 s real time). It drops when a drone starts a building and comes back on cancel, does not count drones in eggs, and is 0 after a player leaves.
- Drones from eggs: `UnitBorn Drone` (creator ability `LarvaTrain`). The 12 starting drones are `UnitBorn` at loop 0.
- Larva: every `UnitBorn Larva` names its hatchery as creator (`creatorUnitTagIndex`/`creatorUnitTagRecycle`), and `creatorAbilityName` is empty, natural and inject larva alike (checked on 16 replays, builds 72282 to 95841). Assign larva by the creator; a spatial guess splits inject pops between a main and a nearby macro hatchery (E19-S02).
- Drone becomes a building: the building gets `UnitInit`; the drone gets no event then. Its `UnitDied` (no killer) comes one loop after the building's `UnitDone`, often 20+ s later.
- Cancelled building (extractor trick): the building's `UnitDied` has the own player as killer; the drone comes back without any event.
- `UnitDied` has **no** `unitTypeName`. `UnitTypeChange` has **no** player id. A hand-built drone tally from these events misses deaths and credits morphs to "Unknown player" (the bug Epic 19 removed). Do not rebuild one.

## Queens

- Queens: `UnitBorn Queen` (position = next to the producing hatchery), `UnitDied` with position. Burrow is a `UnitTypeChange` to `QueenBurrowed`.
- **No positions while walking.** Tracker events give a queen's position only at birth, death and in `UnitPositions`.
- `UnitPositions` (every 15 s, damaged units only): `firstUnitIndex`, then `items` as triples (index delta, x, y). The first delta is added to `firstUnitIndex`, each later one to the previous index. Match the index with `tag >>> 18` of a living queen.
- Queen creep tumor: `UnitInit CreepTumorQueen` with position, always present. It has no creator tag. The queen stood there and spent 25 energy.
- Tumor command: ability id contains `CreepTumorQueen` (Scelight: abil `Queen`, cmd `CreepTumorQueen`). `CreepTumorBurrowed/CreepTumor` is a tumor spreading itself; `Hatchery/Queen` is training a queen. About two thirds of tumors match a command within 1.5 cells and 60 s.
- Inject: no tracker event on the hatchery side. The module infers it from 3 larva born within 8 loops (`InferredInjectDetector`). Queued injects make back-to-back windows; each window is one inject and 25 energy.
- With the module's own selection tracking, 40 of 42 inferred injects of the scenario replay have a Spawn Larva command with queens selected (Scelight's tracker: 15 of 42), and at least half of the injects have one for 101 of 104 players of the check corpus and 185 of 216 of the maintainer's games.
- Transfusion: only the command (`Transfusion`, 50 energy, target unit with snapshot point). A command may not be cast.

## Selections and commands (E19-S11)

Scelight's `SelectionTracker` (app 6.5.4, 2020) loses most queen selections in current replays. The module keeps its own (`queens/SelectionModel`, `queens/ReplayCommandStream`):

- **Control group updates:** 0 set, 1 append, 2 recall, 3 clear, 4 set and steal, 5 append and steal. Scelight handles only 0 to 2. Steal (the unit leaves every other group) is how many players bind hotkeys now, so their queen hotkey stayed empty. After a steal the client recalls the other groups and restores the selection with a delta; those pairs change nothing.
- **Order:** a selection is sorted by unit tag (unsigned). Removals are by index into that order. Scelight appends added units at the end, so its later removals hit the wrong units. A morphing unit (larva to egg) is removed and added back under the same tag: that is the check for the order (98 % consistent with tag order, 33 % with Scelight's).
- **Remove masks** longer than 8 bits are stored in another layout than Scelight's `getBit` assumes; see `SelectionMaskDecoding` (fits 9 to 16 bits; index n-1 is always set because masks are cut after the last removed index).
- **Deaths:** a dead unit leaves control groups without a delta; the active selection gets an explicit delta.
- **Repeated commands:** current replays send the same ability on a new target as `CmdUpdateTargetUnit` / `CmdUpdateTargetPoint` (with a `CommandManagerState`), reusing the ability and flags of the user's last `Cmd`. Shift-injecting four hatcheries is one `Cmd` and three updates. Spawn Larva is `abilLink` 113; a right click has no ability (flags `0x108` = user + smart click, `0x2` = queued).
- **Decoding stops:** Scelight stops decoding some replays partway (one ZvT pro game: all players' game events end at 11:05 of 20:15; only a `GameUserLeave` follows). After the last command, selection, control group or camera event, missing orders prove nothing.
- Commands with several casters selected: one queen casts each spell; a move applies to all selected queens.

## Energy (game data)

- 25 at birth, cap 200, regeneration 0.5625 per game second = 0.03515625 per loop (0.7875 per real second at Faster). 25 energy take 712 loops, about 31.7 s real time. Game speed does not matter in loops.
- Inject, tumor: 25. Transfusion: 50.
- One inject lasts 641 loops, about 28.6 s (before 2026-11-26 the module used 29 × 16 × 36 / 26 = 642 loops). Since a queen needs 31.7 s for the next 25 energy, counting one missed inject per 29 s of red can exceed a player's energy budget by up to 11 % over long red stretches.

## Larva (Epic 22)

Checked on the benchmark corpus (1,988 Zerg player-games, 390,375 eggs) in [prompts/epic22-larva-rhythm.md](../prompts/epic22-larva-rhythm.md); code in `rhythm/LarvaLifeCollector`.

- **Birth:** `UnitBorn` of `Larva`, owner in `controlPlayerId`, the hatchery as creator. The three starting larva are born at loop 0.
- **Spend:** `UnitTypeChange Larva→Egg` keeps the tag, so each larva's wait (egg start − birth) is exact. Every egg start in the corpus had a larva birth before it, and no larva ended any other way than egg, `UnitDied` (killed, or with its hatchery) or the replay end.
- **Hatch:** `UnitBorn` with the egg tag as creator and `creatorAbilityName = LarvaTrain`; a zergling egg gives two such births. The egg tag then becomes `Larva` again (`UnitTypeChange Egg→Larva`) without a new `UnitBorn`: it is not a new larva.
- **Every larva counts:** the rhythm uses the player's own larva lives, not the hatchery assignment heuristic of `LarvaReplayAnalyzer` (which keeps only the larva it could assign to a hatchery).

## Supply (Epic 21)

Checked on the benchmark corpus (1,625 replays, 2,146 Zerg player-games) in [prompts/epic21-supply-blocks.md](../prompts/epic21-supply-blocks.md); code in `supply/`.

- **Samples.** `PlayerStats.foodUsed` includes units in eggs and in production; `foodMade` is **not capped at 200** (up to 230 seen), the cap that counts is `min(foodMade, 200)`. Both fixed point (/4096). A sample at loop L comes **before** the unit events of loop L.
- **Egg start:** `UnitTypeChange Larva→Egg`, same tag, at the loop the egg's supply is taken. **Hatch:** `UnitBorn` with `creatorAbilityName = LarvaTrain` and the egg's tag as creator tag; at the same loop the egg tag gets `UnitTypeChange Egg→Larva`. An overlord hatches exactly **400 loops** after its egg starts (34,682 of 34,682).
- **Killed egg:** `UnitDied` of the egg tag; the tracker does not say what it would have become. The `Larva/<unit>` command of the same player 0–8 loops before the egg start, whose selection holds that larva, does (`supply/OverlordEggCommands`: 99.1% precision, 92.7% recall for overlord eggs). One command can start several eggs over 0–3 loops.
- **Cap from events:** first sample's `foodMade`, +8 per overlord `UnitBorn` (overseers, cocoons and transports keep it), + one town hall's supply per hatchery `UnitDone` (unfinished ones give nothing), minus both on `UnitDied`. Equals `foodMade` on 99.986% of 197,931 samples (`supply/SupplyCapLedger`).
- **Patch 5.0.16** (the `queensMoved` fixture, July 2026): 8 starting workers from its first base build, **97364** (seen in SpawningTool replays, Epic 24; the fixtures are 97425), Zerg 8/12, Terran 8/13, a hatchery gives **4** supply. The ledger takes the town hall value from the first sample (`first foodMade − 8`).
- **Patch 5.0.17** (live 7 October 2026, base builds 98310 and 98745): **12** starting workers again, first cap Zerg 14, Terran 15, a hatchery gives 6 supply. 8-worker ladder games exist only on 97364 to 97563 (22 June to 7 October 2026); custom games on 97563 can start with 12, so read the starting workers from the first `PlayerStats` sample instead of the build. Train times as 5.0.15 except the reaper, 716 loops (was 719; measured on 98745).
- **Losses:** `UnitDied` has the killer's player id and the death point (tracker scale), so the side of the map is decidable; the unit type comes from a tag → type map.
- **The game's end for a player** (epic 23, F-22): the game writes a last `PlayerStats` sample, off the 160-loop grid, when the game ends for that player: at the player's own leave, at a defeat, or at the **opponent's leave**. After the opponent's leave the winner sits on the victory screen, where units keep training and a player may play on alone for minutes; no more samples come. A player wiped out gets 0/0 samples. On 1,077 T/P player-games: 749 at the own leave, 315 at the opponent's leave, 8 defeats, 5 wiped out. So the end of a player's game is the earlier of the leave and the last sample with supply (`TerranProtossReplayAnalyzer.endLoopOf`); unit events after it are no evidence of a decoding stop.

## Army, economy, technology and friendly fire values (Epic 36)

`PlayerStats` splits its *used*, *lost* and *killed* values into army, economy and technology. Checked on 750 replays (builds 55505 to 98745), window by window; script and method in [epic36-army-losses-spike](epic36-army-losses-spike/README.md).

- **Army:** every fighting unit, queens, overseers (150/50, the overlord included), observers, medivacs, warp prisms, high templar; carriers with their interceptors. The standing army (`...UsedCurrentArmy`) holds the same units.
- **Economy:** workers, overlords and overlord transports, pylons, depots, gas buildings, town halls.
- **Technology:** production and tech buildings, add-ons **and static defense** (spines, spores, cannons, turrets, bunkers, shield batteries).
- **Nothing:** MULEs, hallucinations, changelings, broodlings, locusts, auto-turrets, creep tumors, templar merging into an archon, and the units left when a player leaves.
- **Friendly fire is separate:** a detonated baneling adds 50/25 to `...FriendlyFireArmy` and nothing to `...LostArmy`; so do marines under the player's own tanks. Scelight's API has no getter for it, only the raw `stats` struct holds it.
- **The lost values can fall and even be negative** (lowest seen: −350 minerals, −375 gas): a cancelled warp-in is refunded through them and added to friendly fire. Lost plus friendly fire never falls.

## Terran and Protoss (Epic 23)

Checked on 1,079 T/P player-games of TvZ and PvZ (builds 60321 to 95841) in [prompts/epic23-terran-protoss.md](../prompts/epic23-terran-protoss.md) F-10 to F-16; probe and method in [epic23-tp-spike/](epic23-tp-spike/README.md).

- **Trained units:** `UnitBorn` names the structure (`creatorUnitTagIndex`/`Recycle`) and a train ability (`BarracksTrain`, `FactoryTrain`, `StarportTrain`, `CommandCenterTrain` also on orbitals and fortresses, `NexusTrain`, `GatewayTrain`, `RoboticsFacilityTrain`, `StargateTrain`). Births of one unit from one building come the balance-data time **minus one loop** apart (SCV 271, marine 399).
- **Not production:** `CalldownMULE`, `CarrierHangar`, `AdeptPhaseShift`, `PurificationNovaTargeted`, hallucinations, changelings, 16 beacons per player at loop 0.
- **Warp-ins:** `UnitInit` (no creator) in the same loop as the `WarpGate` train command; `UnitDone` 80–95 loops later in a nexus or warp gate power field, about 256 loops elsewhere.
- **Morphs** change type at their **end**: orbital 559 loops after `UpgradeToOrbital`, fortress 799. Gateways become warp gates by themselves about 160 loops after Warp Gate research (`Upgrade` event), with no command.
- **Add-ons** change type 1 loop after the building lifts (`BarracksReactor → Reactor`) and 0 or 1 loop after it lands (`Reactor → BarracksReactor`), never in the lift's loop. Lift and land are `X ↔ XFlying` type changes of the building.
- **MULE:** `UnitBorn` with the orbital as creator and `CalldownMULE`: the caster is exact. Scans and supply drops leave no tracker trace; a supply drop shows as +8 `foodMade` about 60 loops after the command.
- **Ability names shift:** Scelight names commands from older balance data. On 5.0.14+ chrono is decoded as `NexusMassRecall` and recall has no name; decode Protoss nexus spells by raw `abilLink` per build (table in the epic, F-13). Terran townhall names are stable.
- **Chrono:** +50% for 448 loops (20 s game clock) from the command; probes 181 loops apart under it.
- **Energy:** an orbital has 50 when its morph ends, a nexus 50 at `UnitDone`, the starting nexus 50 at loop 0.
- **Supply:** cap = first `foodMade` + 8 per depot or pylon `UnitDone` + 15 per townhall `UnitDone` + 8 per supply drop cast, minus on death (99.1% of samples). Depot 480 loops, pylon 400.
- **Workers:** MULEs are not in `workersActiveCount`.

- **Nexus spell ids move with patches (2026-12-17).** The module reads Protoss townhall spells by raw `abilLink` per base-build range (`energy/NexusAbilityIds`). 5.0.16 (97364) moved them up by one: chrono 724, recall 725, Energy Recharge 733 (5.0.14–5.0.15: 723, 724, 732). Without a range for a new build, chrono boosts read as recalls. Measure every new patch with `LarvaProductionDumpCli --replays` (`#cast` rows, `unknownSpellIds`). Terran spells are read by name and were unchanged on 97364.

## Archon mode (Epic 37)

Measured on 558 different archon games (builds 51702 to 98745) in [prompts/epic37-archon-mode.md](../prompts/epic37-archon-mode.md) F-1 to F-5.

- **One tracker player, several users.** The tracker's `PlayerSetup` events (loop 0) name the users: one event per user with `playerId`, `userId` and `slotId`, the index into the lobby slots. Partners have the same `playerId`. Tracker events never say which partner; game events (commands, selections, control groups, leaves) are per user.
- **Player ids do not follow the lobby order** in 63 of the 558 games. Scelight's `getUsersByPlayerId()` assumes that they do and that every person is a player, so in archon games it names the wrong player or none.
- **Lobby:** a partner's `tandemLeaderId` is the leader's **user id**; the leader has none. `replay.details` has one entry per person, matched by `workingSetSlotId`.
- **The A.I. can be an archon team too** (5 of the 558): two computer slots, the second with a leader id that is no user. `replay.details` has only the first. Without tracker events (Scelight's cached replays) that is the only way to see that they are one player.
- **MMR:** `scaledRating` is the team's and equal for all partners in ladder games, absent in custom games.
- **Scelight fails on 97 of the 558:** its `RepProcessor` throws (`trackPlayerLeave`, `completeWinnerDetection`), and `getRepProc` returns null. `IRepParserEngine.parseReplay` reads all of them.
- **In the module** only `archon/ArchonAwareParserEngine` knows about this: it hands the analysis one `IUser` and one `IPlayer` per tracker player. Code that matches commands to a player must take **all** its user ids (`ReplayCommandStream.ofPlayers`), and keep one selection per user. The command-line dump tools behind the bands read Scelight's engine directly, so archon games do not enter the corpus through them.
