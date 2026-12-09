package io.github.xrickastley.sevenelements.particle;

import org.jetbrains.annotations.Nullable;

import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleFactory;
import net.minecraft.client.particle.ParticleTextureSheet;
import net.minecraft.client.particle.SpriteBillboardParticle;
import net.minecraft.client.particle.SpriteProvider;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.particle.DefaultParticleType;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class MoonfruitInfusionParticle extends SpriteBillboardParticle {
	private final @Nullable Entity target;
	private Vec3d targetPos;

	protected MoonfruitInfusionParticle(ClientWorld world, double x, double y, double z, SpriteProvider spriteProvider, Entity target) {
		super(world, x, y, z);

		this.maxAge = this.random.nextBetween(30, 50);
		this.alpha = 1f;
		this.scale = 0.1f;

		this.velocityX = this.random.nextBetween(-5, 5) / 25f;
		this.velocityY = this.random.nextBetween(-5, 5) / 25f;
		this.velocityZ = this.random.nextBetween(-5, 5) / 25f;
		this.velocityMultiplier = 1.0f;
		this.collidesWithWorld = true;
		this.setSprite(spriteProvider);

		this.target = target;
	}

	@Override
	public void tick() {
		super.tick();

		if (this.target == null) return;

		final Vec3d targetCenterPos = this.target.getPos().add(0, target.getHeight() * 0.5, 0);

		this.targetPos = targetCenterPos.subtract(this.x, this.y, this.z).normalize();

		final double distanceFromEntity = targetCenterPos.distanceTo(new Vec3d(this.x, this.y, this.z));

		if (this.age < this.maxAge * 0.25)
			return;

		final Vec3d velocity = this.targetPos.multiply((this.age - 15) * 0.05f);

		this.alpha = MathHelper.clamp(1 - ((this.age - (this.maxAge / 1.5f)) / 20), 0, 1);
		this.velocityX = velocity.x;
		this.velocityY = velocity.y;
		this.velocityZ = velocity.z;

		if (distanceFromEntity > 0.35) return;

		this.alpha = 0f;
		this.markDead();
	}

	@Override
	public ParticleTextureSheet getType() {
		return ParticleTextureSheet.PARTICLE_SHEET_TRANSLUCENT;
	}

	public static class Factory implements ParticleFactory<DefaultParticleType> {
		private final SpriteProvider spriteProvider;

		public Factory(SpriteProvider spriteProvider) {
			this.spriteProvider = spriteProvider;
		}

		@Override
		public Particle createParticle(DefaultParticleType parameters, ClientWorld world, double x, double y, double z, double velocityX, double velocityY, double velocityZ) {
			return new MoonfruitInfusionParticle(world, x, y, z, this.spriteProvider, world.getEntityById((int) velocityX));
		}
	}
}
