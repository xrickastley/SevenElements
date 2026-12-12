package io.github.xrickastley.sevenelements.element.reaction.base;

import org.jetbrains.annotations.Nullable;

import io.github.xrickastley.sevenelements.element.ElementalApplication;
import io.github.xrickastley.sevenelements.element.reaction.ElementalReaction;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public non-sealed abstract class AdditiveElementalReaction
	extends ElementalReaction
	implements DamageModifyingReaction
{
	protected AdditiveElementalReaction(Settings settings) {
		super(
			settings
				.type(Type.ADDITIVE)
		);
	}

	@Override
	public final float modifyDamage(float damage, ServerLevel world, @Nullable Entity origin) {
		return damage + this.getReactionStrength(world, origin);
	}

	@Override
	public final Phase getPhase() {
		return Phase.BASE;
	}

	@Override
	public final int getOrder() {
		return 0;
	}

	@Override
	protected void onReaction(LivingEntity target, ElementalApplication auraElement, ElementalApplication triggeringElement, double reducedGauge, @Nullable LivingEntity origin) {}
}
