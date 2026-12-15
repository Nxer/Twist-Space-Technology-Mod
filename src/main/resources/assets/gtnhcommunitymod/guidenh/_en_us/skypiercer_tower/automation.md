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

Install **exactly one Infusion Provider**. The tower picks the first compatible pair from all essentia visible to the provider. Each unit of Praecantatio costs 1 Vacuos and 1 Potentia.

Use a dedicated input subnet to keep the tower from pairing unrelated aspects in your main network.

1. Place an ME Essentia Storage Cell in an ME Drive on the subnet and connect the Infusion Provider. Supply only Vacuos and Potentia in equal amounts.
2. If your item patterns deliver Crystallized Essence, add an Essentia Discretizer to the subnet. Keep space free in essentia storage. The provider cannot use crystals that end up in ordinary item storage.
3. Connect the Essentia Output Hatch (ME) to your main network. Wait until both inputs on the subnet are gone before sending another recipe.

> [!WARNING]
> Any essentia the output hatches cannot accept is lost. Each standard hatch holds 256 units across all aspects. After adding [rings](rings.md) or selecting more targets, check that the whole batch will fit.
