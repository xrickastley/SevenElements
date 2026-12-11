package io.github.xrickastley.sevenelements.util;

import org.jetbrains.annotations.Nullable;

import net.minecraft.world.entity.LivingEntity;

public record CritMultiplierContext(double multiplier, boolean isCrit) {
	public static CritMultiplierContext create(@Nullable LivingEntity entity) {
		return entity == null
			? new CritMultiplierContext(1, false)
			: entity.sevenelements$generateCritMultiplierContext();
	}
}
