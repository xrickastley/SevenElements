package io.github.xrickastley.sevenelements.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

import net.minecraft.core.particles.ExplosionParticleInfo;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.entity.LevelEntityGetter;

@Mixin(Level.class)
public interface LevelAccessor {
	@Invoker("getEntities")
	public LevelEntityGetter<Entity> invokeGetEntities();

	@Accessor("DEFAULT_EXPLOSION_BLOCK_PARTICLES")
	public static WeightedList<ExplosionParticleInfo> getExplosionBlockParticles() {
		throw new AssertionError();
	}
}
