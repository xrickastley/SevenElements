package io.github.xrickastley.sevenelements.particle;

import io.github.xrickastley.sevenelements.factory.SevenElementsParticleTypes;

import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.minecraft.client.particle.CampfireSmokeParticle;
import net.minecraft.client.particle.EnchantGlyphParticle;
import net.minecraft.client.particle.FlameParticle;

public class SevenElementsClientParticleFactory {
	public static void register() {
		final ParticleFactoryRegistry registry = ParticleFactoryRegistry.getInstance();

		registry.register(SevenElementsParticleTypes.TINTED_LEAVES, LeavesParticle.TintedLeavesFactory::new);
		registry.register(SevenElementsParticleTypes.LUNAR_THUNDERCLOUDS, CampfireSmokeParticle.CosySmokeFactory::new);
		registry.register(SevenElementsParticleTypes.MOONFRUIT_INFUSION, MoonfruitInfusionParticle.Factory::new);
		registry.register(SevenElementsParticleTypes.WILDERNESS_FLAME, FlameParticle.Factory::new);
		registry.register(SevenElementsParticleTypes.CRESCENT_MOON, EnchantGlyphParticle.EnchantFactory::new);
	}
}
