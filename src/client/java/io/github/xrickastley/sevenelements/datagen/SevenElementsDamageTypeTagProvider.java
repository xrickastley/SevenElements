package io.github.xrickastley.sevenelements.datagen;

import java.util.concurrent.CompletableFuture;

import io.github.xrickastley.sevenelements.registry.SevenElementsDamageTypeTags;
import io.github.xrickastley.sevenelements.registry.SevenElementsDamageTypes;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import net.minecraft.entity.damage.DamageType;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.registry.tag.DamageTypeTags;

public class SevenElementsDamageTypeTagProvider extends FabricTagProvider<DamageType> {
	public SevenElementsDamageTypeTagProvider(FabricDataOutput output, CompletableFuture<RegistryWrapper.WrapperLookup> registryLookup) {
		super(output, RegistryKeys.DAMAGE_TYPE, registryLookup);
	}

	@Override
	@SuppressWarnings("unchecked")
	protected void configure(RegistryWrapper.WrapperLookup wrapperLookup) {
		builder(DamageTypeTags.BYPASSES_SHIELD)
			.addTag(SevenElementsDamageTypeTags.ELEMENTAL_REACTION);

		builder(DamageTypeTags.BYPASSES_COOLDOWN)
			.addTag(SevenElementsDamageTypeTags.ELEMENTAL_REACTION);

		builder(DamageTypeTags.BYPASSES_WOLF_ARMOR)
			.addTag(SevenElementsDamageTypeTags.ELEMENTAL_REACTION);

		builder(DamageTypeTags.IGNITES_ARMOR_STANDS)
			.add(SevenElementsDamageTypes.BURNING)
			.add(SevenElementsDamageTypes.OVERLOADED);

		builder(DamageTypeTags.IS_EXPLOSION)
			.add(SevenElementsDamageTypes.OVERLOADED);

		builder(DamageTypeTags.IS_FIRE)
			.add(SevenElementsDamageTypes.BURNING)
			.add(SevenElementsDamageTypes.OVERLOADED);

		builder(DamageTypeTags.IS_LIGHTNING)
			.add(SevenElementsDamageTypes.ELECTRO_CHARGED);

		builder(DamageTypeTags.NO_IMPACT)
			.addTag(SevenElementsDamageTypeTags.ELEMENTAL_REACTION);

		builder(DamageTypeTags.NO_KNOCKBACK)
			.addTag(SevenElementsDamageTypeTags.ELEMENTAL_REACTION);

		builder(SevenElementsDamageTypeTags.ELEMENTAL_REACTION)
			.add(SevenElementsDamageTypes.BURNING)
			.add(SevenElementsDamageTypes.DENDRO_CORE)
			.add(SevenElementsDamageTypes.ELECTRO_CHARGED)
			.add(SevenElementsDamageTypes.MOONDRIFT_ROCK)
			.add(SevenElementsDamageTypes.OVERLOADED)
			.add(SevenElementsDamageTypes.SHATTER)
			.add(SevenElementsDamageTypes.SUPERCONDUCT)
			.add(SevenElementsDamageTypes.SWIRL);

		builder(SevenElementsDamageTypeTags.IS_BLUNT)
			.add(DamageTypes.FALLING_ANVIL)
			.add(SevenElementsDamageTypes.OVERLOADED);

		builder(SevenElementsDamageTypeTags.PREVENTS_COOLDOWN_TRIGGER)
			.addTag(SevenElementsDamageTypeTags.ELEMENTAL_REACTION);

		builder(SevenElementsDamageTypeTags.PYRO_ELEMENTAL_DAMAGE)
			.forceAddTag(DamageTypeTags.IS_FIRE)
			.add(DamageTypes.EXPLOSION)
			.add(DamageTypes.PLAYER_EXPLOSION)
			.add(SevenElementsDamageTypes.BURNING)
			.add(SevenElementsDamageTypes.OVERLOADED);

		builder(SevenElementsDamageTypeTags.HYDRO_ELEMENTAL_DAMAGE)
			.add(DamageTypes.DROWN);

		builder(SevenElementsDamageTypeTags.ELECTRO_ELEMENTAL_DAMAGE)
			.forceAddTag(DamageTypeTags.IS_LIGHTNING)
			.add(SevenElementsDamageTypes.ELECTRO_CHARGED);

		builder(SevenElementsDamageTypeTags.ANEMO_ELEMENTAL_DAMAGE)
			.add(SevenElementsDamageTypes.SWIRL);

		builder(SevenElementsDamageTypeTags.DENDRO_ELEMENTAL_DAMAGE)
			.add(SevenElementsDamageTypes.DENDRO_CORE);

		builder(SevenElementsDamageTypeTags.CRYO_ELEMENTAL_DAMAGE)
			.forceAddTag(DamageTypeTags.IS_FREEZING)
			.add(SevenElementsDamageTypes.SUPERCONDUCT);

		builder(SevenElementsDamageTypeTags.GEO_ELEMENTAL_DAMAGE)
			.add(SevenElementsDamageTypes.MOONDRIFT_ROCK);
	}
}
