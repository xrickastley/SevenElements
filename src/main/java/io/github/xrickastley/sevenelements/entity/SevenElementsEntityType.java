package io.github.xrickastley.sevenelements.entity;

import java.util.function.Supplier;

import io.github.xrickastley.sevenelements.SevenElements;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKeys;

public class SevenElementsEntityType {
	public static final EntityType<DendroCoreEntity> DENDRO_CORE = EntityType.Builder
		.<DendroCoreEntity>create(DendroCoreEntity::new, SpawnGroup.MISC)
		.dimensions(0.3125f, 0.4296875f)
		.maxTrackingRange(4)
		.build(SevenElements.registryKey(RegistryKeys.ENTITY_TYPE, "dendro_core"));

	public static final EntityType<CrystallizeShardEntity> CRYSTALLIZE_SHARD = EntityType.Builder
		.<CrystallizeShardEntity>create(CrystallizeShardEntity::new, SpawnGroup.MISC)
		.dimensions(0.3125f, 0.875f)
		.maxTrackingRange(4)
		.build(SevenElements.registryKey(RegistryKeys.ENTITY_TYPE, "crystallize_shard"));

	public static final EntityType<LunarThundercloudEntity> LUNAR_THUNDERCLOUD = EntityType.Builder
		.<LunarThundercloudEntity>create(LunarThundercloudEntity::new, SpawnGroup.MISC)
		.maxTrackingRange(4)
		.build(SevenElements.registryKey(RegistryKeys.ENTITY_TYPE, "lunar_thundercloud"));

	public static final EntityType<MoondriftFormationEntity> MOONDRIFT_FORMATION = EntityType.Builder
		.<MoondriftFormationEntity>create(MoondriftFormationEntity::new, SpawnGroup.MISC)
		.maxTrackingRange(4)
		.build(SevenElements.registryKey(RegistryKeys.ENTITY_TYPE, "moondrift_formation"));

	public static final EntityType<MoondriftRockEntity> MOONDRIFT_ROCK = EntityType.Builder
		.<MoondriftRockEntity>create(MoondriftRockEntity::new, SpawnGroup.MISC)
		.dimensions(0.5F, 0.5F)
		.eyeHeight(0.13F)
		.maxTrackingRange(4)
		.build(SevenElements.registryKey(RegistryKeys.ENTITY_TYPE, "moondrift_rock"));

	public static void register() {
		register("dendro_core", SevenElementsEntityType.DENDRO_CORE, DendroCoreEntity::createDendroCoreAttributes);
		register("crystallize_shard", SevenElementsEntityType.CRYSTALLIZE_SHARD);
		register("lunar_thundercloud", SevenElementsEntityType.LUNAR_THUNDERCLOUD);
		register("moondrift_formation", SevenElementsEntityType.MOONDRIFT_FORMATION);
		register("moondrift_rock", SevenElementsEntityType.MOONDRIFT_ROCK);
	}

	private static <T extends LivingEntity> void register(String id, EntityType<T> entityType, Supplier<DefaultAttributeContainer.Builder> builderSupplier) {
		register(id, entityType, builderSupplier.get());
	}

	private static <T extends LivingEntity> void register(String id, EntityType<T> entityType, DefaultAttributeContainer.Builder builder) {
		FabricDefaultAttributeRegistry.register(entityType, builder);

		register(id, entityType);
	}

	private static <T extends Entity> void register(String id, EntityType<T> entityType) {
		Registry.register(Registries.ENTITY_TYPE, SevenElements.identifier(id), entityType);
	}
}
