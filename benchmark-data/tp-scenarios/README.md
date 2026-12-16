# Terran and Protoss scenario replays (epic 23, S03)

Two replays played against the AI, each with a written ground truth. S13 checks every number the module reads from them against what was noted here (epic 23, 3.13). The format follows `benchmark-data/queens-scenarios/ground-truth.txt`.

## Setup

- **Game:** 1v1 against the AI on any ladder map, at Faster speed. Very Easy is enough, except for step P8, where the AI has to kill a pylon (Medium or harder).
- **Race:** the Terran replay as Terran, the Protoss replay as Protoss. The AI's race does not matter; Zerg keeps the games close to TvZ and PvZ.
- **Times:** note them from the in-game clock (the game clock the module shows, 22.4 loops a second). "About" is fine where a step says so. Where it asks for a second, pause the game (F10 → Pause, or the replay afterwards) and read the clock.
- **Files:** save the replays as `terran-scenarios.SC2Replay` and `protoss-scenarios.SC2Replay` in this folder. Put the notes in `ground-truth.txt` here, one section per replay.

## ground-truth.txt

```
file benchmark-data/tp-scenarios/terran-scenarios.SC2Replay
3:05 barracks 1 lifts off its reactor
3:12 factory lands on that reactor
...
file benchmark-data/tp-scenarios/protoss-scenarios.SC2Replay
2:40 chrono on the main nexus (from the main nexus)
...
```

A `file` line starts each replay's section. Then one line per noted action: the game time, then what happened and to which building or target. Add a line for anything that went differently from the plan, for example "4:10 the MULE went to the natural, not the main". Lines starting with `#` are comments.

## Terran: `terran-scenarios.SC2Replay`

Build a normal opening up to three command centers, two barracks, one factory and enough depots. Then play the steps in this order. Each step names what the module checks.

**T1. Add-on swap.** Barracks 1 builds a reactor. When the reactor is done, lift barracks 1 and land the factory on the reactor; land barracks 1 elsewhere.
Note: the reactor finishing, the barracks lifting off, the factory landing.
Checks: add-on pairing follows the landing (F-12); the lifted barracks is "flying", not idle.

**T2. Reactor killed under a living barracks.** Barracks 2 builds a reactor. Once it is done, attack the reactor with your own units (Attack, then click the reactor) until it dies; the barracks stays.
Note: the reactor's death.
Checks: the barracks loses its second slot at the death.

**T3. Barracks killed with its tech lab.** Build a third barracks with a tech lab and kill the barracks with your own units.
Note: the barracks' death and whether the tech lab died with it or stayed (it should die).
Checks: the add-on's life ends with its building.

**T4. Morphs.** Morph CC 2 into an orbital command and CC 3 into a planetary fortress.
Note: the start and the finish of each morph.
Checks: busy-other during the morph; worker production off while morphing.

**T5. Lifted orbital.** Lift the orbital from T4, fly it a short way and land it again.
Note: the lift-off and the landing.
Checks: not available while flying; energy keeps counting.

**T6. MULE with three orbitals selected.** Turn the main CC into an orbital too, so there are three orbitals. Let them build energy. Write down each orbital's energy (select it, read the bar), then select all three at once and:
- call down a MULE on the main's minerals;
- a few seconds later, call down a MULE on the third's minerals (the planetary's base works if there is no third orbital base).
Note: the energy of each orbital before, the time of each MULE, the mineral line, and which orbital's energy dropped by 50 for each.
Checks: the caster rule (OQ-9): the module names the orbital that paid.

**T7. Scan.** With one orbital selected, scan the AI's main.
Note: the time and the orbital.
Checks: scans have no tracker trace; the cast comes from the command (F-13).

**T8. Supply drop that ends a block.** Get supply blocked on purpose: train units until the supply counter is full and the next unit is refused. Wait about 10 seconds, then call down a supply drop (Extra Supplies) on a finished depot.
Note: the second the block began (the last unit that fit), the second of the cast, and the second the supply counter went up by 8. Raise and lower that depot once afterwards.
Checks: the supply rail's block and its end (S11); the 60 loops (2.7 s) between cast and landing; the drop judged by its cast (reactive, cast inside the block) and noted as a macro error; its red-orange tick on the orbital's energy lane; a lowered depot still gives 8.

**T9. Queued units at the cap.** With 3 supply free, queue 5 marines in one barracks (no reactor) at once.
Note: what the supply counter shows right after queuing, and when it changes while the marines train.
Checks: that queued units take supply when they start, not when queued (the S11 rule).

**T10. Depot killed with a supply drop on it.** Kill the depot from T8 with your own units.
Note: the death and the supply counter's drop (16 if the drop went with it).
Checks: the ledger takes the drop with its depot (S11).

## Protoss: `protoss-scenarios.SC2Replay`

Build two nexuses, three gateways, a cybernetics core and Warp Gate research, and enough pylons.

**P1. Chrono on four targets.** Chrono boost:
- the main nexus while it trains a probe;
- gateway 1 while it trains a zealot;
- gateway 2 while it is idle (nothing queued);
- after Warp Gate is done and gateway 3 has become a warp gate: that warp gate, right after a warp-in.
Note: the time of each chrono, its target, and which nexus cast it.
Checks: chrono windows (448 loops), boosted intervals, the "idle" chrono in P2's efficiency, the warp gate cooldown under chrono.

**P2. Gateway → warp gate transform.** When Warp Gate finishes, note when each gateway turns into a warp gate (the icon changes) without any command. Turn one back into a gateway by hand, then into a warp gate again.
Note: each change and whether it was by hand.
Checks: the automatic transform about 160 loops after the research (F-11); busy-other during it.

**P3. Warp-ins with four warp gates selected.** With four warp gates in one selection, warp in four zealots one after the other near a pylon.
Note: the time of each warp-in, and the time the four gates are ready again.
Checks: which gate each warp-in is put on (the warp gate model, S09); cooldowns per gate.

**P4. A warp-in killed while warping.** Warp in a unit next to an enemy unit or a cannon of the AI's (or attack it with your own units while it warps) so that it dies before it finishes.
Note: the warp-in and its death.
Checks: a killed warp-in frees its gate (F-20).

**P5. Recall.** Move a group of units away from home and use Strategic Recall from a nexus.
Note: the time and the nexus.
Checks: the cast is counted on the right nexus (Recall has no Scelight ability constant, F-13).

**P6. Supply block ended by a pylon.** Get supply blocked on purpose and stay blocked for about 10 seconds, then place a pylon.
Note: the second the block began, the pylon's placement and its finish.
Checks: the rail's block, the red (reactive) pylon line, the 400-loop pylon build time.

**P7. A pylon cancelled while building.** Place a pylon and cancel it before it finishes.
Note: placement and cancel.
Checks: a cancelled pylon is no loss and no attempt (S11).

**P8. A far pylon lost.** Place a pylon near the AI's base and let the AI kill it, ideally while near the supply cap.
Note: the placement, the death, and whether a supply block followed.
Checks: an orange block (provider lost far from home) if the loss mattered; the cause window of 400 loops.

## The PvZ fixtures (`benchmark-data/tp-fixtures/`)

S13's golden also needs two PvZ games: one ZvP ladder game of the maintainer's own (no other ladder player's replay is committed) and one public PvZ tournament replay from the elite corpus, which the S13 agent proposes.
