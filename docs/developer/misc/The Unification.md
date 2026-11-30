# The Unification

In this page, I will try to explain why the `GaugeUnitElementalApplication` and `DurationElementalApplication` were "unified" in [Version 2.0](../changelog/Version%202.0.md), and why the [Frozen](../../wiki/elemental_reactions/Frozen.md) and [Quicken](../../wiki/elemental_reactions/Quicken.md) reactions feel *different* after the update.

## Decay Rate Calculations for Elements with Special Durations

The general formula for calculating the gauge decay rate of an elemental gauge is provided by the function $D(x)$, where $\text{Initial Gauge}$ is the initial amount of elemental gauge units during the creation of the elemental aura and $\text{Gauge}_\text{Elemental Attack}$ is the elemental gauge units of the attack itself.

$$\text{let } x = \text{Gauge}_\text{Elemental Attack}$$
$$D(x) = \frac{\text{Duration}}{\text{Initial Gauge}}$$

For most applied elements, initial gauge is multiplied by a factor of $0.8$, factoring in the 20% aura tax, while the formula for duration is given below.

$$\text{Initial Gauge} = 0.8x$$
$$\text{Duration}_\text{Standard} = 2.5x + 7$$

Using $\text{Duration}_\text{Standard}$,

$$D(x) = \frac{2.5x + 7}{0.8x}$$
$$D(x) = \frac{2.5x}{0.8x} + \frac{7}{0.8x}$$
$$D(x) = \frac{25}{8} + \frac{35}{4x}$$
$$D(x) = \frac{35}{4x} + \frac{25}{8}$$

It could be inferred that the decay rate for elements with unique duration formulas follows the same initial equation: $D(x) = \frac{\text{Duration}}{\text{Initial Gauge}}$.

$$\text{let } x = \text{Gauge}_\text{Quicken Aura}$$
$$\text{Initial Gauge} = x$$
$$\text{Duration}_\text{Quicken Aura} = 5x + 6$$

Using $\text{Duration}_\text{Quicken Aura}$,

$$D(x) = \frac{5x + 6}{x}$$
$$D(x) = \frac{5x}{x} + \frac{6}{x}$$
$$D(x) = 5 + \frac{6}{x}$$
$$D(x) = \frac{6}{x} + 5$$

Despite the Aura Tax being documented to only apply when Elemental Aura's are created via Elemental Attacks, a test to determine whether the initial gauge considers the 20% Aura Tax was still conducted.

$D(x)$, or the decay rate, is the amount of seconds required to reduce the element gauge by 1 gauge unit. As such, we can multiply it by the elemental gauge units to determine how long it should take for the elemental gauge to deplete entirely.

Mathematically, we can prove that the Aura Tax does not exist for these elements.

$$\text{let } x = \text{Gauge}_\text{Quicken Aura}$$
$$\text{Duration}_\text{Quicken Aura} = 5x + 6$$
$$\text{Duration}_\text{Quicken Aura} = \text{Gauge}_\text{Quicken Aura} \times D(x)$$

Without the Aura Tax

$$\text{Initial Gauge} = x$$
$$D(x) = \frac{5x + 6}{x}$$
$$\text{Gauge}_\text{Quicken Aura} \times D(x) = 5x + 6$$
$$\text{Gauge}_\text{Quicken Aura} \times \frac{5x + 6}{x} = 5x + 6$$
$$5x + 6 = 5x + 6$$

With the Aura Tax

$$\text{Initial Gauge} = 0.8x$$
$$D(x) = \frac{5x + 6}{0.8x}$$
$$\text{Gauge}_\text{Quicken Aura} \times D(x) = 5x + 6$$
$$\text{Gauge}_\text{Quicken Aura} \times \frac{5x + 6}{0.8x} = 5x + 6$$
$$\frac{5x + 6}{0.8} \neq 5x + 6$$

As shown above, the calculation with the Aura Tax results in the first half of the equation being divided by a factor of $0.8$. As such, mathematically, we have proved that the Aura Tax is not factored in the initial gauge.

Additionally, using the initial part of the following video as experimental data, we can also prove that the Aura Tax does not exist for these elements.

<custom-video src="../.media/quicken_gauge-duration_link.mov" controls />

$$\text{For both the Electro and Dendro element, }$$
$$\text{x} = 2.0$$
$$\text{Current Gauge}(t) = 0.8x \left(1 - \frac{t}{\text{Duration}_\text{Standard}}\right)$$


$$\text{Gauge}_\text{Electro Aura} = \text{Current Gauge}(1.2s) = 1.44$$
$$\text{Gauge}_\text{Dendro Attack} = \text{Current Gauge}(0s) = 1.6$$
$$\text{Gauge}_\text{Quicken Aura} = \text{min}(\text{Gauge}_\text{Electro Aura}, \text{Gauge}_\text{Dendro Aura}) = 1.44$$

