package io.github.xrickastley.sevenelements.element.reaction.base;

import org.jetbrains.annotations.Nullable;

import io.github.xrickastley.sevenelements.element.ElementalApplication;
import io.github.xrickastley.sevenelements.element.reaction.ElementalReaction;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.world.World;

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
	public final float getReactionStrength(World world, @Nullable Entity origin) {
		return super.getReactionStrength(world, origin);
	}

	@Override
	public final float modifyDamage(float damage, World world, @Nullable Entity origin) {
		return damage + this.getReactionStrength(world, origin);
	}

	@Override
	public final Phase getPhase() {
		return Phase.BASE;
	}

	@Override
	protected void onReaction(LivingEntity target, ElementalApplication auraElement, ElementalApplication triggeringElement, double reducedGauge, @Nullable LivingEntity origin) {}
}
