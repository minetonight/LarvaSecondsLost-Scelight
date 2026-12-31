# Epic 34 — One tooltip look on the replay and multi pages

| | |
|---|---|
| **Branch** | `epic34-tooltips` (from `main` at dead0fa, 5.0) |
| **Asked** | 2026-12-31, the maintainer: "tooltips in mutli-page must also be show above the cursor and be in the dark theme. tooltips are inconsistent in replay and multi pages. improve. make a story file about that." and "landing page: that replay between raynor and mana is not great, and must not be compared with diamond. use serral vs clem game for that screenshot with mostly green for pro. on white theme. make 5.0.1 when ready" |
| **Release** | **5.0.1** (maintainer), published only after the maintainer pushes |
| **Stories** | [epic34-stories.md](epic34-stories.md) |
| **Status** | Done 2026-12-31: 5.0.1 released (pushed, smoke check OK); results in the stories §3 |

Written for the agents that implement the epic and for the maintainer who reviews it.

## 1. Goal

Since 4.0 the replay page's timeline has its own tooltip: in the dark theme it is dark (`LarvaPalette.tooltipBackground`), it follows the
font size (Epic 31) and it opens above what it describes, so the cursor does not hide its first lines (maintainer, 2026-12-16). Every
other tooltip of the Larva pages is Swing's plain one: light yellow in the dark theme, Scelight's font size, below the cursor. On the
multi page that is every tooltip (the ranks in its tables, Epic 27). On the replay page it is the header line and the league label and
boxes (Epic 27, S15 and S18).

From 5.0.1 every tooltip on the replay and multi pages looks and opens like the timeline's.

## 2. Decisions

| # | Decision | Why |
|---|---|---|
| D-01 | One tooltip for the Larva pages, `LarvaToolTips`: in the dark theme its background, text and border come from the palette (`OwnBackgroundToolTip`, Nimbus ignores `setBackground`); in the light theme it is Scelight's own; its font follows the page's font size. | "tooltips are inconsistent in replay and multi pages". |
| D-02 | Every tooltip opens above the area it describes (a table cell, a timeline hotspot, a label, a box), 4 px over its top, at the x where the mouse entered; it keeps that x while its text stays the same. Near the screen's top it opens below, as Swing does. | "must also be show above the cursor"; the timeline's rule since 2026-12-16. |
| D-03 | Covered: the multi page's tables; on the replay page the timeline (unchanged), the header line, and the league label and both boxes (the boxes showed no tooltip before, only the gap between them did). | All tooltips of the two pages. The hub keeps Swing's (it is not part of the request). |
| D-04 | The texts are unchanged. | Only the look and the place were asked. |
| D-05 | Landing page: the Zerg screenshot becomes a Serral vs Clem game, light theme, ranked at **pro** (the page's league box), Serral mostly green. | "must not be compared with diamond. use serral vs clem … mostly green for pro. on white theme." |
| D-06 | Release 5.0.1. | The request. |
