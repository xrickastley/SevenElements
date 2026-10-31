---
prev:
    text: 'Elemental Reactions'
    link: '/guide/elements/Elemental_Reactions'
---

# Melt

<Infobox image="https://static.wikia.nocookie.net/gensin-impact/images/4/4a/Reaction_Melt.png">
	<InfoEntry type="seven-elements:description">Elements that trigger Melt <br> (Cryo and Pyro)</InfoEntry>
</Infobox>

Melt is the [Elemental Reaction](../../guide/elements/Elemental%20Reactions.md) triggered when <span class="pyro">**Pyro**</span> is applied onto an entity already affected by <span class="cryo">**Cryo**</span> or vice versa.

This reaction increases the damage of the <span class="pyro">**Pyro**</span> or <span class="cryo">**Cryo**</span> attack that triggered the reaction. If the reaction is triggered by a <span class="cryo">**Cryo**</span> attack, the damage is multiplied by **1.5**; If the reaction is triggered by a <span class="pyro">**Pyro**</span> attack, the damage is multiplied by **2**.

<div align="center">
	<video width="75%" height="auto" controls>
		<source src="../.media/elemental_reactions/melt.mp4" type="video/mp4">
		Your browser does not support the video tag.
	</video>
</div>

## Internal Data
  
Reaction ID(s):

- `seven-elements:melt_cryo` (triggered if <span class="cryo">**Cryo**</span> was applied on a <span class="pyro">**Pyro**</span> aura)
- `seven-elements:melt_pyro-cryo` (triggered if <span class="pyro">**Pyro**</span> was applied on a <span class="cryo">**Cryo**</span> aura)
- `seven-elements:melt_pyro-frozen` (triggered if <span class="pyro">**Pyro**</span> was applied on a <span class="cryo">**Freeze**</span> aura)