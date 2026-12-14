package io.github.xrickastley.sevenelements.advancement.criterion;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.Optional;

import io.github.xrickastley.sevenelements.element.Element;
import io.github.xrickastley.sevenelements.util.Predicates;

import net.minecraft.advancements.predicates.ItemPredicate;
import net.minecraft.advancements.triggers.Criterion;
import net.minecraft.advancements.triggers.SimpleCriterionTrigger;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

public class ElementalInfusionCriterion extends SimpleCriterionTrigger<ElementalInfusionCriterion.Conditions> {
	public Codec<ElementalInfusionCriterion.Conditions> codec() {
		return ElementalInfusionCriterion.Conditions.CODEC;
	}

	public void trigger(ServerPlayer player, ItemStack stack, Element infused) {
		this.trigger(player, Predicates.with(Conditions::requirementsMet, stack, infused));
	}

	public record Conditions(Optional<Holder<LootItemCondition>> player, Optional<ItemPredicate> item, Optional<Element> element) implements SimpleCriterionTrigger.SimpleInstance {
		public static final Codec<ElementalInfusionCriterion.Conditions> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			LootItemCondition.CODEC.optionalFieldOf("player").forGetter(Conditions::player),
			ItemPredicate.CODEC.optionalFieldOf("item").forGetter(Conditions::item),
			Element.CODEC.optionalFieldOf("element").forGetter(Conditions::element)
		).apply(instance, Conditions::new));

		public static Criterion<Conditions> infusion() {
			return SevenElementsCriteria.ELEMENTAL_INFUSION.createCriterion(
				new ElementalInfusionCriterion.Conditions(
					Optional.empty(),
					Optional.empty(),
					Optional.empty()
				)
			);
		}

		public static Criterion<Conditions> infusion(Element element) {
			return SevenElementsCriteria.ELEMENTAL_INFUSION.createCriterion(
				new ElementalInfusionCriterion.Conditions(
					Optional.empty(),
					Optional.empty(),
					Optional.of(element)
				)
			);
		}

		public boolean requirementsMet(ItemStack stack, Element infused) {
			return SevenElementsCriteria.emptyOrEqual(element, infused)
				&& SevenElementsCriteria.emptyOrPasses(item, ItemPredicate::test, stack);
		}
	}
}
