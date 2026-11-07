<script setup lang="ts">
</script>

<template>
	<div class="note">
		<slot></slot>
	</div>
</template>

<style lang="css" scoped>
.note {
	border-left: 3px solid var(--vp-c-brand-1);
	padding: 3px 10px;
	border-radius: 3px;
	background: linear-gradient(145deg, color-mix(in srgb, var(--vp-c-brand-1) 15%, transparent) 0%, transparent 100%);
	margin: 5px 0;
}

.note :deep(p) {
	margin: 0;
}
</style>