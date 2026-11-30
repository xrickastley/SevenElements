---
prev:
    text: 'Elemental Reactions'
    link: '/guide/elements/Elemental_Reactions'
---

# Lunar-Bloom

<Infobox imageSrc="https://static.wikia.nocookie.net/gensin-impact/images/6/6c/Icon_Tutorial_Lunar-Bloom.png" />

**Lunar-Bloom** is the Lunar Reaction triggered when <span class="dendro">**Dendro**</span> is applied onto an entity already affected by <span class="hydro">**Hydro**</span> or vice versa, replacing [Bloom](./Bloom.md) when at least one of the elements involved has the [Moonsign](../elemental_attributes/Moonsign.md) elemental attribute.

After triggering a Lunar-Bloom reaction, all entities who participated in the reaction are granted a Verdant Dew in addition to spawning a [Dendro Core](./Bloom.md#dendro-core). Verdant Dew can be consumed by hitting a Dendro Core to deal <span class="dendro">**Lunar-Bloom DMG**</span>.

<TableOfContents/>

## Damage

Lunar-Bloom does no DMG on its own. In Seven Elements, the only way to deal Lunar-Bloom DMG is through Moonfruit Cores.

### Verdant Dew

When Lunar-Bloom is triggered, all entities who participated in the reaction will gain 1 Verdant Dew every 2.5s for 2.5s. Each entity can have up to 3 Verdant Dew at a time, and when Lunar-Bloom is triggered again while the entity is gaining Verdant Dew, the duration will be reset.

Verdant Dew lasts indefinitely and persists through dimensions and play sessions. However, it does not persist upon death.

## Moonfruit Core

<Infobox title="Moonfruit Core" imageSrc="../.media/elemental_reactions/moonfruit_core.png" height="160px" />

When a [Dendro Core](./Bloom.md#dendro-core) is hit with a direct Moonsign-aligned element by an entity with Verdant Dew, a single Verdant Dew is consumed and the Dendro Core is transformed into a **Moonfruit Core**.

Moonfruit Cores share the same attributes with Dendro Cores. However, all damage dealt by Moonfruit Cores are also considered <span class="dendro">**Lunar-Bloom DMG**</span> and instead, will be based on all entities that participated in the reaction. This effect also applies to Sprawling Shots generated from Moonfruit Cores.

### Damage

::: note
*See also: [Damage § Special Reaction Damage](../misc/Damage.md#special-reaction-damage)*
:::

When a Moonfruit Core deals damage, it is considered <span class="dendro">**Lunar-Bloom DMG**</span>, and the reaction that triggered it is considered a Lunar Reaction.

This means that the <span class="dendro">**Lunar-Bloom DMG**</span> dealt by Moonfruit Cores are calculated through [Indirect Special Reaction Damage](../misc/Damage.md#indirect), with the $\text{Base Reaction Coefficient}$ based on the reaction that dealt the DMG, which is either [Bloom](./Bloom.md), [Hyperbloom](./Bloom.md#dendro-core) or [Burgeon](./Bloom.md#dendro-core).

## Preview

<custom-video src="../.media/elemental_reactions/lunar-bloom.mp4" controls />

## Data values

Reaction Coefficient: **1**  
Reaction ID(s):

- `seven-elements:lunar-bloom/dendro` (triggered if <span class="dendro">**Dendro**</span> was applied on a <span class="hydro">**Hydro**</span> aura)
- `seven-elements:lunar-bloom/hydro` (triggered if <span class="hydro">**Hydro**</span> was applied on a <span class="dendro">**Dendro**</span> aura)
- `seven-elements:lunar-bloom/quicken` (triggered if <span class="hydro">**Hydro**</span> was applied on a <span class="quicken">**Quicken**</span> aura)