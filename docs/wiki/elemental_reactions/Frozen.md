---
outline: [1, 3]
prev:
    text: 'Elemental Reactions'
    link: '/guide/elements/Elemental_Reactions'
---

# Frozen

<Infobox image="https://static.wikia.nocookie.net/gensin-impact/images/d/d5/Reaction_Frozen.png">
	<InfoEntry type="seven-elements:description">Elements that trigger Frozen <br> (Hydro and Cryo)</InfoEntry>
</Infobox>

Frozen is the [Elemental Reaction](../../guide/elements/Elemental%20Reactions.md) triggered when <span class="cryo">**Cryo**</span> is applied onto an entity already affected by <span class="hydro">**Hydro**</span> or vice versa.

Frozen by itself deals **no damage**. Instead, it applies a <span class="cryo">**Freeze**</span> aura and the "Frozen" Status Effect onto the target for a certain period of time.

While the "Frozen" Status Effect is active, the entity cannot place or break blocks, move normally, attack, or use (right-click) items.

When an entity with the <span class="cryo">**Freeze**</span> aura receives <span class="geo">**Geo DMG**</span> or is hit by a [Heavy Weapon](../tags/Item%20tag.md#heavy_weapon), the [**Shatter**](#shatter) reaction is triggered.

Inflicting <span class="pyro">**Pyro**</span>/<span class="electro">**Electro**</span>/<span class="hydro">**Anemo**</span> on a Freeze aura will consume it to trigger [Melt](./Melt.md)/[Superconduct](./Superconduct.md)/[Swirl](./Swirl.md) respectively.

<div align="center">
	<video width="75%" height="auto" controls>
		<source src="../.media/elemental_reactions/frozen.mp4" type="video/mp4">
		Your browser does not support the video tag.
	</video>
</div>

## Internal Data

Reaction ID: `seven-elements:frozen`

<div><br></div><hr>

# Shatter

Shatter is the [Elemental Reaction](../../guide/elements/Elemental%20Reactions.md) triggered when an entity inflicted with the <span class="cryo">**Freeze**</span> aura receives <span class="geo">**Geo DMG**</span> or is **directly** hit by a [Heavy Weapon](../tags/Item%20tag.md#heavy_weapon).

Shatter **cannot** be triggered directly on the same hit after a <span class="cryo">**Frozen**</span> reaction even when it was triggered by a **direct** hit from a [Heavy Weapon](../tags/Item%20tag.md#heavy_weapon). Shatter can **only** be triggered by a **direct** hit from a [Heavy Weapon](../tags/Item%20tag.md#heavy_weapon) that does **not** trigger the <span class="cryo">**Frozen**</span> reaction on the same hit.

Upon triggering Shatter, the <span class="cryo">**Freeze**</span> aura is removed. If Shatter was triggered by dealing <span class="geo">**Geo DMG**</span>, the <span class="geo">**Geo**</span> attack that dealt the damage will sustain no gauge deduction.	

Unlike **Genshin Impact**, Shatter has its own *reaction text*!

<div align="center">
	<video width="75%" height="auto" controls>
		<source src="../.media/elemental_reactions/shatter.mp4" type="video/mp4">
		Your browser does not support the video tag.
	</video>
</div>

## Internal Data

Reaction Multiplier: **3**  
Reaction ID(s):

- `seven-elements:shatter_heavy` (triggered by being hit with a [Heavy Weapon](../tags/Item%20tag.md#heavy_weapon))
- `seven-elements:shatter_geo` (triggered by receiving <span class="geo">**Geo DMG**</span>)

