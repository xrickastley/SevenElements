# Item tag

An item [tag](https://minecraft.wiki/w/Tag_(Java_Edition)) is a group of [items](https://minecraft.wiki/w/Item). They are used when a [recipe](https://minecraft.wiki/w/Recipe) allows multiple different items as inputs and control many other gameplay features. See below for the use of each item tag. They can also be used when testing for item arguments in commands with `#<resource location>`, which succeeds if the item matches any of the items specified in the tag, and can be searched in the creative inventory by searching `#<resource location>`.

Item tags are stored under the folder `data/<namespace>/tags/item` of a [data pack](https://minecraft.wiki/w/Data_pack).

## List of tags

### heavy_weapon

Items with this tag are considered "Heavy Weapons", which can trigger the [Shatter](../elemental_reactions/Frozen.md#shatter) reaction without the need to deal <span class="geo">**Geo DMG**</span>.

<Treeview>
	<TreeviewEntry type="list" title="#seven-elements:heavy_weapon" keyCount=true>
		<a href="https://minecraft.wiki/w/Item_tag_(Java_Edition)#axes"><code>#minecraft:axes</code></a>
		<a href="https://minecraft.wiki/w/Item_tag_(Java_Edition)#pickaxes"><code>#minecraft:pickaxes</code></a>
		<code>minecraft:mace</code>
	</TreeviewEntry>
</Treeview>

### smithable/all

Items with this tag can be used in a [Smithing Table](https://minecraft.wiki/w/Smithing_Table) with an aligned [Elemental Attunement Smithing Template](../items/Elemental%20Attunement%20Smithing%20Template.md).

<Treeview>
	<TreeviewEntry type="list" title="#seven-elements:smithable/all" keyCount=true>
		<a href="#smithable/armor"><code>#seven-elements:#smithable/armor</code></a>
		<a href="#smithable/weapon"><code>#seven-elements:#smithable/weapon</code></a>
	</TreeviewEntry>
</Treeview>

### smithable/armor

Used in the [`#seven-elements:smithable/all`](#smithable/all) tag.

<Treeview>
	<TreeviewEntry type="list" title="#seven-elements:smithable/armor" keyCount=true>
		<a href="https://minecraft.wiki/w/Item_tag_(Java_Edition)#enchantable/armor"><code>#minecraft:enchantable/armor</code></a>
	</TreeviewEntry>
</Treeview>

### smithable/weapon

Items with this tag can be used in a [Smithing Table](https://minecraft.wiki/w/Smithing_Table) with an alignment template.

Used in the [`#seven-elements:smithable/all`](#smithable/all) tag.

<Treeview>
	<TreeviewEntry type="list" title="#seven-elements:smithable/weapon" keyCount=true>
		<a href="https://minecraft.wiki/w/Item_tag_(Java_Edition)#spears"><code>#minecraft:spears</code></a>
		<a href="https://minecraft.wiki/w/Item_tag_(Java_Edition)#enchantable/weapon"><code>#minecraft:enchantable/weapon</code></a>
		<code>minecraft:trident</code>
	</TreeviewEntry>
</Treeview>

### innate_infusion/pyro

Items with this tag innately have a **1U** <span class="pyro">**Pyro**</span> elemental infusion.

<Treeview>
	<TreeviewEntry type="list" title="#seven-elements:innate_infusion/pyro" keyCount=true>
	</TreeviewEntry>
</Treeview>

### innate_infusion/hydro

Items with this tag innately have a **1U** <span class="hydro">**Hydro**</span> elemental infusion.

<Treeview>
	<TreeviewEntry type="list" title="#seven-elements:innate_infusion/hydro" keyCount=true>
	</TreeviewEntry>
</Treeview>

### innate_infusion/anemo

Items with this tag innately have a **1U** <span class="anemo">**Anemo**</span> elemental infusion.

<Treeview>
	<TreeviewEntry type="list" title="#seven-elements:innate_infusion/anemo" keyCount=true>
	</TreeviewEntry>
</Treeview>

### innate_infusion/electro

Items with this tag innately have a **1U** <span class="electro">**Electro**</span> elemental infusion.

<Treeview>
	<TreeviewEntry type="list" title="#seven-elements:innate_infusion/electro" keyCount=true>
	</TreeviewEntry>
</Treeview>

### innate_infusion/dendro

Items with this tag innately have a **1U** <span class="dendro">**Dendro**</span> elemental infusion.

<Treeview>
	<TreeviewEntry type="list" title="#seven-elements:innate_infusion/dendro" keyCount=true>
	</TreeviewEntry>
</Treeview>

### innate_infusion/cryo

Items with this tag innately have a **1U** <span class="cryo">**Cryo**</span> elemental infusion.

<Treeview>
	<TreeviewEntry type="list" title="#seven-elements:innate_infusion/cryo" keyCount=true>
	</TreeviewEntry>
</Treeview>

### innate_infusion/geo

Items with this tag innately have a **1U** <span class="geo">**Geo**</span> elemental infusion.

<Treeview>
	<TreeviewEntry type="list" title="#seven-elements:innate_infusion/geo" keyCount=true>
	</TreeviewEntry>
</Treeview>