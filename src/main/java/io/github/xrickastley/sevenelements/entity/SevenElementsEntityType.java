package io.github.xrickastley.sevenelements.entity;

import java.util.function.Supplier;

import io.github.xrickastley.sevenelements.SevenElements;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

public class SevenElementsEntityType {
	public static final EntityType<DendroCoreEntity> DENDRO_CORE = FabricEntityTypeBuilder
		.<DendroCoreEntity>create(SpawnGroup.MISC, DendroCoreEntity::new)
		.dimensions(EntityDimensions.fixed(0.3125f, 0.4296875f))
		.trackRangeChunks(4)
		.build();

	public static final EntityType<CrystallizeShardEntity> CRYSTALLIZE_SHARD = FabricEntityTypeBuilder
		.<CrystallizeShardEntity>create(SpawnGroup.MISC, CrystallizeShardEntity::new)
		.dimensions(EntityDimensions.fixed(0.3125f, 0.875f))
		.trackRangeChunks(4)
		.build();

	public static final EntityType<LunarThundercloudEntity> LUNAR_THUNDERCLOUD = FabricEntityTypeBuilder
		.<LunarThundercloudEntity>create(SpawnGroup.MISC, LunarThundercloudEntity::new)
		.trackRangeChunks(4)
		.build();

	public static final EntityType<MoondriftFormationEntity> MOONDRIFT_FORMATION = FabricEntityTypeBuilder
		.<MoondriftFormationEntity>create(SpawnGroup.MISC, MoondriftFormationEntity::new)
		.trackRangeChunks(4)
		.build();

	public static final EntityType<MoondriftRockEntity> MOONDRIFT_ROCK = FabricEntityTypeBuilder
		.<MoondriftRockEntity>create(SpawnGroup.MISC, MoondriftRockEntity::new)
		.dimensions(EntityDimensions.fixed(0.5F, 0.5F))
		.trackRangeChunks(4)
		.build();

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
