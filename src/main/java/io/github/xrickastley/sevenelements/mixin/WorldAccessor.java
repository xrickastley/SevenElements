package io.github.xrickastley.sevenelements.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

import net.minecraft.entity.Entity;
import net.minecraft.particle.BlockParticleEffect;
import net.minecraft.util.collection.Pool;
import net.minecraft.world.World;
import net.minecraft.world.entity.EntityLookup;

@Mixin(World.class)
public interface WorldAccessor {
	@Invoker("getEntityLookup")
	public EntityLookup<Entity> invokeGetEntityLookup();

	@Accessor("EXPLOSION_BLOCK_PARTICLES")
	public static Pool<BlockParticleEffect> getExplosionBlockParticles() {
		throw new AssertionError();
	}
}
