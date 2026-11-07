---
prev:
    text: 'Elemental Reactions'
    link: '/guide/elements/Elemental_Reactions'
---

# Bloom

<Infobox imageSrc="https://static.wikia.nocookie.net/gensin-impact/images/a/af/Reaction_Bloom.png">
	<InfoEntry type="seven-elements:description">Elements that trigger Bloom <br> (Hydro and Dendro)</InfoEntry>
</Infobox>

**Bloom** is the [Elemental Reaction](../../guide/elements/Elemental%20Reactions.md) triggered when <span class="dendro">**Dendro**</span> is applied onto an entity already affected by <span class="hydro">**Hydro**</span> or vice versa.

This reaction produces a Dendro Core, which stays on the field for up to **6** seconds, and has different effects if <span class="pyro">**Pyro**</span>, <span class="electro">**Electro**</span> or neither is applied to it before its duration expires.	 Only 5 Dendro Cores can exist at a time, and producing more than 5 Dendro Cores will cause the oldest one to explode immediately.

<TableOfContents/>			

## Dendro Core

<Infobox title="Dendro Core" imageSrc="../.media/elemental_reactions/dendro_core.png" height="160px" />

Once a Dendro Core's duration expires, it explodes, dealing <span class="dendro">**AoE Dendro DMG**</span> in a **5 m** radius to all entities.

If <span class="pyro">**Pyro**</span> is inflicted on a Dendro Core, the **Burgeon** reaction will be triggered, consuming the Dendro Core and dealing increased <span class="dendro">**AoE Dendro DMG**</span> in a **5 m** radius to all entities.

If <span class="electro">**Electro**</span> is inflicted on a Dendro Core, the **Hyperbloom** reaction will be triggered, transforming the Dendro Core that homes in on the closest valid target, dealing increased <span class="dendro">**AoE Dendro DMG**</span> in a **1 m** radius on hit to all entities.

Burgeon and Hyperbloom can both be triggered by the environment or an entity other than the one who triggered the original Bloom reaction, and the damage dealt by these reactions will solely scale off the entity responsible for triggering the reaction, if one exists.

Only 5 Dendro Cores can exist in a radius of 64m at a time; if a new Dendro Core is created from a Bloom reaction within the range of 5 Dendro Cores, the oldest Dendro Core will expire immediately.

DMG dealt to the owners of all Bloom-related reactions will always be **2%** of the original DMG dealt. An entity is considered to be an owner if they were the entity that triggered the Bloom reaction responsible for the Dendro Core or if they triggered the Burgeon or Hyperbloom reaction.

## Damage

### Bloom

Bloom DMG is calculated as $2 \times \text{Level Multiplier}$, where the level multiplier is based on the value of the `seven-elements:level_multiplier` game rule.

Bloom DMG is only affected by the Elemental Mastery and Bloom DMG Bonus% of the entity causing the reaction, as well as the target's Dendro RES. It ignores the target's DEF and cannot deal CRIT Hits. The Elemental Mastery and Bloom DMG Bonuses are applied additively with each other, while it and the target's RES multiplier are applied multiplicatively with the Base DMG.

### Burgeon/Hyperbloom

Burgeon/Hyperbloom DMG is calculated as $3 \times \text{Level Multiplier}$, where the level multiplier is based on the value of the `seven-elements:level_multiplier` game rule.

Burgeon/Hyperbloom DMG is only affected by the Elemental Mastery and the Burgeon or Hyperbloom DMG Bonus%, respectively, of the entity causing the reaction, as well as the target's Dendro RES. It ignores the target's DEF and cannot deal CRIT Hits. The Elemental Mastery and Burgeon/Hyperbloom DMG Bonuses are applied additively with each other, while it and the target's RES multiplier are applied multiplicatively with the Base DMG.

## Preview

<div align="center">
	<video width="75%" height="auto" controls>
		<source src="../.media/elemental_reactions/bloom.mp4" type="video/mp4">
		Your browser does not support the video tag.
	</video>
	
*Triggering the **Bloom** reaction.*
</div>

<div align="center">
	<video width="75%" height="auto" controls>
		<source src="../.media/elemental_reactions/burgeon.mp4" type="video/mp4">
		Your browser does not support the video tag.
	</video>
	
*Triggering the **Burgeon** reaction.*
</div>

<div align="center">
	<video width="75%" height="auto" controls>
		<source src="../.media/elemental_reactions/hyperbloom.mp4" type="video/mp4">
		Your browser does not support the video tag.
	</video>
	
*Triggering the **Hyperbloom** reaction.*
</div>

## Data values

Reaction Coefficient (Bloom): **2**  
Reaction Coefficient (Hyperbloom and Burgeon): **3**  
Reaction IDs (Bloom): 

- `seven-elements:bloom/dendro` (triggered if <span class="dendro">**Dendro**</span> was applied on a <span class="hydro">**Hydro**</span> aura)
- `seven-elements:bloom/hydro` (triggered if <span class="hydro">**Hydro**</span> was applied on a <span class="dendro">**Dendro**</span> aura)
- `seven-elements:bloom/quicken` (triggered if <span class="hydro">**Hydro**</span> was applied on a <span class="quicken">**Quicken**</span> aura)

Reaction ID (Burgeon): `seven-elements:burgeon`  
Reaction ID (Hyperbloom): `seven-elements:hyperbloom`  