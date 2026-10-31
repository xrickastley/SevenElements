<script lang="ts">
import { defineComponent, h, onMounted, Ref, ref, VNode, vShow, watch, withDirectives } from 'vue';
import { useData, Header } from 'vitepress';

function generateHeaderContents(headers: Header[], widthRef: Ref<number | null>, prepend: string = ``): VNode {
	return h(
		`ul`,
		!prepend
			? {
				ref: e => {
					if (!(e instanceof HTMLElement))
						return;

					const newWidth = e.getBoundingClientRect().width;

					if (e && (!widthRef.value || widthRef.value < newWidth))
						widthRef.value = newWidth;
				}
			}
			: {},
		headers.map((header, index) => h(
			`li`,
			[
				h(
					`a`,
					{ href: header.link },
					[
						h(`span`, { class: "index" }, `${prepend}${index + 1}.`),
						h(`span`, { class: "title" }, header.title)
					]
				),
				generateHeaderContents(header.children, widthRef, `${prepend}${index + 1}.`)
			]
		))
	)
}

export default defineComponent({
	setup() {
		const STORAGE_KEY = `hide_contents`;

		const pageData = useData();
		const width: Ref<number | null> = ref(null);		
		const hidden = ref(false);

		onMounted(() => {
			const saved = localStorage.getItem(STORAGE_KEY);
		
			if (saved != null)
				hidden.value = saved === `true`;
		})

		watch(hidden, value => localStorage.setItem(STORAGE_KEY, String(value)));

		return () => h(
			`div`,
			{ class: "toc" },
			[
				h(
					`div`,
					{ class: "heading", style: hidden.value && width.value ? { 'min-width': `${width.value}px` } : undefined },
					[
						h(`span`, [
							// heroicons.com / list-bullet
							h(
								`svg`,
								{
									xmlns: "http://www.w3.org/2000/svg",
									fill: "none",
									viewBox: "0 0 24 24",
									'stroke-width': "1.5",
									stroke: "currentColor",
									width: 20
								},
								h(
									`path`,
									{
										'stroke-linecap': "round",
										'stroke-linejoin': "round",
										d: "M8.25 6.75h12M8.25 12h12m-12 5.25h12M3.75 6.75h.007v.008H3.75V6.75Zm.375 0a.375.375 0 1 1-.75 0 .375.375 0 0 1 .75 0ZM3.75 12h.007v.008H3.75V12Zm.375 0a.375.375 0 1 1-.75 0 .375.375 0 0 1 .75 0Zm-.375 5.25h.007v.008H3.75v-.008Zm.375 0a.375.375 0 1 1-.75 0 .375.375 0 0 1 .75 0Z"
									}
								)
							),
							"Contents"
						]),
						h(`button`, { onClick: () => hidden.value = !hidden.value }, [
							`[`, h(`a`, hidden.value ? `show` : `hide`), `]`
						])
					]
				),
				withDirectives(
					generateHeaderContents(pageData.page.value.headers, width),
					[[vShow, !hidden.value]]
				)
			]
		);
	}
});
</script>

<style lang="css" scoped>
.toc {
	border: 1px solid var(--vp-c-border);
	border-radius: 5px;
	width: fit-content;
	max-width: 60%;
}

.toc .heading {
	display: flex;
	justify-content: space-between;
	align-items: center;
	padding: 12px;
}

.toc .heading a {
	text-decoration: none;
}

.toc .heading span {
	display: inline-flex;
}

.toc .heading button {
	margin-left: 6px;
}

.toc .heading svg {
	margin-right: 6px;
}

.toc > ul {
	border-top: 1px solid var(--vp-c-border);
	padding: 9px 12px 9px 0;
}

.toc ul {
	margin: 0;
	list-style: none;
}

.toc ul li {
	margin-left: 12px;
	overflow-wrap: break-word;
	margin-block: 0;
	padding-block: 0;
}

.toc ul li a {
	display: block;
	border-radius: 3px;
	line-height: 1.75;
	padding: 2px 6px;
	text-decoration: none;
	transition-property: background-color, color;
}

.toc ul li a:hover {
	background-color: rgba(from var(--vp-c-brand-1) r g b / 15%);
}

.toc ul li a:hover .index, .toc ul li a:hover .title {
	color: var(--vp-c-brand-1);
}

.toc ul li a .index {
	color: var(--vp-c-text-2);
	padding-left: 0;
	padding-right: 0.5em;
}

.toc ul li a .title {
	color: var(--vp-c-text-1);
}
</style>