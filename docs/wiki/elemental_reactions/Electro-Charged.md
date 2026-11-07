---
prev:
    text: 'Elemental Reactions'
    link: '/guide/elements/Elemental_Reactions'
---

# Electro-Charged

<Infobox imageSrc="https://static.wikia.nocookie.net/gensin-impact/images/9/97/Reaction_Electro-Charged.png">
	<InfoEntry type="seven-elements:description">Elements that trigger Electro-Charged (Electro and Hydro)</InfoEntry>
</Infobox>

**Electro-Charged** is the [Elemental Reaction](../../guide/elements/Elemental%20Reactions.md) triggered when <span class="electro">**Electro**</span> is applied onto an entity already affected by <span class="hydro">**Hydro**</span> or vice versa.

This reaction deals <span class="electro">**Electro DMG**</span> over time to the Electro-Charged entity and any nearby entities that are affected by <span class="hydro">**Hydro**</span>. 

Electro-Charged does not apply <span class="electro">**Electro**</span> to any targets hit, and therefore, cannot trigger any further elemental reactions.

<TableOfContents/>

## Overview

Electro-Charged entities will have both a <span class="hydro">**Hydro**</span> and <span class="electro">**Electro**</span> aura simultaneously. Electro-Charged DMG ticks once per second, and every tick reduces the Hydro and Electro auras by 0.4 GU, stopping once one of the auras are depleted. During Electro-Charged, the elemental auras will continue to decay normally.

This coexistence of elements makes it possible for multiple reactions to be triggered on an Electro-Charged entity at once if a third element is applied (e.g. [Overloaded](./Overloaded.md) + [Vaporize](./Vaporize.md), [Superconduct](./Superconduct.md) + [Frozen](./Frozen.md), Electro + Hydro [Swirl](./Swirl.md)). When triggering reactions on an Electro-Charged entity, the Electro reaction is prioritized, and the Hydro reaction is only triggered if there are remaining gauge units on the triggering element after depleting the Electro aura.

When Electro-Charged DMG is dealt, it will also be dealt to nearby opponents within **5 m** affected by <span class="hydro">**Hydro**</span>, taking into account their <span class="electro">**Electro RES**</span>. The Hydro aura will not be consumed by Electro-Charged when Electro-Charged DMG is dealt this way.

## Damage

Electro-Charged DMG is calculated as $2.5 \times \text{Level Multiplier}$, where the level multiplier is based on the value of the `seven-elements:level_multiplier` game rule.

Electro-Charged DMG is only affected by the Elemental Mastery and Electro-Charged DMG Bonus% of the entity causing the reaction, as well as the target's Electro RES. It ignores the target's DEF and cannot deal CRIT Hits. The Elemental Mastery and Electro-Charged DMG Bonuses are applied additively with each other, while it and the target's RES multiplier are applied multiplicatively with the Base DMG.

## Preview

<div align="center">
	<video width="75%" height="auto" controls>
		<source src="../.media/elemental_reactions/electro-charged.mp4" type="video/mp4">
		Your browser does not support the video tag.
	</video>
</div>

When there are nearby entities that are affected by <span class="hydro">**Hydro**</span>, <span class="electro">**Electro DMG**</span> is also dealt to them when the Electro-Charged entity takes Electro-Charged DMG, indicated by the "lightning" effect on the target.

<div align="center">
	<video width="75%" height="auto" controls>
		<source src="../.media/elemental_reactions/electro-charged-AoE.mp4" type="video/mp4">
		Your browser does not support the video tag.
	</video>
</div>

## Data values

Reaction Coefficient: **2.5**  
Reaction ID: `seven-elements:electro-charged`