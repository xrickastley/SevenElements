---
prev:
    text: 'Elemental Reactions'
    link: '/guide/elements/Elemental_Reactions'
---

# Vaporize

<Infobox imageSrc="https://static.wikia.nocookie.net/gensin-impact/images/2/2b/Reaction_Vaporize.png">
	<InfoEntry type="seven-elements:description">Elements that trigger Vaporize <br> (Pyro and Hydro)</InfoEntry>
</Infobox>

**Vaporize** is the [Elemental Reaction](../../guide/elements/Elemental%20Reactions.md) triggered when <span class="hydro">**Hydro**</span> is applied onto an entity already affected by <span class="pyro">**Pyro**</span> or vice versa.

This reaction increases the damage of the <span class="hydro">**Hydro**</span> or <span class="pyro">**Pyro**</span> attack that triggered the reaction. If the reaction is triggered by a <span class="pyro">**Pyro**</span> attack, the damage is multiplied by **1.5**; If the reaction is triggered by a <span class="hydro">**Hydro**</span> attack, the damage is multiplied by **2**.

<TableOfContents/>

## Preview

<div align="center">
	<video width="75%" height="auto" controls>
		<source src="../.media/elemental_reactions/vaporize.mp4" type="video/mp4">
		Your browser does not support the video tag.
	</video>
</div>

## Data values
  
Reaction ID(s):

- `seven-elements:vaporize/hydro` (triggered if <span class="hydro">**Hydro**</span> was applied on a <span class="pyro">**Pyro**</span> aura)
- `seven-elements:vaporize/pyro` (triggered if <span class="pyro">**Pyro**</span> was applied on a <span class="hydro">**Hydro**</span> aura)