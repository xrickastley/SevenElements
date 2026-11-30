---
prev:
    text: 'Elemental Reactions'
    link: '/guide/elements/Elemental_Reactions'
---

# Lunar-Charged

<Infobox imageSrc="https://static.wikia.nocookie.net/gensin-impact/images/0/00/Icon_Tutorial_Lunar-Charged.png" />

**Lunar-Charged** is the Lunar Reaction triggered when <span class="electro">**Electro**</span> is applied onto an entity already affected by <span class="hydro">**Hydro**</span> or vice versa, replacing [Electro-Charged](./Electro-Charged.md) when at least one of the elements involved has the [Moonsign](../elemental_attributes/Moonsign.md) elemental attribute.

After triggering a Lunar-Charged reaction, a thundercloud will appear, periodically dealing Moonsign-aligned <span class="electro">**Electro DMG**</span> to nearby entities affected by both <span class="hydro">**Hydro**</span> and <span class="electro">**Electro**</span>.

<TableOfContents/>

## Damage

::: note
*See also: [Damage § Special Reaction Damage](../misc/Damage.md#special-reaction-damage)*
:::

Once created, thunderclouds will periodically deal Moonsign-aligned <span class="electro">**Electro DMG**</span> to all nearby entities affected by both <span class="hydro">**Hydro**</span> and <span class="electro">**Electro**</span> within **5 m** every 2s. If the entity has not taken Lunar-Charged DMG in the last 2s and is affected by <span class="hydro">**Hydro**</span> or <span class="electro">**Electro**</span>, the thundercloud will immediately deal DMG to them as soon as the other aura is applied to them.

When thunderclouds deal damage to entities, it consumes 0.4 GU from both <span class="hydro">**Hydro**</span> and <span class="electro">**Electro**</span> auras simultaneously. Lunar-Charged also uses the same damage type as Electro-Charged.

Thunderclouds will try to position themselves to the nearest valid target within a 12m radius. After being created by a Lunar-Charged reaction, they will last for 6s before disappearing. If another Lunar-Charged reaction is triggered, this duration is reset. 

Only one thundercloud can exist in a radius of 32m at a time; if a Lunar-Charged reaction is triggered outside of a thundercloud's range of 12m, a new thundercloud will appear at the target location while the previous thundercloud will disappear. If two thunderclouds come into range of each other, the oldest thundercloud will disappear.

## Preview

<custom-video src="../.media/elemental_reactions/lunar-charged.mp4" controls />

## Data values

Reaction Coefficient: **3**  
Reaction ID: `seven-elements:lunar-charged`