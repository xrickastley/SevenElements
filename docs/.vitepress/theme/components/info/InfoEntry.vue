<script setup lang="ts">
import Registries from "../../../src/wiki/registry/Registries";
import Identifier from "../../../src/wiki/util/Identifier";

const { type } = defineProps<{
	type: string
}>();

const component = Registries.INFO_COMPONENT.getOrThrow(Identifier.getCodec().parse(type));
</script>

<template>
	<component :is="component" v-bind="$attrs"><slot></slot></component>
</template>