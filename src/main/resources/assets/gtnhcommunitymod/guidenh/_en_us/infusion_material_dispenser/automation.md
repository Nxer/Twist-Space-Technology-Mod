---
navigation:
  title: Automating infusion
  parent: index.md
  position: 10
  icon: gregtech:gt.blockmachines:19075
---

# Automating infusion

The [Infusion Material Dispenser](index.md) empties the Input Bus in one pass. Send **one set of ingredients** at a time, even for repeated crafts of the same item. By the time the bus is empty, the infusion has only just begun.

Want to design your own setup? Try solving the two puzzles in the Thaumonomicon first.

<details>
<summary>Wiring demonstration · Items and essentia in one pattern</summary>

Blue cables connect to the main network. Purple cables form a separately powered subnet. Two adjacent ME Interfaces pass ingredients between them. The Output Bus (ME) connects directly to the main network.

<GameScene width="400" height="250" interactive={true} allowLayerSlider={true} showGrid={false}>
  <ImportStructure src="gtnhcommunitymod:guidenh/assets/structures/infusion_altar.snbt" />
  <ImportStructure src="gtnhcommunitymod:guidenh/assets/structures/infusion_subnet.snbt" offsetZ={5} />
  <ImportPonder src="gtnhcommunitymod:guidenh/assets/ponder/infusion_subnet_en_us.json" />
</GameScene>

**One set of ingredients, two destinations**

1. Point the main interface at the subnet interface. Import the infusion recipe from NEI into a processing pattern. NEI puts the central item first. Encode a single infusion with the essentia directly in the pattern.
2. Put only ME Essentia Storage Cells in the subnet's ME Drive. Connect the Infusion Provider beside the altar to this subnet so the Runic Matrix can draw the essentia.
3. Place the subnet's ME Storage Bus against the front of an ordinary Input Bus to send the items to the dispenser.

For older patterns that send **Crystallized Essence**, add an Essentia Discretizer to the subnet. Leave enough space in the cells to keep crystals out of the Input Bus.

**Wait for the result before sending another set**

- On the main interface, enable **Blocking Mode** and disable **Smart Blocking Mode**. The latter lets the same pattern through repeatedly. If the network has a Pattern Optimization Matrix, disable **Allow pattern optimization** on this interface too.
- Leave the subnet interface's configuration slots empty. Install an **Advanced Blocking Card** and select **Loose Mode**, which blocks dispatch while any items or essentia remain in the subnet.
- Install a **Locking Card** in the main interface and set **Lock Crafting** to **Until crafting result is returned**. Even after the subnet empties, the interface waits for the pattern's outputs to enter the main network. Matching items from other sources count too.

If the altar returns the ingredients, the interface will keep waiting for the result. Pause dispatch, check the recipe and the owner's research, and clear any leftovers from the subnet. Switch Lock Crafting to "Never" and back to the previous setting before retrying.

</details>
