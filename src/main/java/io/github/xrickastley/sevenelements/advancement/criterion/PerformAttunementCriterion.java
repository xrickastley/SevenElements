package io.github.xrickastley.sevenelements.advancement.criterion;

import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;

import java.util.Optional;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.element.Element;
import io.github.xrickastley.sevenelements.util.Predicates;

import net.minecraft.advancement.criterion.AbstractCriterion;
import net.minecraft.advancement.criterion.AbstractCriterionConditions;
import net.minecraft.predicate.entity.AdvancementEntityPredicateDeserializer;
import net.minecraft.predicate.entity.AdvancementEntityPredicateSerializer;
import net.minecraft.predicate.entity.LootContextPredicate;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

public class PerformAttunementCriterion extends AbstractCriterion<PerformAttunementCriterion.Conditions> {
	public static final Identifier ID = SevenElements.identifier("perform_attunement");

	@Override
	public Identifier getId() {
		return ID;
	}

	@Override
	protected Conditions conditionsFromJson(JsonObject obj, LootContextPredicate playerPredicate, AdvancementEntityPredicateDeserializer predicateDeserializer) {
		final Optional<Element> element = SevenElementsCriteria.optionalStrictParse(Element.CODEC, JsonOps.INSTANCE, obj.get("element"));

		return new Conditions(playerPredicate, element);
	}

	public void trigger(ServerPlayerEntity player, Element attunement) {
		this.trigger(player, Predicates.with(Conditions::requirementsMet, attunement));
	}

	public static class Conditions extends AbstractCriterionConditions {
		private final Optional<Element> element;

		private Conditions(LootContextPredicate player, Optional<Element> element) {
			super(PerformAttunementCriterion.ID, player);

			this.element = element;
		}

		public static PerformAttunementCriterion.Conditions attunement() {
			return new PerformAttunementCriterion.Conditions(LootContextPredicate.EMPTY, Optional.empty());
		}

		public static PerformAttunementCriterion.Conditions attunement(Element element) {
			return new PerformAttunementCriterion.Conditions(LootContextPredicate.EMPTY, Optional.of(element));
		}

		public boolean requirementsMet(Element attunement) {
			return SevenElementsCriteria.emptyOrEqual(element, attunement);
		}

		@Override
		public JsonObject toJson(AdvancementEntityPredicateSerializer predicateSerializer) {
			JsonObject jsonObject = super.toJson(predicateSerializer);
			jsonObject.add("element", SevenElementsCriteria.optionalEncodeStart(Element.CODEC, JsonOps.INSTANCE, this.element).orElse(JsonNull.INSTANCE));
			return jsonObject;
		}
	}
}
