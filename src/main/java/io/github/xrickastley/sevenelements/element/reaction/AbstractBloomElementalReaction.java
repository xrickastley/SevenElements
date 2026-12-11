package io.github.xrickastley.sevenelements.element.reaction;

import org.jetbrains.annotations.Nullable;

import io.github.xrickastley.sevenelements.attribute.SevenElementsAttributes;
import io.github.xrickastley.sevenelements.element.ElementalApplication;
import io.github.xrickastley.sevenelements.entity.DendroCoreEntity;
import io.github.xrickastley.sevenelements.entity.SevenElementsEntityType;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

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
		final Level world = target.level();

		if (!(world instanceof final ServerLevel serverWorld)) return;

		final DendroCoreEntity dendroCore = SevenElementsEntityType.DENDRO_CORE.create(serverWorld, EntitySpawnReason.TRIGGERED);
		dendroCore.addOwner(origin);
		dendroCore.setPos(target.position());

		serverWorld.tryAddFreshEntityWithPassengers(dendroCore);
	}
}
