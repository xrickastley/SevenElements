package io.github.xrickastley.sevenelements.datagen.registry;

import io.github.xrickastley.sevenelements.registry.SevenElementsDamageTypes;

import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.world.damagesource.DamageEffects;
import net.minecraft.world.damagesource.DamageScaling;
import net.minecraft.world.damagesource.DamageType;

public class SevenElementsDamageTypeGenerator {
	public static void bootstrap(BootstrapContext<DamageType> registry) {
		registry.register(
			SevenElementsDamageTypes.BURNING,
			new DamageType(
				"burning",
				DamageScaling.NEVER,
				0,
				DamageEffects.BURNING
			)
		);

		registry.register(
			SevenElementsDamageTypes.DENDRO_CORE,
			new DamageType(
				"dendro_core",
				DamageScaling.NEVER,
				0
			)
		);

		registry.register(
			SevenElementsDamageTypes.ELECTRO_CHARGED,
			new DamageType(
				"electro-charged",
				DamageScaling.NEVER,
				0
			)
		);

		registry.register(
			SevenElementsDamageTypes.OVERLOADED,
			new DamageType(
				"overloaded",
				DamageScaling.NEVER,
				0
			)
		);

		registry.register(
			SevenElementsDamageTypes.SHATTER,
			new DamageType(
				"shatter",
				DamageScaling.NEVER,
				0
			)
		);

		registry.register(
			SevenElementsDamageTypes.SUPERCONDUCT,
			new DamageType(
				"superconduct",
				DamageScaling.NEVER,
				0
			)
		);

		registry.register(
			SevenElementsDamageTypes.SWIRL,
			new DamageType(
				"swirl",
				DamageScaling.NEVER,
				0
			)
		);

		registry.register(
			SevenElementsDamageTypes.MOONDRIFT_ROCK,
			new DamageType(
				"moondrift_rock",
				DamageScaling.NEVER,
				0
			)
		);

	}
}
