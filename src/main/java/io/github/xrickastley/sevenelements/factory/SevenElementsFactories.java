package io.github.xrickastley.sevenelements.factory;

import io.github.xrickastley.sevenelements.advancement.criterion.SevenElementsCriteria;
import io.github.xrickastley.sevenelements.attribute.SevenElementsAttributes;
import io.github.xrickastley.sevenelements.block.SevenElementsBlocks;
import io.github.xrickastley.sevenelements.command.argument.SevenElementsArgumentTypes;
import io.github.xrickastley.sevenelements.component.states.StateTypes;
import io.github.xrickastley.sevenelements.effect.SevenElementsStatusEffects;
import io.github.xrickastley.sevenelements.element.ElementalAttributes;
import io.github.xrickastley.sevenelements.element.reaction.ElementalReactions;
import io.github.xrickastley.sevenelements.entity.SevenElementsEntityType;
import io.github.xrickastley.sevenelements.entity.data.SevenElementsTrackedDataHandlerRegistry;
import io.github.xrickastley.sevenelements.item.SevenElementsItems;
import io.github.xrickastley.sevenelements.recipe.SevenElementsRecipeSerializer;
import io.github.xrickastley.sevenelements.recipe.display.SevenElementsSlotDisplay;
import io.github.xrickastley.sevenelements.registry.SevenElementsRegistries;
import io.github.xrickastley.sevenelements.registry.SevenElementsRegistryKeys;
import io.github.xrickastley.sevenelements.screen.SevenElementsScreenHandlers;

public class SevenElementsFactories {
	public static void registerAll() {
		SevenElementsRegistryKeys.load();
		SevenElementsRegistries.load();

		SevenElementsArgumentTypes.register();
		SevenElementsAttributes.register();
		SevenElementsBlocks.register();
		SevenElementsComponents.register();
		SevenElementsCriteria.register();
		SevenElementsEntityType.register();
		SevenElementsGameRules.register();
		SevenElementsItems.register();
		SevenElementsParticleTypes.register();
		SevenElementsRecipeSerializer.register();
		SevenElementsScreenHandlers.register();
		SevenElementsSlotDisplay.register();
		SevenElementsSoundEvents.register();
		SevenElementsStatusEffects.register();
		SevenElementsTrackedDataHandlerRegistry.register();

		ElementalReactions.register();
		ElementalAttributes.register();
		StateTypes.register();
	}
}
