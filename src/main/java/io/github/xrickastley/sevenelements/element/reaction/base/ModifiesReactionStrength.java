package io.github.xrickastley.sevenelements.element.reaction.base;

import org.jetbrains.annotations.Nullable;

import io.github.xrickastley.sevenelements.element.reaction.ElementalReaction;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

public sealed interface ModifiesReactionStrength
	permits AmplifyingElementalReaction
{
	/**
	 * {@return the custom reaction strength of this elemental reaction}
	 *
	 * <p>This will <b>overwrite</b> the reaction strength provided by
	 * {@link ElementalReaction#getReactionStrength()} with the returned value.
	 *
	 * @param world The world this elemental reaction was triggered in.
	 * @param origin The entity that triggered this elemental reaction, if existent.
	 */
	float getCustomReactionStrength(Level world, @Nullable Entity origin);
}
