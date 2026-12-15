---
navigation:
  title: Inputs and automation
  parent: index.md
  position: 10
  icon: gregtech:gt.blockmachines:19071
---

# Inputs and automation

The [Skypiercer Tower](index.md) can build an aspect from primals or perform just the final step. For example, Praecantatio is made from Vacuos and Potentia.

## Passive Mode

Select Praecantatio in **Aspect Selection**. The tower works back to the primals and performs all three steps.

- Aer and Perditio make Vacuos.
- Ordo and Ignis make Potentia.
- Vacuos and Potentia make Praecantatio.

The Infusion Provider supplies 1 each of Aer, Perditio, Ordo and Ignis. The tower starts from primals even if you have Vacuos and Potentia in storage. **Parallels multiply the output only.** The entire batch still costs one set of ingredients.

You can select several targets. The tower charges one set of ingredients per target, adds up the time for all steps and delivers everything to the Essentia Output Hatch together. If any primal runs short, the whole batch waits.

## Crystal Essence Mode

Feed Crystallized Essence of Vacuos and Potentia into an Input Bus. Collect crystallized Praecantatio from an Output Bus. Each result costs one crystal of each input. The tower takes the first compatible pair of stacks and limits parallels to the size of the smaller stack.

Enable blocking mode on the ME Interface so the next pattern waits until the previous inputs are gone. The tower pairs crystals across all Input Buses, ignoring both bus colors and Input Separation.

## Essentia Mode

Essentia Mode requires **exactly one Infusion Provider**. The tower picks the first compatible pair from all essentia visible to the provider. For 1 Praecantatio, give it access to just 1 Vacuos and 1 Potentia.

### Keeping recipes separate with a subnet

The scene shows the wiring at the base of the tower. Blue cables lead to the main network, purple cables to a separately powered subnet. Place the two ME Interfaces side by side with the main interface pointing into the subnet interface.

<GameScene width="400" height="240" interactive={true} allowLayerSlider={true} showGrid={false}>
  <ImportStructure src="gtnhcommunitymod:guidenh/assets/structures/skypiercer_subnet.snbt" />
  <ImportPonder src="gtnhcommunitymod:guidenh/assets/ponder/skypiercer_subnet_en_us.json" />
</GameScene>

1. **Send the ingredients.** Put the pattern in the main interface and enable both Blocking Mode and Smart Blocking Mode. The same pattern can run repeatedly.
2. **Buffer the inputs.** Install an **Advanced Blocking Card** in the receiving interface and leave its configuration slots empty. Fit the ME Drive with an Essentia Storage Cell. The main interface waits for the subnet to empty before switching patterns.
3. **Return the product.** Connect the Infusion Provider only to the subnet. Route the Essentia Output Hatch (ME) straight back to the main network to keep Praecantatio out of the next pairing.

The **Essentia Discretizer** above the drive accepts Crystallized Essence from item patterns. Skip it when sending essentia directly. Keep space free in essentia storage. The provider cannot use crystals that end up in ordinary item storage.

> [!WARNING]
> Any essentia the output hatches cannot accept is lost. Each standard hatch holds 256 units across all aspects. After adding [rings](rings.md) or selecting more targets, check that the whole batch will fit.
