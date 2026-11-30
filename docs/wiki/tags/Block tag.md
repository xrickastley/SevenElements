# Block tag

A block [tag](https://minecraft.wiki/w/Tag_(Java_Edition)) is a group of [blocks](https://minecraft.wiki/w/Block). They are used in [advancement](https://minecraft.wiki/w/Advancement) and [world generation](https://minecraft.wiki/w/World_generation) files to determine which block types meet a condition. Some block tags enable special behavior for the contained blocks. They can also be used when testing for block arguments in commands with `#<resource location>`, which succeeds if the block matches any of the blocks specified in the tag.

Block tags are stored under the folder `data/<namespace>/tags/block` of a [data pack](https://minecraft.wiki/w/Data_pack).

## List of tags

### progresses_dendro_attunement

**Special behavior:** Players breaking blocks with this tag will progress the <span class="dendro">**Dendro**</span> alignment for the [Elemental Attunement Smithing Template](../items/Elemental%20Attunement%20Smithing%20Template.md).

<Treeview>
	<TreeviewEntry type="list" title="#seven-elements:progresses_dendro_attunement" keyCount=true>
		<a href="https://minecraft.wiki/w/Block_tag_(Java_Edition)#bee_growables"><code>#minecraft:bee_growables</code></a>
		<a href="https://minecraft.wiki/w/Block_tag_(Java_Edition)#flowers"><code>#minecraft:flowers</code></a>
		<a href="https://minecraft.wiki/w/Block_tag_(Java_Edition)#leaves"><code>#minecraft:leaves</code></a>
		<a href="https://minecraft.wiki/w/Block_tag_(Java_Edition)#saplings"><code>#minecraft:saplings</code></a>
		<code>minecraft:moss_block</code>
	</TreeviewEntry>
</Treeview>

### progresses_geo_attunement

**Special behavior:** Players being suffocated by blocks with this tag will progress the <span class="geo">**Geo**</span> alignment for the [Elemental Attunement Smithing Template](../items/Elemental%20Attunement%20Smithing%20Template.md).

<Treeview>
	<TreeviewEntry type="list" title="#seven-elements:progresses_geo_attunement" keyCount=true>
		<a href="https://minecraft.wiki/w/Block_tag_(Java_Edition)#base_stone_overworld"><code>#minecraft:base_stone_overworld</code></a>
		<code>minecraft:deepslate_coal_ore</code>
		<code>minecraft:deepslate_copper_ore</code>
		<code>minecraft:deepslate_diamond_ore</code>
		<code>minecraft:deepslate_emerald_ore</code>
		<code>minecraft:deepslate_gold_ore</code>
		<code>minecraft:deepslate_iron_ore</code>
		<code>minecraft:deepslate_lapis_ore</code>
		<code>minecraft:deepslate_redstone_ore</code>
	</TreeviewEntry>
</Treeview>