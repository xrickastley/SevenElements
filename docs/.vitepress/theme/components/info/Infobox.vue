<script setup lang="ts">
import { computed, useSlots } from 'vue';
import { useData, withBase } from 'vitepress';

import Either from '../../../src/wiki/util/Either.ts';
import Identifier from '../../../src/wiki/util/Identifier.ts';
import Util from '../../../src/wiki/util/Util.ts';

import ImgTexture from '../extend/img-texture.vue';
import InfoEntry from './InfoEntry.vue';
import TextureRegistry from '../../../src/wiki/registry/TextureRegistry.ts';

const pageData = useData();
const slots = useSlots();
const children = computed(() => slots.default?.() ?? []);

if (children.value.some(child => child.type !== InfoEntry))
	throw new Error("The children of <Infobox> must all be of <InfoEntry>!");

const props = defineProps<{
	title?: string;
	imageSrc?: string;
	imageId?: string;
	height?: string;
	width?: string;
}>();

const title = computed(() => props.title ?? pageData.page.value.title);

const imageId = Identifier.getCodec().run(props.imageId);
const image: Either<Identifier, string | undefined> = imageId.isOk()
	? Either.left(imageId.value)
	: Either.right(props.imageSrc);

const src = image.mapLeft(id => id.toString()).unwrap() ?? "";
</script>

<template>
	<div class="infobox">
		<h2>{{ title }}</h2>
		<img-texture :src="src" v-if="image.left() && src" v-bind="$attrs" :style="{ width: props.width ?? 'auto', height: props.height ?? 'auto' }" />
		<img :src="src" v-else-if="image.right() && src" v-bind="$attrs" :style="{ width: props.width ?? 'auto', height: props.height ?? 'auto' }" />
		<div class="contents">
			<slot></slot>
		</div>
	</div>
</template>

<style lang="css" scoped>
h2 + .infobox {
	margin-top: 0px;
}

.infobox {
	float: right;
	width: 300px;
	margin: 16px 0px 16px 16px;
	display: flex;
	align-items: center;
	flex-direction: column;
	border: 1px solid var(--vp-c-border);
	border-radius: 5px;
}

.infobox h2 {
	background-color: var(--vp-c-brand-2);
	color: var(--infobox-title-color);
	border-radius: 3px 3px 0 0;
	text-align: center;
	font-size: 18px;
	line-height: 1.25;
	width: 100%;
	padding: 12px 9px !important;
	margin: 0;
}

.infobox img {
	width: 100%;
}

.infobox .contents {
	width: 100%;
}

.infobox .contents > * {
	display: grid;
	grid-template-columns: 1.5fr repeat(2, 1fr);
	gap: 0;
	min-height: 2.25em;
	width: 100%;
	padding: 0 1em;
	align-items: center;
	border-top: 1px solid var(--vp-c-border);
}

.infobox .contents :deep(a:has(h3)) {
	text-decoration: none;
}
</style>