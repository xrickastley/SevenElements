package io.github.xrickastley.sevenelements.element.reaction;

import org.jetbrains.annotations.Nullable;

import io.github.xrickastley.sevenelements.attribute.SevenElementsAttributes;
import io.github.xrickastley.sevenelements.element.ElementalApplication;
import io.github.xrickastley.sevenelements.entity.DendroCoreEntity;
import io.github.xrickastley.sevenelements.entity.SevenElementsEntityType;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.World;

public abstract sealed class AbstractBloomElementalReaction
	extends ElementalReaction
	permits AbstractLunarBloomElementalReaction, DendroBloomElementalReaction, HydroBloomElementalReaction, QuickenBloomElementalReaction
{
	AbstractBloomElementalReaction(Settings settings) {
		super(
			settings
				.reactionCoefficient(2.0)
				.reactionBonusAttributes(SevenElementsAttributes.BLOOM_DMG_BONUS)
		);
	}

	@Override
	protected void onReaction(LivingEntity target, ElementalApplication auraElement, ElementalApplication triggeringElement, double reducedGauge, @Nullable LivingEntity origin) {
		final World world = target.getEntityWorld();

		if (!(world instanceof final ServerWorld serverWorld)) return;

		final DendroCoreEntity dendroCore = SevenElementsEntityType.DENDRO_CORE.create(serverWorld, SpawnReason.TRIGGERED);
		dendroCore.addOwner(origin);
		dendroCore.setPosition(target.getEntityPos());

		serverWorld.spawnNewEntityAndPassengers(dendroCore);
	}
}
