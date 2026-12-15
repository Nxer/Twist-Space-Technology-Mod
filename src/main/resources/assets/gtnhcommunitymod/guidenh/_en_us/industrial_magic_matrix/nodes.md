---
navigation:
  title: Energized nodes and speed
  parent: index.md
  position: 10
  icon: gregtech:gt.blockmachines:19047
---

# Energized nodes and speed

The [Industrial Magic Matrix](index.md) has six equivalent node positions, each between an Advanced Node Stabilizer below and a Node Transducer above. **Fewer than six energized nodes leave processing time unchanged.**

## Cover all six primals

Each node contributes its highest reading after energizing. Ties use the first aspect listed. Aim for one node each dominated by Aer, Ignis, Terra, Aqua, Ordo and Perditio. If the six nodes do not cover all six primals, the matrix gains no speed bonus. Each missing primal adds 1 second after overclocking.

After adding, removing or replacing energized nodes, click **Update Structure** in the controller, then scan it with a Portable Scanner to see the updated readings. If any primals are missing, check for duplicate dominant aspects. Once all six are present, check the weakest reading and the relative standard deviation. The new speed multiplier takes effect on the next batch.

## Speed formula

Once all six primals are covered, let `m`, `μ` and `σ` be the minimum, mean and population standard deviation of the six dominant readings.

$$
A=1+(A_{\max}-1)\,S\,B
$$

$$
S=\min(1,m/5226)^2
$$

$$
V=\max\left(0,\frac{\sigma}{0.05\mu}-1\right)^2
$$

$$
B=0.4+0.45e^{-0.05V}+0.15\log_2(1+e^{-V})
$$

Multiply the available speed bonus `Amax - 1` by strength `S` and balance `B`, then add the base 1x speed to get the current multiplier `A`. Processing takes `1 / A` of the base time before overclocking.

- **Strength depends on the weakest node.** At 5226 points or more, `S` reaches 1. At half that reading (2613 points), squaring the ratio gives 0.25. Even perfectly balanced nodes then grant only a quarter of the bonus.
- **Balance depends on all six nodes.** When the relative standard deviation `σ / μ` is at most 5%, `V` is 0 and `B` is 1. Above 5%, greater variation lowers `B`. Points above 5226 still count in full.

## Before energizing

For nodes with one primal each, these base capacities give **5226-5700 points** after energizing. As long as the highest reading is at most about 1.1x the lowest (for example, all six within 5226-5700), the relative standard deviation stays within 5% regardless of distribution. Higher readings work the same way.

| Node modifier | Base capacity per node |
| --- | --- |
| None | 27.32-32.50 million |
| Bright | 22.76-27.08 million |
| Pale | 34.14-40.62 million |
| Fading | 54.63-65.00 million |

Unstable nodes can gain or lose up to 2 points at random after energizing.

## Maximum speed and perfect overclocking

Suppose five nodes read 5226 each and the sixth reads 5700. The relative standard deviation is about 3.33%. Raising only the sixth node to 6000 pushes it to 5.39%. Strength stays the same, but balance drops and infusions slow down.

Both factors reach 1 when **all six primals are covered, the weakest node has at least 5226 points and the relative standard deviation is at most 5%**. The matrix reaches maximum speed (`Amax`) and switches from 4/2 to **perfect 4/4 overclocking**.
