package io.github.xrickastley.sevenelements.element.reaction.base;

import org.jetbrains.annotations.Nullable;

import io.github.xrickastley.sevenelements.element.ElementalApplication;
import io.github.xrickastley.sevenelements.element.reaction.ElementalReaction;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

public non-sealed abstract class AmplifyingElementalReaction
	extends ElementalReaction
	implements DamageModifyingReaction, ModifiesReactionStrength
{
	protected AmplifyingElementalReaction(Settings settings) {
		super(
			settings
				.type(Type.AMPLIFYING)
		);
	}

	@Override
	public final float getCustomReactionStrength(Level world, @Nullable Entity origin) {
		return (float) (this.getReactionCoefficient(world, origin) * this.getBonusReactionMultiplier(origin));
	}

	@Override
	public final float modifyDamage(float damage, ServerLevel world, @Nullable Entity origin) {
		return damage * this.getReactionStrength(world, origin);
	}

	@Override
	public final Phase getPhase() {
		return Phase.TOTAL;
	}

	@Override
	public final int getOrder() {
		return 1;
	}

	@Override
	protected void onReaction(LivingEntity target, ElementalApplication auraElement, ElementalApplication triggeringElement, double reducedGauge, @Nullable LivingEntity origin) {}
}
