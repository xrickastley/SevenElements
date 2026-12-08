package io.github.xrickastley.sevenelements.element.reaction;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.jetbrains.annotations.Nullable;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.attribute.ElementalDamageModifier.ModifierType;
import io.github.xrickastley.sevenelements.attribute.SevenElementsAttributes;
import io.github.xrickastley.sevenelements.component.cca.ElementComponent.TickedReactionData;
import io.github.xrickastley.sevenelements.component.cca.ElementComponent;
import io.github.xrickastley.sevenelements.element.Element;
import io.github.xrickastley.sevenelements.element.ElementalApplication;
import io.github.xrickastley.sevenelements.element.ElementalAttributes;
import io.github.xrickastley.sevenelements.element.ElementalDamageSource;
import io.github.xrickastley.sevenelements.element.InternalCooldownContext;
import io.github.xrickastley.sevenelements.element.reaction.base.TickingElementalReaction;
import io.github.xrickastley.sevenelements.entity.LunarThundercloudEntity;
import io.github.xrickastley.sevenelements.networking.ShowElectroChargeS2CPayload;
import io.github.xrickastley.sevenelements.registry.SevenElementsDamageTypes;
import io.github.xrickastley.sevenelements.util.Colors;
import io.github.xrickastley.sevenelements.util.TextHelper;

import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.LivingEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.Pair;

public final class LunarChargedElementalReaction extends TickingElementalReaction {
	LunarChargedElementalReaction() {
		super(
			new Settings(SevenElements.identifier("lunar-charged"), TextHelper.specialReaction("reaction.seven-elements.lunar-charged", Colors.LUNAR_CHARGED))
				.type(Type.SPECIAL)
				.reactionConsumption(0)
				.reactionCoefficient(3.0)
				.auraElement(Element.ELECTRO, 5)
				.triggeringElement(Element.HYDRO, 6)
				.reactionBonusAttributes(SevenElementsAttributes.LUNAR_REACTION_DMG_BONUS, SevenElementsAttributes.LUNAR_CHARGED_DMG_BONUS)
				.reactionKey(ElementalReactions.ELECTRO_CHARGED)
				.reactionPriority(1)
				.reversible()
				.applyResultAsAura()
				.allowDoubleAura()
				.condition(ReactionPredicates.hasAttribute(ElementalAttributes.MOONSIGN)),
			40
		);
	}

	@Override
	public boolean isTriggerable(LivingEntity entity) {
		return this.isTriggerableWithoutCooldown(entity)
			&& !this.isOnCooldownFor(entity);
	}

	@Override
	public boolean isTriggerableWithoutCooldown(LivingEntity entity) {
		final ElementComponent component = ElementComponent.KEY.get(entity);

		return super.isTriggerable(entity)
			&& !component.hasElementalApplication(Element.FREEZE);
	}

	@Override
	public Identifier getDataKey() {
		return ElectroChargedElementalReaction.DATA_KEY;
	}

	@Override
	public void tickFor(LivingEntity entity) {
		final Optional<LunarThundercloudEntity> thundercloud = ElementalReaction.createAoEContext(LunarThundercloudEntity.class)
			.of(entity, LunarThundercloudEntity.MAX_SUBRADIUS)
			.stream()
			.min(Comparator.comparingDouble(e -> e.distanceTo(entity)));

		if (thundercloud.isPresent())
			return;

		if (!thundercloud.isPresent() && this.triggerWithDataOrigin(entity))
			ElementComponent.sync(entity);
	}

	@Override
	protected Pair<ElementalApplication, ElementalApplication> getElementalApplications(ElementComponent component) {
		return new Pair<>(
			component.getElementalApplication(this.auraElement.element()),
			component.getElementalApplication(this.triggeringElement.element())
		);
	}

	@Override
	protected double reduceElementalGauges(ElementalApplication auraElement, ElementalApplication triggeringElement) {
		return Math.max(
			auraElement.reduceGauge(0.4),
			triggeringElement.reduceGauge(0.4)
		);
	}

	@Override
	protected void onReaction(LivingEntity target, ElementalApplication auraElement, ElementalApplication triggeringElement, double reducedGauge, @Nullable LivingEntity origin) {
		if (!(target.getWorld() instanceof final ServerWorld world))
			return;

		final TickedReactionData.View data = this.getReactionData(target);

		data.setOrRetainOrigin(origin);

		final LunarThundercloudEntity thundercloud = LunarThundercloudEntity.createOrMove(world, target);

		thundercloud.reset();

		final Set<LivingEntity> contributors = this.getContributors(data.getOrigin(), auraElement, triggeringElement);
		final SpecialReactionStrengthContext strengthContext = this.getIndirectSpecialReactionStrength(contributors, thundercloud.getWorld());

		final ElementalDamageSource source = new ElementalDamageSource(
			thundercloud
				.getDamageSources()
				.create(SevenElementsDamageTypes.ELECTRO_CHARGED, thundercloud, origin),
			ElementalApplication.builder()
				.element(Element.ELECTRO)
				.gaugeUnits(0)
				.attributes(ElementalAttributes.MOONSIGN),
			InternalCooldownContext.ofNone(origin)
		).disableModifierTypes(ModifierType.DMG_BONUS, ModifierType.BASE_REACTION_COEFFICIENT, ModifierType.REACTION_DMG_BONUS);
		source.sevenelements$isCrit(strengthContext.isCrit());

		target.damage(source, strengthContext.strength());

		this.triggerCooldownFor(target);
		this.sendDisplayPacket(thundercloud, List.of(target));
	}

	public void sendDisplayPacket(LunarThundercloudEntity thundercloud, List<LivingEntity> targets) {
		if (targets.isEmpty()) return;

		final ShowElectroChargeS2CPayload packet = new ShowElectroChargeS2CPayload(thundercloud, targets);

		for (final ServerPlayerEntity otherPlayer : PlayerLookup.tracking(thundercloud)) {
			if (otherPlayer.getId() == thundercloud.getId()) continue;

			ServerPlayNetworking.send(otherPlayer, packet);
		}
	}
}
