package io.github.xrickastley.sevenelements.particle;

import io.github.xrickastley.sevenelements.factory.SevenElementsParticleTypes;

import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.minecraft.client.particle.CampfireSmokeParticle;
import net.minecraft.client.particle.FlameParticle;
import net.minecraft.client.particle.FlyTowardsPositionParticle;

public class SevenElementsClientParticleFactory {
	public static void register() {
		final ParticleProviderRegistry registry = ParticleProviderRegistry.getInstance();

		registry.register(SevenElementsParticleTypes.LUNAR_THUNDERCLOUDS, CampfireSmokeParticle.CosyProvider::new);
		registry.register(SevenElementsParticleTypes.MOONFRUIT_INFUSION, MoonfruitInfusionParticle.Factory::new);
		registry.register(SevenElementsParticleTypes.WILDERNESS_FLAME, FlameParticle.Provider::new);
		registry.register(SevenElementsParticleTypes.CRESCENT_MOON, FlyTowardsPositionParticle.EnchantProvider::new);
	}
}
