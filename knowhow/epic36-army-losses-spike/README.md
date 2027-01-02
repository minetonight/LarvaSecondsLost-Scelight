# Epic 36 spike: army losses

Measurements behind [prompts/epic36-army-losses.md](../../prompts/epic36-army-losses.md) §3 (2027-01-02). Not part of the build.

`army_losses.py.txt` prints three tables: `units` (which "lost" field each dead unit goes to), `steps` (how a set of shade limits fills up) and `wins` (the Zerg's lost army minus the opponent's, won and lost games). The tables use 750 replays of the corpus; `steps` and `wins` also use 900 of the maintainer's games.

```bash
python3 -I knowhow/epic36-army-losses-spike/army_losses.py.txt "$PWD" units
python3 -I knowhow/epic36-army-losses-spike/army_losses.py.txt "$PWD" steps wins
```

Each takes under half a minute. It reads the tracker events with `parser-research/s2protocol` and the `.venv`'s `mpyq`, not with Scelight, so it may run while Scelight is open. The replays are picked with a fixed seed from folders that still grow, so later runs give slightly different numbers.