Without the Aura Tax:

$$\text{let } x = \text{Gauge}_\text{Quicken Aura}$$
$$\text{Initial Gauge} = x$$
$$D(x) = \frac{5x + 6}{x}$$
$$D(x) = \frac{55}{6} = 9.1\overline{6}s$$
$$\text{Duration}_\text{Quicken Aura} = x D(x)$$
$$\text{Duration}_\text{Quicken Aura} = 13.2s$$

With the Aura Tax:

$$\text{let } x = \text{Gauge}_\text{Quicken Aura}$$
$$\text{Initial Gauge} = 0.8x$$
$$D(x) = \frac{5x + 6}{0.8x}$$
$$D(x) = \frac{275}{24} = 11.458\overline{3}s$$
$$\text{Duration}_\text{Quicken Aura} = x D(x)$$
$$\text{Duration}_\text{Quicken Aura} = 16.5s$$

As shown above, both proofs show that the Aura Tax is not factored in the decay calculations.

This also proves that elements with "special" durations follow the standard rules that normal elements do.

## Gauge Reduction on Special Durations

As proven above, we can infer that gauge reduction works the same way: reduce the current gauge by the triggering reaction and the reaction coefficient, and that the duration will follow.

To test this inference, we can perform a simulation using the same video as data. Both Dendro and Electro attacks are 2U attacks, while the Hydro attack is a 1U attack.

<custom-video src="../.media/quicken_gauge-duration_link.mov" controls />

$$\text{For the Electro, Dendro and Hydro elements, }$$
$$\text{Current Gauge}(t) = 0.8x \left(1 - \frac{t}{\text{Duration}_\text{Standard}}\right)$$
$$x_\text{Electro} = x_\text{Dendro} = 2.0 \qquad x_\text{Hydro} = 1.0$$


$$\text{Gauge}_\text{Electro Aura} = \text{Current Gauge}(1.8s) = 1.36$$
$$\text{Gauge}_\text{Dendro Attack} = \text{Current Gauge}(0s) = 1.6$$
$$\text{Gauge}_\text{Quicken Aura} = \text{min}(\text{Gauge}_\text{Electro Aura}, \text{Gauge}_\text{Dendro Aura}) = 1.36$$


$$\text{let } x_\text{Quicken} = \text{Gauge}_\text{Quicken Aura}$$
$$\text{Gauge Consumption} = x \times \text{Reaction Coefficient}_\text{Hydro Bloom} = 0.5$$
$$\text{Resulting Gauge}_\text{Quicken} = x_\text{Quicken} - \text{Gauge Consumption} = 0.86$$
$$D_\text{Quicken}(x) = \frac{5x + 6}{x}$$
$$D_\text{Quicken}(x_\text{Quicken}) = \frac{160}{17} \approx 9.411764706$$
$$\text{Duration}_\text{Quicken} = \text{Resulting Gauge}_\text{Quicken} \times D_\text{Quicken}(x_\text{Quicken})$$
$$\text{Duration}_\text{Quicken} = 8.094s$$

As shown, we get a result relatively close to the experimental value of $8.616s$ with a percent error of approximately $6.06\%$.

With this, we can also prove that the Quicken aura's duration and gauge units are linked.

We can also prove it by contradiction:
- Assume that the Quicken aura's duration and gauge units are not linked.
- As such, a reduction on the Quicken aura's gauge units should **not** affect it's duration, as the values are not linked in the first place.
- Therefore, the duration of the Quicken aura must be approximately $\text{Gauge}_\text{Quicken Aura} \times D_{\text{Quicken}}(\text{Gauge}_\text{Quicken Aura})$ seconds, which is equal to $12.8s$.
- However, the experimental duration is 8.094s, giving a percent error of approximately $32.69\%$
- Therefore, the Quicken aura's duration and gauge units **must** be linked.

## The Misinterpretation and Rewrite

As shown above, Frozen and Quicken follow the same rules on gauge decay as all the other elements. As such, they should also be using the previously established implementation for gauge unit elemental applications, and that the implementation for duration elemental applications should've never existed in the first place.

This misconception came from the misunderstanding that the duration of the Frozen reaction is separate from that of its gauge units, as the [Genshin Impact Wiki](https://genshin-impact.fandom.com) and other sources simply gave Frozen and Quicken a formula for duration. It was not clear to me at that moment that Frozen and Quicken also adhered to the standard rules of gauge decay that apply to normal elements, with the only exception being the amount of gauge decay.

As such, in Version 2.0, this disparity has been fixed.