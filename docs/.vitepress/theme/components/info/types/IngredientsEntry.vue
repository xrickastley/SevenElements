<script lang="ts">
import { cloneVNode, defineComponent, h, isVNode, VNode, VNodeArrayChildren } from 'vue';
import Ingredient from '../../Ingredient.vue';

export default defineComponent({
	setup(_, { slots }) {
		const container = slots.default?.()[0] ?? null;

		if (!container || !container.children || !Array.isArray(container.children) || container.children.length < 1)
			throw new Error("The children of <IngredientsEntry> must contain at least 1 entry!");

		const children = container.children;

		if (children.some(child => !isVNode(child) || child.type !== Ingredient))
			throw new Error("The children of <IngredientsEntry> must all be of <Ingredient>!");

		return () => {
			const children: VNodeArrayChildren | null = slots.default?.()[0].children as VNodeArrayChildren ?? null;

			return h(
				'div',
				{ class: 'container' },
				h(
					'div', 
					{ class: 'inner' },
					children.map((node, index) => h('div', { class: 'slot', key: index }, cloneVNode(node as VNode)))
				)
			);
		};
	},
});
</script>

<style lang="css" scoped>
.container {
	padding: 0.5em 0 !important;
	border: 0px !important;
}

.container .inner {
	display: flex;
	flex-direction: row;
	justify-content: center;
	align-items: center;
	align-content: center;
	grid-column: span 3;
}

.slot {
	padding: 2px;
	background-image: url("./slot.png");
}
</style>