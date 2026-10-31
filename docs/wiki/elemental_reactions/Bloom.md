---
outline: [1, 3]
prev:
    text: 'Elemental Reactions'
    link: '/guide/elements/Elemental_Reactions'
---

# Bloom

<Infobox image="https://static.wikia.nocookie.net/gensin-impact/images/a/af/Reaction_Bloom.png">
	<InfoEntry type="seven-elements:description">Elements that trigger Bloom <br> (Hydro and Dendro)</InfoEntry>
</Infobox>

Bloom is the [Elemental Reaction](../../guide/elements/Elemental%20Reactions.md) triggered when <span class="dendro">**Dendro**</span> is applied onto an entity already affected by <span class="hydro">**Hydro**</span> or vice versa.

This reaction produces a Dendro Core, which stays on the field for up to 6 seconds. Only 5 Dendro Cores can exist at a time in a **64m** radius, and producing more than 5 Dendro Cores will cause the oldest one to explode immediately.

## Dendro Core

Once a Dendro Core's duration expires, it explodes, dealing <span class="dendro">**AoE Dendro DMG**</span> in a **5m** radius to all entities.

<div align="center">
	<video width="75%" height="auto" controls>
		<source src="../.media/elemental_reactions/bloom.mp4" type="video/mp4">
		Your browser does not support the video tag.
	</video>
</div>

When it receives <span class="pyro">**Pyro DMG**</span> or <span class="electro">**Electro DMG**</span>, the [Hyperbloom](#hyperbloom) and [Burgeon](#burgeon) Elemental Reactions can be triggered on the Dendro Core.

DMG dealt to the "owners" of all Bloom-related reactions will always be **2%** of the original DMG dealt.

An entity is considered to have "owned" the core if they triggered: 
- the [Bloom](#bloom) reaction responsible for the Dendro Core or, 
- the secondary [Hyperbloom](#hyperbloom)/[Burgeon](#burgeon) reaction. 

A Dendro Core may have multiple entities as its owner, but its DMG will be attributed to the most recent owner.

## Internal Data

Reaction Multiplier: **2**  
Reaction ID(s): 

- `seven-elements:bloom_dendro` (triggered if <span class="dendro">**Dendro**</span> was applied on a <span class="hydro">**Hydro**</span> aura)
- `seven-elements:bloom_hydro` (triggered if <span class="hydro">**Hydro**</span> was applied on a <span class="dendro">**Dendro**</span> aura)
- `seven-elements:bloom_quicken` (triggered if <span class="hydro">**Hydro**</span> was applied on a <span class="quicken">**Quicken**</span> aura)

<div><br></div><hr>

# Hyperbloom
<sup>&nbsp; &nbsp; < [Elemental Reactions](../../guide/elements/Elemental%20Reactions.md)</sup>

Hyperbloom is the [Elemental Reaction](../../guide/elements/Elemental%20Reactions.md) triggered on a [Dendro Core](#dendro-core) when it receives <span class="electro">**Electro DMG**</span>.

This reaction transforms the Dendro Core into a Sprawling Shot that homes in on the closest enemy within a **24m** radius, dealing increased <span class="dendro">**AoE Dendro DMG**</span> in a **1m** radius. If no enemy can be found, it shoots up and disappears shortly after.

<div align="center">
	<video width="75%" height="auto" controls>
		<source src="../.media/elemental_reactions/hyperbloom.mp4" type="video/mp4">
		Your browser does not support the video tag.
	</video>
</div>

## Internal Data

Reaction Multiplier: **3**  
Reaction ID: `seven-elements:hyperbloom`

<div><br></div><hr>

# Burgeon
<sup>&nbsp; &nbsp; < [Elemental Reactions](../../guide/elements/Elemental%20Reactions.md)</sup>

Burgeon is the [Elemental Reaction](../../guide/elements/Elemental%20Reactions.md) triggered on a [Dendro Core](#dendro-core) when it receives <span class="pyro">**Pyro DMG**</span>.

This reaction prematurely explodes the Dendro Core, dealing increased <span class="dendro">**AoE Dendro DMG**</span> in a **5m** radius.

<div align="center">
	<video width="75%" height="auto" controls>
		<source src="../.media/elemental_reactions/burgeon.mp4" type="video/mp4">
		Your browser does not support the video tag.
	</video>
</div>

## Internal Data

Reaction Multiplier: **3**  
Reaction ID: `seven-elements:burgeon`