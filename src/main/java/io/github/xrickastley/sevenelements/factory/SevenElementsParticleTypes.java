package io.github.xrickastley.sevenelements.factory;

import io.github.xrickastley.sevenelements.SevenElements;

import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;

public class SevenElementsParticleTypes {
	public static final SimpleParticleType LUNAR_THUNDERCLOUDS = register("lunar_thunderclouds", true);
	public static final SimpleParticleType MOONFRUIT_INFUSION = register("moonfruit_infusion", true);
	public static final SimpleParticleType WILDERNESS_FLAME = register("wilderness_flame", true);
	public static final SimpleParticleType CRESCENT_MOON = register("crescent_moon", true);

	public static void register() {}

	private static SimpleParticleType register(String name, boolean alwaysShow) {
		return Registry.register(BuiltInRegistries.PARTICLE_TYPE, SevenElements.identifier(name), FabricParticleTypes.simple(alwaysShow));
	}
}
