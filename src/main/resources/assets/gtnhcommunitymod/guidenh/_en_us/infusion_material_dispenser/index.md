---
navigation:
  title: Infusion Material Dispenser
  parent: /index.md
  position: 65
  icon: gregtech:gt.blockmachines:19075
item_ids:
  - gregtech:gt.blockmachines:19075
---

# Infusion Material Dispenser

The dispenser operates a Thaumcraft infusion altar using **the machine owner's research**. The **Runic Matrix** still performs the infusion, so keep the altar stable and supply essentia as you would for a manual infusion.

## Altar and pedestals

Place the controller directly on top of an active Runic Matrix. The four Magic Casings in the blueprint sit four blocks north, south, east and west of the central pedestal, at the same height. Replace one with an Input Bus and another with an Output Bus.

The dispenser scans 12 blocks in either direction along both the X and Z axes, from 5 blocks below the matrix to 10 above it. Outside the central column, it uses only the lowest Arcane Pedestal in each column. **Each item needs its own pedestal**, even if several items are identical.

<details>
<summary>First infusion · Making an Essentia Discretizer</summary>

<GameScene width="400" height="250" interactive={true} allowLayerSlider={true} showGrid={false}>
  <ImportStructure src="gtnhcommunitymod:guidenh/assets/structures/infusion_altar.snbt" />
  <ImportPonder src="gtnhcommunitymod:guidenh/assets/ponder/infusion_altar_en_us.json" />
</GameScene>

1. Check that the machine owner has researched the Essentia Discretizer. Supply the altar with 32 points each of Machina, Humanus, Praecantatio and Spiritus.
2. Turn off the dispenser and clear all pedestals. Place an **ME Dual Interface** in the first slot of a single ordinary Input Bus, followed by a Zombie Brain, an Alchemical Construct and an IV circuit.
3. Turn on the dispenser. The interface goes on the central pedestal and the other three items go on separate outer pedestals. Collect the Essentia Discretizer from the Output Bus once the infusion finishes.

Connect the Output Bus (ME) shown here to the main network. Use an ordinary Output Bus for manual collection.

</details>

## Why did my ingredients come back?

If the whole set comes back through the Output Bus, check the central item and the recipe, then check the owner's research. The dispenser checks research at the start of each infusion. After adding or removing pedestals, right-click the controller with a screwdriver to rescan them.

Ready to put your ME network to work? Try [automating infusion](automation.md).
