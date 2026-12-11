package io.github.xrickastley.sevenelements.entity;

import java.util.function.Supplier;

import io.github.xrickastley.sevenelements.SevenElements;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;

public class SevenElementsEntityType {
	public static final EntityType<DendroCoreEntity> DENDRO_CORE = EntityType.Builder
		.<DendroCoreEntity>of(DendroCoreEntity::new, MobCategory.MISC)
		.sized(0.3125f, 0.4296875f)
		.clientTrackingRange(4)
		.build(SevenElements.registryKey(Registries.ENTITY_TYPE, "dendro_core"));

	public static final EntityType<CrystallizeShardEntity> CRYSTALLIZE_SHARD = EntityType.Builder
		.<CrystallizeShardEntity>of(CrystallizeShardEntity::new, MobCategory.MISC)
		.sized(0.3125f, 0.875f)
		.clientTrackingRange(4)
		.build(SevenElements.registryKey(Registries.ENTITY_TYPE, "crystallize_shard"));

	public static final EntityType<LunarThundercloudEntity> LUNAR_THUNDERCLOUD = EntityType.Builder
		.<LunarThundercloudEntity>of(LunarThundercloudEntity::new, MobCategory.MISC)
		.clientTrackingRange(4)
		.build(SevenElements.registryKey(Registries.ENTITY_TYPE, "lunar_thundercloud"));

	public static final EntityType<MoondriftFormationEntity> MOONDRIFT_FORMATION = EntityType.Builder
		.<MoondriftFormationEntity>of(MoondriftFormationEntity::new, MobCategory.MISC)
		.clientTrackingRange(4)
		.build(SevenElements.registryKey(Registries.ENTITY_TYPE, "moondrift_formation"));

	public static final EntityType<MoondriftRockEntity> MOONDRIFT_ROCK = EntityType.Builder
		.<MoondriftRockEntity>of(MoondriftRockEntity::new, MobCategory.MISC)
		.sized(0.5F, 0.5F)
		.eyeHeight(0.13F)
		.clientTrackingRange(4)
		.build(SevenElements.registryKey(Registries.ENTITY_TYPE, "moondrift_rock"));

	public static void register() {
		register("dendro_core", SevenElementsEntityType.DENDRO_CORE, DendroCoreEntity::createDendroCoreAttributes);
		register("crystallize_shard", SevenElementsEntityType.CRYSTALLIZE_SHARD);
		register("lunar_thundercloud", SevenElementsEntityType.LUNAR_THUNDERCLOUD);
		register("moondrift_formation", SevenElementsEntityType.MOONDRIFT_FORMATION);
		register("moondrift_rock", SevenElementsEntityType.MOONDRIFT_ROCK);
	}

	private static <T extends LivingEntity> void register(String id, EntityType<T> entityType, Supplier<net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder> builderSupplier) {
		register(id, entityType, builderSupplier.get());
	}

	private static <T extends LivingEntity> void register(String id, EntityType<T> entityType, net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder builder) {
		FabricDefaultAttributeRegistry.register(entityType, builder);

		register(id, entityType);
	}

	private static <T extends Entity> void register(String id, EntityType<T> entityType) {
		Registry.register(BuiltInRegistries.ENTITY_TYPE, SevenElements.identifier(id), entityType);
	}
}
