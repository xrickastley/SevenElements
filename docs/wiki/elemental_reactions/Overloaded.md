---
prev:
    text: 'Elemental Reactions'
    link: '/guide/elements/Elemental_Reactions'
---

# Overloaded

<Infobox imageSrc="https://static.wikia.nocookie.net/gensin-impact/images/f/f2/Reaction_Overloaded.png">
	<InfoEntry type="seven-elements:description">Elements that trigger Overloaded (Electro and Pyro)</InfoEntry>
</Infobox>

**Overloaded** is the [Elemental Reaction](../../guide/elements/Elemental%20Reactions.md) triggered when <span class="electro">**Electro**</span> is applied onto an entity already affected by <span class="pyro">**Pyro**</span> or vice versa.

This reaction causes an explosion of power **3** and deals <span class="pyro">**AoE Pyro DMG**</span> to all entities within the approximately **5 m** explosion radius excluding the entity that triggered the reaction.

The explosion causes more knockback the closer an entity is to the center of the explosion. Overloaded DMG is also considered a [Blunt Attack](../tags/Damage%20type%20tag.md#is-blunt), and can therefore trigger [Shatter](./Frozen.md#shatter).

Overloaded does not apply <span class="pyro">**Pyro**</span> to any targets hit, and therefore, cannot trigger any further elemental reactions.

<TableOfContents/>

## Damage

Overloaded DMG is calculated as $2.75 \times \text{Level Multiplier}$, where the level multiplier is based on the value of the `seven-elements:level_multiplier` game rule.

Overloaded DMG is only affected by the Elemental Mastery and Overloaded DMG Bonus% of the entity causing the reaction, as well as the target's Pyro RES. It ignores the target's DEF and cannot deal CRIT Hits. The Elemental Mastery and Overloaded DMG Bonuses are applied additively with each other, while it and the target's RES multiplier are applied multiplicatively with the Base DMG.

## Preview

::: tip
You can disable <span style="color: #fc7fa4">**Overloaded**</span> from destroying blocks by setting the `seven-elements:overloaded_block_destruction` gamerule to `false`.
:::

<div align="center">
	<video width="75%" height="auto" controls>
		<source src="../.media/elemental_reactions/overloaded.mp4" type="video/mp4">
		Your browser does not support the video tag.
	</video>
</div>

## Data values

Reaction Coefficient: **2.75**  
Reaction ID: `seven-elements:overloaded`