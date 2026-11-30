---
prev:
    text: 'Elemental Reactions'
    link: '/guide/elements/Elemental_Reactions'
---

# Lunar-Crystallize

<Infobox imageSrc="https://static.wikia.nocookie.net/gensin-impact/images/c/c9/Icon_Tutorial_Lunar-Crystallize.png" />

**Lunar-Crystallize** is the Lunar Reaction triggered when <span class="geo">**Geo**</span> is applied onto an entity already affected by <span class="hydro">**Hydro**</span>, replacing <span class="hydro">**Hydro**</span> [Crystallize](./Crystallize.md) when at least one of the elements involved has the [Moonsign](../elemental_attributes/Moonsign.md) elemental attribute.

After triggering a Lunar-Crystallize reaction, three Moondrifts will spawn nearby. After a certain number of Lunar-Crystallize triggers on the field, the Moondrifts will resonate and unleash **Moondrift Harmony**, each launching a projectile that hones in on nearby entities and deals <span class="geo">**Geo DMG**</span>.

<TableOfContents/>

## Damage

::: note
*See also: [Damage § Special Reaction Damage](../misc/Damage.md#special-reaction-damage)*
:::

When Lunar-Crystallize is triggered, three Moondrifts will be created around the target. While a Moondrift is on the field, every third Lunar-Crystallize reaction will cause Moondrifts to resonate and initiate Moondrift Harmony, each firing a projectile that tracks the target Lunar-Crystallize was most recently triggered on to deal Moonsign-aligned <span class="geo">**Geo DMG**</span>.

Only a single set of three Moondrifts can exist in a radius of 32m at a time; if a Lunar-Crystallize reaction is triggered outside of the Moondrifts's range of 12m, a new set of three Moondrifts will appear at the target location while the previous set of three Moondrifts will disappear.

## Preview

<custom-video src="../.media/elemental_reactions/lunar-crystallize.mp4" controls />

## Data values

Reaction Coefficient: **1.6**  
Reaction ID: `seven-elements:lunar-crystallize/hydro`