---
prev:
    text: 'Elemental Reactions'
    link: '/guide/elements/Elemental_Reactions'
---

# Swirl

<Infobox imageSrc="https://static.wikia.nocookie.net/gensin-impact/images/5/5d/Reaction_Swirl.png">
	<InfoEntry type="seven-elements:description">Elements that trigger Swirl <br> (Anemo and Pyro, Hydro, Electro or Cryo)</InfoEntry>
</Infobox>

**Swirl** is the [Elemental Reaction](../../guide/elements/Elemental%20Reactions.md) triggered when <span class="anemo">**Anemo**</span> is applied onto an entity already affected by <span class="pyro">**Pyro**</span>/<span class="electro">**Electro**</span>/<span class="hydro">**Hydro**</span>/<span class="cryo">**Cryo**</span>.

This reaction deals **Elemental DMG** of the non-Anemo element involved and applies the said element to all targets within a **6 m** radius.

<TableOfContents/>

## Overview

The Swirl reaction applies the involved non-Anemo element to all targets within a **6 m** radius excluding the entity the reaction was triggered on, the entity that triggered the reaction, and their teammates. <span class="pyro">**Pyro**</span>, <span class="electro">**Electro**</span> and <span class="cryo">**Cryo**</span> Swirl will also deal **AoE DMG** of the involved element, while <span class="hydro">**Hydro**</span> Swirl only spreads the <span class="hydro">**Hydro**</span> aura and deals DMG to the target that the reaction was triggered upon.

Upon triggering Swirl, the spread of the Swirled element can trigger further reactions. Damage from these are based on the Elemental Mastery of the triggering entity.

Swirl reactions that trigger [Melt](./Melt.md), [Vaporize](./Vaporize.md), or [Aggravate](./Quicken.md) reactions will also have their DMG increased based on the triggering entity's Elemental Mastery. See [Damage#Chain Reaction Damage](../misc/Damage.md#chain-reaction-dmg) for more information.

## Damage

Swirl DMG is calculated as $0.6 \times \text{Level Multiplier}$, where the level multiplier is based on the value of the `seven-elements:level_multiplier` game rule.

Swirl DMG is only affected by the Elemental Mastery and Swirl DMG Bonus% of the entity causing the reaction, as well as the target's Anemo RES. It ignores the target's DEF and cannot deal CRIT Hits. The Elemental Mastery and Swirl DMG Bonuses are applied additively with each other, while it and the target's RES multiplier are applied multiplicatively with the Base DMG.

## Preview

<div align="center">
	<video width="75%" height="auto" controls>
		<source src="../.media/elemental_reactions/swirl.mp4" type="video/mp4">
		Your browser does not support the video tag.
	</video>
</div>

## Data values

Reaction Coefficient: **0.6**  
Reaction ID(s): 

- `seven-elements:swirl/pyro` (triggered on the <span class="pyro">**Pyro**</span> aura)
- `seven-elements:swirl/hydro` (triggered on the <span class="hydro">**Hydro**</span> aura)
- `seven-elements:swirl/electro` (triggered on the <span class="electro">**Electro**</span> aura)
- `seven-elements:swirl/cryo` (triggered on the <span class="cryo">**Cryo**</span> aura)
- `seven-elements:swirl/frozen` (triggered on the <span class="cryo">**Freeze**</span> aura) 