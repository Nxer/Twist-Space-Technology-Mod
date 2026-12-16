---
navigation:
  title: Industrial Magic Matrix
  parent: /index.md
  position: 85
  icon: gregtech:gt.blockmachines:19047
item_ids:
  - gregtech:gt.blockmachines:19047
---

# Industrial Magic Matrix

The Industrial Magic Matrix runs infusions in parallel using its owner's research. Check NEI for supported recipes and their essentia costs.

<GameScene width="400" height="240" interactive={true} allowLayerSlider={true} showGrid={false}>
  <ImportStructureLib controller="gregtech:gt.blockmachines:19047" />
</GameScene>

## First infusion

Replace Magic Casings with an Input Bus, an Output Bus, an Energy Hatch and an Infusion Provider. Connect the provider to an ME network that stores essentia. Send both the central item and the pedestal items to the Input Bus. **You can start without energized nodes.**

## Essentia Diffusion Cells and parallels

Use the same tier of Essentia Diffusion Cell throughout the matrix. Upgrade the full set to raise the base parallel limit.

| Cell tier | Novice | Adept | Master | Grandmaster |
| --- | --- | --- | --- | --- |
| Base parallels | 32 | 64 | 128 | 256 |

If the matrix runs fewer recipes than expected, check the power supply and the parallel limit in the Power Control Panel, then check essentia. Different providers can supply different aspects. For each aspect, one provider must cover the whole batch.

For example, an infusion needs 10 Ignis. One provider has access to 80 Ignis and another to 50. With all other requirements met, the matrix can run **8 infusions** in this batch.

To speed up each infusion, install [energized nodes](nodes.md) between the Advanced Node Stabilizers and Node Transducers around the matrix.

> [!TIP]
> A Thaumometric Essentia Cell in the controller removes the essentia cost. Still, if it happens to be a hero's proof, something rather incredible might happen...
