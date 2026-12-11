package io.github.xrickastley.sevenelements.particle;

import org.jetbrains.annotations.Nullable;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public class MoonfruitInfusionParticle extends SingleQuadParticle {
	private final @Nullable Entity target;
	private Vec3 targetPos;

	protected MoonfruitInfusionParticle(ClientLevel world, double x, double y, double z, TextureAtlasSprite sprite, Entity target) {
		super(world, x, y, z, sprite);

		this.lifetime = this.random.nextIntBetweenInclusive(30, 50);
		this.alpha = 1f;
		this.quadSize = 0.1f;

		this.xd = this.random.nextIntBetweenInclusive(-5, 5) / 25f;
		this.yd = this.random.nextIntBetweenInclusive(-5, 5) / 25f;
		this.zd = this.random.nextIntBetweenInclusive(-5, 5) / 25f;
		this.friction = 1.0f;
		this.hasPhysics = true;
		this.target = target;
	}

	@Override
	public void tick() {
		super.tick();

		if (this.target == null) return;

		final Vec3 targetCenterPos = this.target.position().add(0, target.getBbHeight() * 0.5, 0);

		this.targetPos = targetCenterPos.subtract(this.x, this.y, this.z).normalize();

		final double distanceFromEntity = targetCenterPos.distanceTo(new Vec3(this.x, this.y, this.z));

		if (this.age < this.lifetime * 0.25)
			return;

		final Vec3 velocity = this.targetPos.scale((this.age - 15) * 0.05f);

		this.alpha = Math.clamp(1 - ((this.age - (this.lifetime / 1.5f)) / 20), 0, 1);
		this.xd = velocity.x;
		this.yd = velocity.y;
		this.zd = velocity.z;

		if (distanceFromEntity > 0.35) return;

		this.alpha = 0f;
		this.remove();
	}

	@Override
	protected Layer getLayer() {
		return Layer.TRANSLUCENT;
	}

	public static class Factory implements ParticleProvider<SimpleParticleType> {
		private final SpriteSet spriteProvider;

		public Factory(SpriteSet spriteProvider) {
			this.spriteProvider = spriteProvider;
		}

		@Override
		public Particle createParticle(SimpleParticleType parameters, ClientLevel world, double x, double y, double z, double velocityX, double velocityY, double velocityZ, RandomSource random) {
			return new MoonfruitInfusionParticle(world, x, y, z, this.spriteProvider.get(random), world.getEntity((int) velocityX));
		}
	}
}
