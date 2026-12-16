---
navigation:
  title: Skypiercer Tower
  parent: /index.md
  position: 70
  icon: gregtech:gt.blockmachines:19071
item_ids:
  - gregtech:gt.blockmachines:19071
---

# Skypiercer Tower

The Skypiercer Tower combines essentia into compound aspects. Look up a tower recipe in NEI to see the two immediate components of an aspect.

<GameScene width="400" height="240" interactive={true} allowLayerSlider={true} showGrid={false}>
  <ImportStructureLib controller="gregtech:gt.blockmachines:19071" />
</GameScene>

## First batch

The tower can run without rings. During automatic construction, enable the `chisel` channel to convert the Chisel blocks listed in NEI into the required variants.

1. Replace Chemically Inert Machine Casings with a standard Energy Hatch, an Infusion Provider and an Essentia Output Hatch. Base power is 1920 EU/t (EV) for the whole tower, regardless of parallels.
2. Connect the Infusion Provider to an ME network holding Aer and Ignis. A [Primordial Disjunctus](../primordial_disjunctus/index.md) can supply the primals.
3. Switch to **Passive Mode**. Open **Aspect Selection** on the left of the controller GUI and select only Lux.

Without rings or overclocks, the tower consumes 1 Aer and 1 Ignis every 2 seconds and sends 1 Lux to the Essentia Output Hatch.

## Choosing a mode

| Mode | Use | Input |
| --- | --- | --- |
| Passive Mode | Continuous production of selected aspects | Primals from an Infusion Provider |
| Crystal Essence Mode | Crafting with item patterns | Two kinds of Crystallized Essence from Input Buses |
| Essentia Mode | Direct synthesis with perfect overclocking | Two aspects from a single Infusion Provider |

Only Passive Mode uses **Aspect Selection**. The other two modes find their own pairs, so [keep ingredients for different recipes separate](automation.md).

Add [rings](rings.md) to increase parallels in all three modes.
