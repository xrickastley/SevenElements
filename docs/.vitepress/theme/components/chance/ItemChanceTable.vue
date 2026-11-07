<script lang="ts">
import { defineComponent, h, ref, Slot, Slots, Text } from 'vue';
import { withBase } from 'vitepress';

import StructureItemEntry from './StructureItemEntry.vue';

import Registries from '../../../src/wiki/registry/Registries.ts';

import Stream from '../../../src/wiki/util/Stream.ts';
import Identifier from '../../../src/wiki/util/Identifier.ts';
import LootFunction from '../../../src/wiki/objects/loot/LootFunction.ts';

export default defineComponent({
	setup(_, { slots }) {
		const children = slots.default?.() ?? [];

		if (children.some(child => child.type !== Text))
			throw new Error("The children of <ItemChanceTable> must all be plain text!");
			
		return () => h(
			`table`, [
				h(`thead`, [
					h(`tr`, [
						h(`th`, { colspan: 2, rowspan: 2 }, `Item`),
						h(`th`, { colspan: 12 }, `Quantity / Chance / Average`)
					]),
					h(`tr`, [
						h(`th`, { colspan: 3 }, `Default`),
						h(`th`, { colspan: 3 }, `Looting I`),
						h(`th`, { colspan: 3 }, `Looting II`),
						h(`th`, { colspan: 3 }, `Looting III`)
					])
				]),
				h(
					`tbody`,
					Stream.of(children)
						.flatMap(text => Stream.of((text.children as String).trim().split(/\s+/)))
						.map(id => Identifier.getCodec().parse(id))
						.map(id => Registries.ITEM.getOrThrow(id))
						.peek(item => {
							if (item.getLootFunction() == null)
								throw new Error(`The item ${Registries.ITEM.getId(item)} does not have a chance table!`);
						})
						.map(item => h(
							`tr`,
							[
								h(`td`,
									h(`img`, { src: item.getIcon() })
								),
								h(`td`, 
									h(`a`, { href: item.getLink() }, item.getName())
								),
								Stream
									.iterate(0, x => x < 4, x => x + 1)
									.mapMulti<ReturnType<typeof h>>((level, consumer) => {
										const lootFunction = item.getLootFunction() as LootFunction;

										const quantityObj = lootFunction.getQuantity(level);
										const quantity = quantityObj.min === quantityObj.max
											? `${quantityObj.max}`
											: `${quantityObj.min}–${quantityObj.max}`;
									
										consumer(h(`td`, quantity))
										consumer(h(`td`, `${(lootFunction.getChance(level) * 100).toFixed(2)}%`))
										consumer(h(`td`, Math.max(lootFunction.getAverage(level), 0.01).toFixed(2)))
									})
									.toArray()
							]
						))
						.toArray()
				)
			]
		);
	}
});
</script>

<style lang="css" scoped>
a {
	text-decoration: none;
}

table thead tr, table thead th {
	text-align: center;
}

table td {
	padding: 8px;
}

td:has(img), td:has(a) {
	padding: 4px 8px;
}

td > img {
	width: 32px;
	image-rendering: pixelated;
}
</style>