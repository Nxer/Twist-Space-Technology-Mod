---
navigation:
  title: Vis supply and purification
  parent: index.md
  position: 10
  icon: gregtech:gt.blockmachines:19070
---

# Vis supply and purification

Place an energized node within 8 blocks of the [Primordial Disjunctus](index.md) controller, or connect the node to a Vis Relay within that range. You can supply Perditio and Ordo independently.

Once the structure forms, the controller draws vis every 5 ticks, **even while idle**. The figures below use default settings and refer to the amount actually drawn each time, in centi-vis (CV). 100 CV equals 1 vis.

## Perditio and yield

Let `P` be the amount of Perditio drawn, up to 640 CV. The yield multiplier for each primal is

$$
B=1+\left\lfloor\frac{P}{40}\right\rfloor
$$

Every full 40 CV adds another copy of the base yield. The controller recalculates the bonus on each draw and sets the yield at the start of each batch.

| Perditio (CV) | Boost | Total yield |
| --- | --- | --- |
| 0-39 | 0% | 1x |
| 40-79 | 100% | 2x |
| 200 | 500% | 6x |
| 640 | 1600% | 17x |

On the Portable Scanner and Waila, **Boost** shows the bonus from the latest draw. **Generating** shows the output of each primal for the current batch. The two readings can temporarily diverge when the supply changes.

## Ordo and purification

Each running tick, the machine has a 1 in 40 chance to attempt to vent Flux Gas through a random Muffler Hatch. **Purification Efficiency** is the chance of preventing that emission. Muffler tier has no effect.

Before each draw, purification drops by 1 percentage point, down to a minimum of 0%. Each full 50 CV of Ordo restores 1 percentage point. The controller draws up to 200 CV at a time.

- Supplying 50 CV per draw maintains the current level. Starting from 0%, this only brings purification to 1%.
- Supply at least 100 CV per draw to keep raising purification. At 200 CV per draw, it takes 33 draws (about 8.25 seconds) to go from 0% to 100%.

**At 100% purification, the machine stops emitting Flux Gas.** You can let it reach full purification while idle before starting the first batch.
