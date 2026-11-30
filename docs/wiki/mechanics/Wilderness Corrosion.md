# Wilderness Corrosion

<Infobox title="Wilderness Corrosion" imageSrc="../.media/mechanics/wilderness_zombie.png" height="384px">
	<InfoEntry type="seven-elements:description">
		A <a href="https://minecraft.wiki/w/Zombie">Zombie</a> afflicted with Wilderness Corrosion.
	</InfoEntry>
</Infobox>

<b>Wilderness Corrosion</b> is an in-game event that affects and empowers certain mobs during a full moon.

<TableOfContents/>

## Overview

On a full moon, certain mobs exposed to the moonlight may be affected by Wilderness Corrosion, turning them into **Wilderness** mobs, reducing their speed while also increasing their Max Health and Attack Damage.

Wilderness mobs, upon being reduced to 0 health, will not be killed, but instead, enter the **Moonlight Purification** state for some time. Additionally, they will lose a portion of their Max Health and another extra portion of Max Health for each additional time the Moonlight Purification state has been entered in this way.
	
During the Moonlight Purification state, damage dealt to the target will decrease its Max Health by a portion of the damage taken as a percentage of its original Max Health, and if the damage taken is considered Lunar Reaction DMG, the aforementioned portion of damage taken is increased. When the target's Max Health reaches 1 and its health is 0, it will be killed.
	
When a Lunar Reaction is triggered on the target, or if they receive Lunar Reaction DMG outside the Moonlight Purification state, it immediately enters the Moonlight Purification state.
	
All Wilderness mobs, on top of their normal loot, have a chance of dropping a [Moonsign Elemental Alignment](../items/Moonsign%20Elemental%20Alignment.md) and a [Teardrop of the Moon](../items/Teardrop%20of%20the%20Moon.md).

## Mechanics

During a full moon, specific naturally spawning mobs exposed to the sky have a 2.5% chance to be affected by Wilderness Corrosion, turning them into Wilderness mobs, indicated by purple flame particles on them.

All wilderness mobs have their max health doubled and their attack damage increased by 25%, but their speed is decreased by 25%.

Upon being reduced to 0 health, Wilderness mobs will not be killed, but instead, enter the [Moonlight Purification](#moonlight-purification) state for 10 seconds. Additionally, they will lose 10% Max Health + 8% Max Health for each additional time the Moonlight Purification state has been entered in this way.

### Moonlight Purification

During the Moonlight Purification state, indicated by the moon particles along with the purple flame particles, all damage dealt to the mob will decrease its Max Health by 65% of the damage taken as a percentage of its original Max Health, inclusive of Wilderness Corrosion.

If the damage taken is considered Lunar Reaction DMG, the aforementioned effect increases to 100% of the damage taken as a percentage of its original Max Health instead. 

For example, when a mob takes 25 damage and their Max Health inclusive of Wilderness Corrosion is 40 HP, their Max Health is reduced by 65% of that 25 damage as a percentage of its original Max Health, or 40 HP, giving a Max Health reduction of around 40.6%.

$$\frac{0.65 \times \text{Damage}}{\text{Max Health}} = 0.40625$$

If the 25 damage is considered Lunar Reaction DMG, their Max Health is instead reduced by 100% of that 25 damage as a percentage of its original Max Health, or 40 HP, giving a Max Health reduction of around 62.5%.

$$\frac{1.00 \times \text{Damage}}{\text{Max Health}} = 0.625$$

When the mob's Max Health reaches 1 and its health is 0, it will be killed.

### Epitomy of the Moon

When a Lunar Reaction is triggered on a Wilderness mob, or if a Wilderness mob receives Lunar Reaction DMG outside of the Moonlight Purification state, Epitomy of the Moon is triggered, forcing the mob to immediately enter the Moonlight Purification state.

When a mob enters the Moonlight Purification state in this way, it will not receive the 10% Max Health reduction or the additional 8% Max Health reduction every time the Moonlight Purification state has been entered.

Additionally, entering the Moonlight Purification state through this method will not be considered towards the additional 8% Max Health reduction per trigger of the Moonlight Purification state.

## Drops

<ItemChanceTable>
	seven-elements:teardrop_of_the_moon
	seven-elements:moonsign_elemental_alignment
</ItemChanceTable>