package io.github.xrickastley.sevenelements.renderer.entity;

import io.github.xrickastley.sevenelements.entity.SevenElementsEntityType;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

public class SevenElementsEntityRenderers {
	public static void register() {
		register(SevenElementsEntityType.DENDRO_CORE, DendroCoreEntityRenderer::new);
		register(SevenElementsEntityType.CRYSTALLIZE_SHARD, CrystallizeShardEntityRenderer::new);
		register(SevenElementsEntityType.LUNAR_THUNDERCLOUD, NoopRenderer::new);
		register(SevenElementsEntityType.MOONDRIFT_FORMATION, MoondriftFormationEntityRenderer::new);
		register(SevenElementsEntityType.MOONDRIFT_ROCK, MoondriftRockEntityRenderer::new);
	}

	private static <T extends Entity> void register(final EntityType<? extends T> type, final EntityRendererProvider<T> renderer) {
		Registry.register(BuiltInClientRegistries.ENTITY_RENDERER, BuiltInRegistries.ENTITY_TYPE.getKey(type), renderer);
	}
}
