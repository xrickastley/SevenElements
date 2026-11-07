---
prev:
    text: 'Elemental Reactions'
    link: '/guide/elements/Elemental_Reactions'
---

# Frozen

<Infobox imageSrc="https://static.wikia.nocookie.net/gensin-impact/images/d/d5/Reaction_Frozen.png">
	<InfoEntry type="seven-elements:description">Elements that trigger Frozen <br> (Hydro and Cryo)</InfoEntry>
</Infobox>

**Frozen** is the [Elemental Reaction](../../guide/elements/Elemental%20Reactions.md) triggered when <span class="cryo">**Cryo**</span> is applied onto an entity already affected by <span class="hydro">**Hydro**</span> or vice versa.

Frozen by itself deals **no damage**. Instead, it applies a <span class="cryo">**Freeze**</span> aura for a certain period of time.

While the target is afflicted with the <span class="cryo">**Freeze**</span> aura, the [Frozen](../status_effects/Frozen%20(Status%20Effect).md) status effect is applied to the target, immobilizing them.

The duration of the <span class="cryo">**Freeze**</span> aura is based on the [gauge units](../../guide/elements/Elemental%20Gauge%20Theory.md) of the weaker of the two elements applied.

This elemental reaction also allows for a follow-up reaction: **Shatter**, to be performed with a [Blunt](../tags/Damage%20type%20tag.md#is_blunt) or <span class="geo">**Geo**</span> attack, or by using a [Heavy Weapon](../tags/Item%20tag.md#heavy_weapon).

Inflicting <span class="pyro">**Pyro**</span>/<span class="electro">**Electro**</span>/<span class="anemo">**Anemo**</span> on a Freeze aura will consume it to trigger [Melt](./Melt.md)/[Superconduct](./Superconduct.md)/[Swirl](./Swirl.md) respectively.

<TableOfContents/>

## Duration

::: note
*Main page: [Elemental Gauge Theory § Freeze](../../guide/elements/Elemental%20Gauge%20Theory.md#Freeze)*
:::

$$
\text{Gauge}_\text{Freeze Aura} = 2 \times \text{min}(\text{Gauge}_\text{Origin Aura}, \text{Gauge}_\text{Trigger Element})
$$

$$
\text{Duration (Seconds)}_\text{Freeze Aura} = 2 \sqrt{5 \times \text{Gauge}_\text{Freeze Aura} + 4} - 4
$$

## Shatter

Shatter is the [Elemental Reaction](../../guide/elements/Elemental%20Reactions.md) triggered when an entity inflicted with the <span class="cryo">**Freeze**</span> aura is hit by a [Blunt](../tags/Damage%20type%20tag.md#is_blunt) or <span class="geo">**Geo**</span> attack or is **directly** hit with a [Heavy Weapon](../tags/Item%20tag.md#heavy_weapon).

Shatter **cannot** be triggered directly on the same hit that triggers a <span class="cryo">**Frozen**</span> reaction.

Upon triggering Shatter, the <span class="cryo">**Freeze**</span> aura is removed. If Shatter was triggered by dealing <span class="geo">**Geo DMG**</span>, the <span class="geo">**Geo**</span> attack that dealt the damage will sustain no gauge deduction.	

Unlike **Genshin Impact**, Shatter has its own *reaction text*!

Shatter DMG is calculated as $3 \times \text{Level Multiplier}$, where the level multiplier is based on the value of the `seven-elements:level_multiplier` game rule.

Shatter DMG is only affected by the Elemental Mastery and Shatter DMG Bonus% of the entity causing the reaction, as well as the target's Physical RES. It ignores the target's DEF and cannot deal CRIT Hits. The Elemental Mastery and Shatter DMG Bonuses are applied additively with each other, while it and the target's RES multiplier are applied multiplicatively with the Base DMG.

## Preview

<div align="center">
	<video width="75%" height="auto" controls>
		<source src="../.media/elemental_reactions/frozen.mp4" type="video/mp4">
		Your browser does not support the video tag.
	</video>
</div>

<div align="center">
	<video width="75%" height="auto" controls>
		<source src="../.media/elemental_reactions/shatter.mp4" type="video/mp4">
		Your browser does not support the video tag.
	</video>
</div>

## Data values

Reaction Coefficient (Shatter): **3**  
Reaction ID (Frozen): `seven-elements:frozen`
Reaction IDs (Shatter):

- `seven-elements:shatter/heavy` (triggered by being hit with a [Heavy Weapon](../tags/Item%20tag.md#heavy_weapon))
- `seven-elements:shatter/geo` (triggered by receiving <span class="geo">**Geo DMG**</span>)