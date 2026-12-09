package io.github.xrickastley.sevenelements.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import io.github.xrickastley.sevenelements.events.ServerMobEntityEvents;

import net.minecraft.entity.EntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.ServerWorldAccess;
import net.minecraft.world.World;

@Mixin(MobEntity.class)
public abstract class MobEntityMixin extends LivingEntity {
	public MobEntityMixin(EntityType<? extends MobEntity> entityType, World world) {
		super(entityType, world);

		throw new AssertionError();
	}

	@Inject(
		method = "initialize",
		at = @At("HEAD")
	)
	private void onInitializeMobEntity(ServerWorldAccess world, LocalDifficulty difficulty, SpawnReason spawnReason, EntityData entityData, NbtCompound entityNbt, CallbackInfoReturnable<EntityData> cir) {
		ServerMobEntityEvents.SPAWN.invoker()
			.onSpawn((MobEntity)(LivingEntity) this, world.toServerWorld(), new ServerMobEntityEvents.Spawn.Context(difficulty, spawnReason, entityData));
	}
}
