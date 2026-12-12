package io.github.xrickastley.sevenelements.references;

import io.github.xrickastley.sevenelements.SevenElements;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;

public class SevenElementsEntityTypeIds {
	public static final ResourceKey<EntityType<?>> DENDRO_CORE = create("dendro_core");
	public static final ResourceKey<EntityType<?>> CRYSTALLIZE_SHARD = create("crystallize_shard");
	public static final ResourceKey<EntityType<?>> LUNAR_THUNDERCLOUD = create("lunar_thundercloud");
	public static final ResourceKey<EntityType<?>> MOONDRIFT_FORMATION = create("moondrift_formation");
	public static final ResourceKey<EntityType<?>> MOONDRIFT_ROCK = create("moondrift_rock");


	private static ResourceKey<EntityType<?>> create(String name) {
		return SevenElements.registryKey(Registries.ENTITY_TYPE, name);
	}
}
