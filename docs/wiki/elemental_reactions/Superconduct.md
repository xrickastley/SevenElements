---
prev:
    text: 'Elemental Reactions'
    link: '/guide/elements/Elemental_Reactions'
---

# Superconduct

<Infobox imageSrc="https://static.wikia.nocookie.net/gensin-impact/images/f/f0/Reaction_Superconduct.png">
	<InfoEntry type="seven-elements:description">Elements that trigger Superconduct (Cryo and Electro)</InfoEntry>
</Infobox>

**Superconduct** is the [Elemental Reaction](../../guide/elements/Elemental%20Reactions.md) triggered when <span class="electro">**Electro**</span> is applied onto an entity already affected by <span class="cryo">**Cryo**</span> or vice versa.

This reaction deals <span class="cryo">**AoE Cryo DMG**</span> and applies Superconduct to entities within a **5 m** radius excluding the entity triggering the reaction, reducing their **Physical RES** by **40%** for **12** seconds.

Superconduct does not apply <span class="cryo">**Cryo**</span> to any targets hit, and therefore, cannot trigger any further elemental reactions.

<TableOfContents/>

## Overview

When Superconduct is triggered, all targets within a **5 m** radius receive <span class="cryo">**Cryo DMG**</span> and have the [Superconduct](../status_effects/Superconduct%20(Status%20Effect).md) status effect applied to them for **12** seconds, which reduces their **Physical RES** by **40%** for the duration of the effect.

This effect will not apply to the entity that triggered the Superconduct reaction or their teammates.

## Damage

::: note
*See also: [Damage § Transformative Reaction Damage](../misc/Damage.md#transformative-reaction-damage)*
:::

Superconduct DMG is calculated as $1.5 \times \text{Level Multiplier}$, where the level multiplier is based on the value of the `seven-elements:level_multiplier` game rule.

Superconduct DMG is only affected by the Elemental Mastery and Superconduct DMG Bonus% of the entity causing the reaction, as well as the target's Cryo RES. It ignores the target's DEF and cannot deal CRIT Hits. The Elemental Mastery and Superconduct DMG Bonuses are applied additively with each other, while it and the target's RES multiplier are applied multiplicatively with the Base DMG.

## Preview

<custom-video src="../.media/elemental_reactions/superconduct.mp4" controls />

## Data values

Reaction Coefficient: **1.5**  
Reaction ID(s): 

- `seven-elements:superconduct`
- `seven-elements:superconduct/frozen` (triggered on the <span class="cryo">**Freeze**</span> aura)  
