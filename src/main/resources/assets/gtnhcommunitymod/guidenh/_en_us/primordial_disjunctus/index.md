---
navigation:
  title: Primordial Disjunctus
  parent: /index.md
  position: 75
  icon: gregtech:gt.blockmachines:19070
item_ids:
  - gregtech:gt.blockmachines:19070
---

# Primordial Disjunctus

The Primordial Disjunctus runs on EU alone. Each batch separates the aura into equal amounts of Aer, Terra, Ignis, Aqua, Ordo and Perditio.

<GameScene width="400" height="240" interactive={true} allowLayerSlider={true} showGrid={false}>
  <ImportStructureLib controller="gregtech:gt.blockmachines:19070" />
</GameScene>

## First batch

- Replace Magic Casings with standard Energy Hatches and Essentia Output Hatches. To send essentia straight to ME storage, connect an Essentia Output Hatch (ME) to your network.
- Arrange the Muffler Hatches in a cross on the upper platform. Face them up and leave the outlets clear. Place one Essentia Diffusion Cell between each pair of arms.
- Install the Essentia Providers on both sides at the top. They need no ME connection or essentia input.

Base power is 1920 EU/t (EV) for the entire machine, regardless of parallels. With default settings, four Novice cells and only 1 A of EV power produce 64 of each primal every 20 seconds.

> [!WARNING]
> **Any essentia the hatches cannot accept is lost.** In this setup each batch contains 384 units. A standard Essentia Output Hatch holds 256 units across all aspects. If using standard hatches, start with at least two empty ones and drain them before the next batch finishes.

## Diffusion cells and parallels

You can mix cell tiers. Add the parallels from all four cells together. Before overclocking and vis bonuses, each parallel yields 16 of each primal per batch.

| Cell tier | Novice | Adept | Master | Grandmaster |
| --- | --- | --- | --- | --- |
| Parallels per cell | 1 | 2 | 4 | 8 |
| Parallels (4 matching cells) | 4 | 8 | 16 | 32 |
| Yield per primal (matching cells) | 64 | 128 | 256 | 512 |

For example, one cell of each tier gives 1 + 2 + 4 + 8 = 15 parallels and 240 of each primal per batch.

## Overclocking and output

Each overclock quadruples power use and halves the duration. The machine rounds the result down to whole ticks, with a minimum of 1 tick. Below 20 ticks, it delivers essentia once per second. Multiply each primal's batch yield by 20, divide by the duration in ticks and round down.

At 1 A of UMV total input power, the machine delivers 20 batches per second. More power gives no further increase. To raise the yield or stop Flux Gas emissions, [supply vis to the controller](vis.md).
