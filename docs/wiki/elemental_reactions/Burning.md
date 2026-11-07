---
prev:
    text: 'Elemental Reactions'
    link: '/guide/elements/Elemental_Reactions'
---

# Burning

<Infobox imageSrc="https://static.wikia.nocookie.net/gensin-impact/images/b/b0/Reaction_Burning.png">
	<InfoEntry type="seven-elements:description">Elements that trigger Burning <br> (Pyro and Dendro)</InfoEntry>
</Infobox>

**Burning** is the [Elemental Reaction](../../guide/elements/Elemental%20Reactions.md) triggered when <span class="pyro">**Pyro**</span> is applied onto an entity already affected by <span class="dendro">**Dendro**</span> or vice versa.

This reaction deals <span class="pyro">**AoE Pyro DMG**</span> and applies 1 [gauge unit](../../guide/elements/Elemental%20Gauge%20Theory.md#elemental-auras-and-the-aura-tax) of <span class="pyro">**Pyro**</span> to all entities in a **1 m** radius. This Pyro application has an [Internal Cooldown](../../guide/elements/Internal%20Cooldown.md) of 2 seconds. 

<TableOfContents/>

## Damage

Burning DMG is calculated as $0.25 \times \text{Level Multiplier}$, where the level multiplier is based on the value of the `seven-elements:level_multiplier` game rule.

Burning DMG is only affected by the Elemental Mastery and Burning DMG Bonus% of the entity causing the reaction, as well as the target's Pyro RES. It ignores the target's DEF and cannot deal CRIT Hits. The Elemental Mastery and Burning DMG Bonuses are applied additively with each other, while it and the target's RES multiplier are applied multiplicatively with the Base DMG.

## Preview

<div align="center">
	<video width="75%" height="auto" controls>
		<source src="../.media/elemental_reactions/burning.mp4" type="video/mp4">
		Your browser does not support the video tag.
	</video>
</div>

## Data values

Reaction Coefficient: **0.25**  
Reaction ID(s): 

- `seven-elements:burning`
- `seven-elements:burning/quicken` (triggered on the <span class="quicken">**Quicken**</span> aura)