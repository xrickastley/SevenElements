package io.github.xrickastley.sevenelements.advancement.criterion;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.Optional;

import io.github.xrickastley.sevenelements.element.Element;
import io.github.xrickastley.sevenelements.util.Predicates;

import net.minecraft.advancements.predicates.ContextAwarePredicate;
import net.minecraft.advancements.predicates.entity.EntityPredicate;
import net.minecraft.advancements.triggers.Criterion;
import net.minecraft.advancements.triggers.SimpleCriterionTrigger;
import net.minecraft.server.level.ServerPlayer;

public class PerformAttunementCriterion extends SimpleCriterionTrigger<PerformAttunementCriterion.Conditions> {
	public Codec<Conditions> codec() {
		return Conditions.CODEC;
	}

	public void trigger(ServerPlayer player, Element attunement) {
		this.trigger(player, Predicates.with(Conditions::requirementsMet, attunement));
	}

	public record Conditions(Optional<ContextAwarePredicate> player, Optional<Element> element) implements SimpleCriterionTrigger.SimpleInstance {
		public static final Codec<PerformAttunementCriterion.Conditions> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(Conditions::player),
			Element.CODEC.optionalFieldOf("element").forGetter(Conditions::element)
		).apply(instance, Conditions::new));

		public static Criterion<Conditions> attunement() {
			return SevenElementsCriteria.PERFORM_ATTUNEMENT.createCriterion(
				new PerformAttunementCriterion.Conditions(
					Optional.empty(),
					Optional.empty()
				)
			);
		}

		public static Criterion<Conditions> attunement(Element element) {
			return SevenElementsCriteria.PERFORM_ATTUNEMENT.createCriterion(
				new PerformAttunementCriterion.Conditions(
					Optional.empty(),
					Optional.of(element)
				)
			);
		}

		public boolean requirementsMet(Element attunement) {
			return SevenElementsCriteria.emptyOrEqual(element, attunement);
		}
	}
}
