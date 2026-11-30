# Damage type tag

A damage type [tag](https://minecraft.wiki/w/Tag_(Java_Edition)) is a group of [damage types](https://minecraft.wiki/w/Damage_type). Damage type tags can be used when testing for damage type arguments with `#<resource location>`, which succeeds if the damage type matches any of the damage types specified in the tag.

Damage type tags are stored under the folder `data/<namespace>/tags/damage_type` of a [data pack](https://minecraft.wiki/w/Data_pack).

## List of tags

### elemental_reaction

This tag is not referenced by Seven Elements, but is meant to be representative of all the damage types of all elemental reactions in Seven Elements.

Used in the [`#seven-elements:prevents_cooldown_trigger`](#prevents_cooldown_trigger), [`#minecraft:bypasses_cooldown`](https://minecraft.wiki/w/Damage_type_tag_(Java_Edition)#bypasses_cooldown), [`#minecraft:bypasses_shield`](https://minecraft.wiki/w/Damage_type_tag_(Java_Edition)#bypasses_shield), [`#minecraft:bypasses_wolf_armor`](https://minecraft.wiki/w/Damage_type_tag_(Java_Edition)#bypasses_wolf_armor), [`#minecraft:no_impact`](https://minecraft.wiki/w/Damage_type_tag_(Java_Edition)#no_impact), and [`#minecraft:no_knockback`](https://minecraft.wiki/w/Damage_type_tag_(Java_Edition)#no_knockback)
tags.

<Treeview>
	<TreeviewEntry type="list" title="#seven-elements:elemental_reaction" keyCount=true>
		<code>seven-elements:burning</code>
		<code>seven-elements:dendro_core</code>
		<code>seven-elements:electro-charged</code>
		<code>seven-elements:overloaded</code>
		<code>seven-elements:shatter</code>
		<code>seven-elements:superconduct</code>
		<code>seven-elements:swirl</code>
	</TreeviewEntry>
</Treeview>

### is_blunt

Damage from these types are considered as **Blunt attacks**, which trigger the [Shatter](../elemental_reactions/Frozen.md#shatter) elemental reaction.

<Treeview>
	<TreeviewEntry type="list" title="#seven-elements:is_blunt" keyCount=true>
		<code>#seven-elements:overloaded</code>
	</TreeviewEntry>
</Treeview>

### prevents_cooldown_trigger

Damage from these types will **not** trigger the damage cooldown, also known as the [Invulnerability timer](https://minecraft.wiki/w/Damage#Invulnerability_timer).

<Treeview>
	<TreeviewEntry type="list" title="#seven-elements:prevents_cooldown_trigger" keyCount=true>
		<a href="#elemental_reaction"><code>#seven-elements:elemental_reaction</code></a>
	</TreeviewEntry>
</Treeview>

### elemental_damage/pyro

Damage from these types will apply **1U** <span class="pyro">**Pyro**</span> with the tag `seven-elements:damage_infusion` if no previous elemental infusion exists or if the damage being dealt is **Physical**.

<Treeview>
	<TreeviewEntry type="list" title="#seven-elements:elemental_damage/pyro" keyCount=true>
		<a href="https://minecraft.wiki/w/Damage_type_tag_(Java_Edition)#is_fire"><code>#minecraft:is_fire</code></a>
		<code>minecraft:explosion</code>
		<code>minecraft:player_explosion</code>
		<code>seven-elements:burning</code>
		<code>seven-elements:overloaded</code>
	</TreeviewEntry>
</Treeview>

### elemental_damage/hydro

Damage from these types will apply **1U** <span class="hydro">**Hydro**</span> with the tag `seven-elements:damage_infusion` if no previous elemental infusion exists or if the damage being dealt is **Physical**.

<Treeview>
	<TreeviewEntry type="list" title="#seven-elements:elemental_damage/hydro" keyCount=true>
		<code>minecraft:drown</code>
	</TreeviewEntry>
</Treeview>

### elemental_damage/anemo

Damage from these types will apply **1U** <span class="anemo">**Anemo**</span> with the tag `seven-elements:damage_infusion` if no previous elemental infusion exists or if the damage being dealt is **Physical**.

<Treeview>
	<TreeviewEntry type="list" title="#seven-elements:elemental_damage/anemo" keyCount=true>
		<code>seven-elements:swirl</code>
	</TreeviewEntry>
</Treeview>

### elemental_damage/electro

Damage from these types will apply **1U** <span class="electro">**Electro**</span> with the tag `seven-elements:damage_infusion` if no previous elemental infusion exists or if the damage being dealt is **Physical**.

<Treeview>
	<TreeviewEntry type="list" title="#seven-elements:elemental_damage/electro" keyCount=true>
		<a href="https://minecraft.wiki/w/Damage_type_tag_(Java_Edition)#is_lightning"><code>#minecraft:is_lightning</code></a>
		<code>seven-elements:electro-charged</code>
	</TreeviewEntry>
</Treeview>

### elemental_damage/dendro

Damage from these types will apply **1U** <span class="dendro">**Dendro**</span> with the tag `seven-elements:damage_infusion` if no previous elemental infusion exists or if the damage being dealt is **Physical**.

<Treeview>
	<TreeviewEntry type="list" title="#seven-elements:elemental_damage/dendro" keyCount=true>
		<code>seven-elements:dendro_core</code>
	</TreeviewEntry>
</Treeview>

### elemental_damage/cryo

Damage from these types will apply **1U** <span class="cryo">**Cryo**</span> with the tag `seven-elements:damage_infusion` if no previous elemental infusion exists or if the damage being dealt is **Physical**.

<Treeview>
	<TreeviewEntry type="list" title="#seven-elements:elemental_damage/cryo" keyCount=true>
		<code>minecraft:freeze</code>
		<code>seven-elements:superconduct</code>
	</TreeviewEntry>
</Treeview>

### elemental_damage/geo

Damage from these types will apply **1U** <span class="geo">**Geo**</span> with the tag `seven-elements:damage_infusion` if no previous elemental infusion exists or if the damage being dealt is **Physical**.

<Treeview>
	<TreeviewEntry type="list" title="#seven-elements:elemental_damage/geo" keyCount=true>
		<code>seven-elements:moondrift_rock</code>
	</TreeviewEntry>
</Treeview>