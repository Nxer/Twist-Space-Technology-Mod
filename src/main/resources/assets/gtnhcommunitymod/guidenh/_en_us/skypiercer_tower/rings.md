---
navigation:
  title: Rings, parallels and timing
  parent: index.md
  position: 20
  icon: gregtech:gt.blockmachines:19071
---

# Rings, parallels and timing

Stack rings directly above the [Skypiercer Tower](index.md). Each ring adds 5 blocks of height. Set the Hologram Projector stack size to the desired ring count plus one. The preview uses a stack of 2 to show the tower with its first ring.

<GameScene width="400" height="260" interactive={true} allowLayerSlider={true} showGrid={false}>
  <ImportStructureLib controller="gregtech:gt.blockmachines:19071">
    <Tier value="2" locked={true} />
  </ImportStructureLib>
</GameScene>

The tower counts rings from the bottom up and stops at the first gap or incomplete ring. After adding rings, use **Update Structure** in the controller or wait about 10 seconds for the next check.

## Aspect levels and base time

Primals are level 0. **Equal levels give the next level up. Unequal levels give the higher of the two.** For example, Aer and Ordo make Motus at level 1. Adding Aer to Motus makes Volatus, still at level 1.

A level 1 synthesis takes 2 seconds. For each subsequent level, multiply the previous time by 1.5 and round down to whole seconds.

| Aspect level | 1 | 2 | 3 | 4 | 5 |
| --- | --- | --- | --- | --- | --- |
| Seconds per step | 2 | 3 | 4 | 6 | 9 |

## Ring bonuses

Without rings, all modes run one parallel. With rings, Passive and Crystal Essence Modes allow 6 parallels per ring. Essentia Mode allows 16 per ring.

| Rings | 0 | 1 | 2 | 3 |
| --- | --- | --- | --- | --- |
| Passive / Crystal Essence | 1 | 6 | 12 | 18 |
| Essentia | 1 | 16 | 32 | 48 |

In Passive Mode, each selected target gets the full parallel count. In the other modes, the scarcer ingredient also limits parallels.

Let `n` be the number of complete rings and `T` be the base duration in ticks. Passive Mode sums all synthesis steps. The other two modes count only the last step. In Passive and Crystal Essence Modes, rings reduce the duration before overclocking.

$$
D=\frac{T}{1.2^n}
$$

Round `D` up in Passive Mode and down in Crystal Essence Mode. **Essentia Mode always uses perfect overclocking.** Rings increase only its parallels.

## Making Praecantatio with two rings

In the [automation example](automation.md), Vacuos and Potentia take 2 seconds each. The final step takes 3 seconds. With two rings, enough ingredients and no overclocks, each mode gives the following results.

| Mode | Base time | Batch time | Batch yield |
| --- | --- | --- | --- |
| Passive | 140 ticks | 98 ticks | 12 units |
| Crystal Essence | 60 ticks | 41 ticks | 12 crystals |
| Essentia | 60 ticks | 60 ticks | 32 units |
