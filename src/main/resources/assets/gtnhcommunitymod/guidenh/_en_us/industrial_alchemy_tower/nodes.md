---
navigation:
  title: Node readings and perfect overclocking
  parent: index.md
  position: 10
  icon: gregtech:gt.blockmachines:19064
---

# Node readings and perfect overclocking

The [Industrial Alchemy Tower](index.md) has four node positions at the same height as the controller. Each sits between an Advanced Node Stabilizer below and a Node Transducer above. Any aspect can go in any position.

- Without energized nodes, the tower uses the base processing time.
- With 1-3 nodes, each cuts 10% off the base time. Three nodes bring processing time down to 70%.
- With all four nodes installed, the tower can reduce that 70% further based on its readings for Aer, Ignis, Perditio and Ordo.

After changing nodes, click **Update Structure** in the controller or wait for the tower's periodic structure check. The new speed takes effect on the next batch.

## How the tower chooses each reading

For each aspect, divide its points in a node by the total points of all primal aspects in that node. The tower takes the **actual point count** from the energized node with the highest share. Ties go to the first node found during the structure check. One node can supply several readings.

For example, one node contains only 10 Aer. Another contains 12 Aer and 8 Aqua. The other two have no Aer. The first node is 100% Aer and the second is 60% Aer, so the tower reads **10 Aer**.

## Speed formula

Let `x1` through `x4` be the four readings. A missing aspect counts as 0. Let `T` be the duration multiplier when all four readings are 10.

$$
P=\sum_{i=1}^{4}\min(x_i,10)
$$

$$
M=\max(10,x_1,x_2,x_3,x_4)
$$

$$
D=0.7-(0.7-T)\frac{P}{40}\frac{10}{M}
$$

Multiply the base time by `D` before overclocking. The fourth node can bring the duration multiplier down from 0.7 to `T`. Two factors determine how much of that extra reduction you get.

- **Each reading contributes up to 10 points.** Add these contributions to get `P`. Readings below 10 contribute their full value. A missing aspect leaves the other three contributions intact.
- **Excess weakens the entire bonus.** `M` is the highest uncapped reading or 10, whichever is greater. If the highest reading is 20, the fourth node grants only half the extra reduction.

| Readings | P | M | Share of extra reduction |
| --- | --- | --- | --- |
| 10 / 10 / 10 / 0 | 30 | 10 | 75% |
| 10 / 10 / 10 / 9 | 39 | 10 | 97.5% |
| 10 / 10 / 10 / 11 | 40 | 11 | About 90.9% |
| 10 / 10 / 10 / 20 | 40 | 20 | 50% |

## Before energizing

For a node with a single primal aspect, these base capacities (both endpoints included) give **10 points** after energizing.

| Node modifier | Base capacity before energizing |
| --- | --- |
| None | 100-120 |
| Bright | 84-100 |
| Pale | 125-151 |
| Fading | 200-241 |

Unstable nodes can gain or lose up to 2 points at random when energized.

## Perfect overclocking

**With four nodes installed and all four readings at exactly 10**, the duration multiplier drops to `T` and the tower switches from 4/2 to **perfect overclocking**.
