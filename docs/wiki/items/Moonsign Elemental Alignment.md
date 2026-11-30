# Moonsign Elemental Alignment

<Infobox imageId="seven-elements:textures/item/moonsign_elemental_alignment.png" class="infobox-image small">
	<InfoEntry type="seven-elements:ingredients">
		<Ingredient id="seven-elements:moonsign_elemental_alignment" slotId=0 />
	</InfoEntry>
	<InfoEntry type="seven-elements:rarity" item="seven-elements:moonsign_elemental_alignment" />
</Infobox>

A **moonsign elemental alignment** is a type of [smithing template](https://minecraft.wiki/w/Smithing_Template) used in smithing tables to add the [Moonsign](../elemental_attributes/Moonsign.md) elemental attribute to weapons. It is consumed when used, but can be duplicated using an existing template, an [elemental attunement smithing template](./Elemental%20Attunement%20Smithing%20Template.md) and a [teardrop of the moon](./Teardrop%20of%20the%20Moon.md).

<TableOfContents/>

## Obtaining

A moonsign elemental alignment can be obtained by killing a [wilderness](../mechanics/Wilderness%20Corrosion.md) mob. Once obtained, it can be duplicated using the crafting recipe below.

### Cloning

<br>
<CraftingRecipe>
	<Ingredient id="seven-elements:moonsign_elemental_alignment" slotId=2 />
	<Ingredient id="seven-elements:elemental_attunement_smithing_template" slotId=5 />
	<Ingredient id="seven-elements:teardrop_of_the_moon" slotId=8 />
	<Ingredient id="seven-elements:moonsign_elemental_alignment" count=2 slotId=0 />
</CraftingRecipe>

### Mob loot

Any [wilderness](../mechanics/Wilderness%20Corrosion.md) mob have a 2.5% (^1^/~40~) chance of dropping a moonsign elemental enhancement when killed by a player or tamed [wolf](https://minecraft.wiki/w/Wolf). This is increased by 1% (^1^/~100~) per level of looting. This gives a moonsign elemental enhancement the following chances of dropping:
- ^1^/~40~ (about 2.5%)
- ^7^/~200~ (about 3.5%) with Looting I
- ^9^/~200~ (about 4.5%) with Looting II
- ^11^/~200~ (about 5.5%) with Looting III

## Usage

### Crafting ingredient

It is an ingredient in its own recipe, making it possible to craft copies after the initial item is obtained.

<CraftingRecipe>
	<Ingredient id="seven-elements:moonsign_elemental_alignment" slotId=2 />
	<Ingredient id="seven-elements:elemental_attunement_smithing_template" slotId=5 />
	<Ingredient id="seven-elements:teardrop_of_the_moon" slotId=8 />
	<Ingredient id="seven-elements:moonsign_elemental_alignment" count=2 slotId=0 />
</CraftingRecipe>

### Smithing ingredient

Using the smithing table, the moonsign elemental alignment can be applied to weapons and tools, using a teardrop of the moon.

<MultiRecipe>
	<SmithingRecipe>
		<Ingredient id="minecraft:mace" slotId=1></Ingredient>
		<Ingredient id="seven-elements:moonsign_elemental_alignment" slotId=2></Ingredient>
		<Ingredient id="seven-elements:teardrop_of_the_moon" slotId=3></Ingredient>
		<Ingredient id="seven-elements:special/mace_moonsign_aligned" slotId=0></Ingredient>
	</SmithingRecipe>
	<SmithingRecipe>
		<Ingredient id="seven-elements:special/mace_electro_infused" slotId=1></Ingredient>
		<Ingredient id="seven-elements:moonsign_elemental_alignment" slotId=2></Ingredient>
		<Ingredient id="seven-elements:teardrop_of_the_moon" slotId=3></Ingredient>
		<Ingredient id="seven-elements:special/mace_moonsign_electro_infused" slotId=0></Ingredient>
	</SmithingRecipe>
	<SmithingRecipe>
		<Ingredient id="seven-elements:special/mace_electro_attuned" slotId=1></Ingredient>
		<Ingredient id="seven-elements:moonsign_elemental_alignment" slotId=2></Ingredient>
		<Ingredient id="seven-elements:teardrop_of_the_moon" slotId=3></Ingredient>
		<Ingredient id="seven-elements:special/mace_moonsign_electro_attuned" slotId=0></Ingredient>
	</SmithingRecipe>
	<SmithingRecipe>
		<Ingredient id="seven-elements:special/mace_dendro_infused" slotId=1></Ingredient>
		<Ingredient id="seven-elements:moonsign_elemental_alignment" slotId=2></Ingredient>
		<Ingredient id="seven-elements:teardrop_of_the_moon" slotId=3></Ingredient>
		<Ingredient id="seven-elements:special/mace_moonsign_dendro_infused" slotId=0></Ingredient>
	</SmithingRecipe>
	<SmithingRecipe>
		<Ingredient id="seven-elements:special/mace_dendro_attuned" slotId=1></Ingredient>
		<Ingredient id="seven-elements:moonsign_elemental_alignment" slotId=2></Ingredient>
		<Ingredient id="seven-elements:teardrop_of_the_moon" slotId=3></Ingredient>
		<Ingredient id="seven-elements:special/mace_moonsign_dendro_attuned" slotId=0></Ingredient>
	</SmithingRecipe>
	<SmithingRecipe>
		<Ingredient id="seven-elements:special/mace_geo_infused" slotId=1></Ingredient>
		<Ingredient id="seven-elements:moonsign_elemental_alignment" slotId=2></Ingredient>
		<Ingredient id="seven-elements:teardrop_of_the_moon" slotId=3></Ingredient>
		<Ingredient id="seven-elements:special/mace_moonsign_geo_infused" slotId=0></Ingredient>
	</SmithingRecipe>
	<SmithingRecipe>
		<Ingredient id="seven-elements:special/mace_geo_attuned" slotId=1></Ingredient>
		<Ingredient id="seven-elements:moonsign_elemental_alignment" slotId=2></Ingredient>
		<Ingredient id="seven-elements:teardrop_of_the_moon" slotId=3></Ingredient>
		<Ingredient id="seven-elements:special/mace_moonsign_geo_attuned" slotId=0></Ingredient>
	</SmithingRecipe>
</MultiRecipe>