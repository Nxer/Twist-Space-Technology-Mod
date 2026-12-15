---
navigation:
  title: Industrial Alchemy Tower
  parent: /index.md
  position: 80
  icon: gregtech:gt.blockmachines:19064
item_ids:
  - gregtech:gt.blockmachines:19064
---

# Industrial Alchemy Tower

The Industrial Alchemy Tower runs crucible recipes in parallel using its owner's research. Several recipes can share an input item. Look up the desired output in NEI to find the circuit setting and essentia cost.

<GameScene width="400" height="240" interactive={true} allowLayerSlider={true} showGrid={false}>
  <ImportStructureLib controller="gregtech:gt.blockmachines:19064" />
</GameScene>

## First batch

Enable the `chisel` channel during automatic construction to convert the Chisel blocks listed in NEI into the variants required at each position.

Replace Magic Casings with an Input Bus, an Output Bus, an Energy Hatch and an Infusion Provider. Connect the provider to the ME network that stores your essentia. Put the input item in the Input Bus and set the Programmed Circuit as shown in NEI. **The tower can run without energized nodes.**

Base power is 7680 EU/t (IV) per parallel. Base processing time starts at 30 seconds. Each point of essentia required by the recipe adds 1 second, up to 60 seconds in total.

## Essentia Diffusion Cells and parallels

Use the same tier of Essentia Diffusion Cell throughout the platform above the controller. Base parallels equal the cell tier raised to the fifth power.

| Cell tier | Novice | Adept | Master | Grandmaster |
| --- | --- | --- | --- | --- |
| Base parallels | 1 | 32 | 243 | 1024 |

If the tower runs fewer recipes than expected, check the power supply, input items and essentia in the ME network. Different providers can supply different aspects. For each aspect, one provider must cover the whole batch.

To shorten each batch, install [energized nodes](nodes.md) at the base of the tower. The readings for Aer, Ignis, Perditio and Ordo determine how much faster the tower runs.

> [!TIP]
> A Thaumometric Essentia Cell in the controller removes the essentia cost. If a hero leaves you proof of their deeds, try that in the controller too...
