<script setup lang="ts">
import Item from '../../../../src/wiki/objects/Item';
import Registries from '../../../../src/wiki/registry/Registries';
import EnumResolvers from '../../../../src/wiki/util/EnumResolvers';
import EnumHelper from '../../../../src/wiki/util/helpers/EnumHelper';
import Identifier from '../../../../src/wiki/util/Identifier';

const props = defineProps<{
	rarity?: string;
	item?: string;
}>();

const rarity = (props.rarity ? EnumHelper.enumValueOf(Item.Rarity, props.rarity) : null)
	?? (props.item ? Registries.ITEM.getOrThrow(Identifier.getCodec().parse(props.item)).getRarity() : null);

if (!rarity && props.rarity)
	throw new Error(`Invalid rarity type: ${props.rarity}!`);

const rarityClass = rarity ? EnumResolvers.getRarityFormat(rarity) : ``;
const rarityName = rarity ? EnumResolvers.getRarityName(rarity) : ``;
</script>

<template>
	<div class="container">
		<a href="https://minecraft.wiki/w/Rarity"><h3>Rarity tier</h3></a>
		<div class="inner">
			<span :class="rarityClass" class="block"></span>
			{{ rarityName }}
		</div>
	</div>
</template>

<style lang="css" scoped>
h3 {
	font-size: 13px;
	line-height: 1.5;
	padding: 0 !important;
	margin: 0;
}

.container .inner {
	display: flex;
	align-items: center;
	font-size: 14px;
	grid-column: span 2;
	gap: 0.25em;
}

.block {
	display: inline-block;
	background-color: currentColor;
	border: 1px solid #888;
	border-radius: 0.3em;
	color: transparent;
	width: 1em;
	height: 1em;
}
</style>