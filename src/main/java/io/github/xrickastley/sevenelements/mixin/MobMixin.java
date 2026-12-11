package io.github.xrickastley.sevenelements.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import io.github.xrickastley.sevenelements.events.ServerMobEntityEvents;

import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;

@Mixin(Mob.class)
public abstract class MobMixin extends LivingEntity {
	public MobMixin(EntityType<? extends Mob> entityType, Level world) {
		super(entityType, world);

		throw new AssertionError();
	}

	@Inject(
		method = "finalizeSpawn",
		at = @At("HEAD")
	)
	private void onInitializeMobEntity(ServerLevelAccessor world, DifficultyInstance difficulty, EntitySpawnReason spawnReason, SpawnGroupData entityData, CallbackInfoReturnable<SpawnGroupData> cir) {
		ServerMobEntityEvents.SPAWN.invoker()
			.onSpawn((Mob)(LivingEntity) this, world.getLevel(), new ServerMobEntityEvents.Spawn.Context(difficulty, spawnReason, entityData));
	}
}
