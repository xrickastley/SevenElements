<script setup lang="ts">
import { ref, useTemplateRef } from 'vue';

const video = useTemplateRef<HTMLVideoElement>('video');
const props = defineProps({
	src: {
		type: String,
		required: true
	},
	width: {
		type: Number,
		required: false
	}
});

async function onClickVideo() {
	if (!video.value)
		return;
	
	video.value.currentTime = 0;
	await video.value.play();
}

const width = ref(props.width ? `${props.width * 100}%` : `75%`);
</script>

<template>
	<video 
		ref="video"
		:src="src"
		v-bind="$attrs" 
		title="Click to restart the video."
		@click="onClickVideo"
		>
	</video>
</template>

<style lang="css" scoped>
video {
	width: v-bind(width);
	justify-self: center;
	cursor: pointer;
}
</style>