package io.github.xrickastley.sevenelements.element.reaction;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

import org.jetbrains.annotations.Nullable;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.attribute.ElementalDamageModifier.ModifierType;
import io.github.xrickastley.sevenelements.attribute.SevenElementsAttributes;
import io.github.xrickastley.sevenelements.component.cca.ElementComponent.TickedReactionData;
import io.github.xrickastley.sevenelements.component.cca.ElementComponent;
import io.github.xrickastley.sevenelements.element.Element;
import io.github.xrickastley.sevenelements.element.ElementalApplication;
import io.github.xrickastley.sevenelements.element.ElementalDamageSource;
import io.github.xrickastley.sevenelements.element.InternalCooldownContext;
import io.github.xrickastley.sevenelements.element.reaction.base.TickingElementalReaction;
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

public final class ElectroChargedElementalReaction extends TickingElementalReaction {
	static final Identifier DATA_KEY = SevenElements.identifier("electro-charged");

	ElectroChargedElementalReaction() {
		super(
			new Settings(SevenElements.identifier("electro-charged"), TextHelper.reaction("reaction.seven-elements.electro-charged", Colors.ELECTRO_CHARGED))
				.reactionConsumption(0)
				.reactionCoefficient(2.0)
				.auraElement(Element.ELECTRO, 5)
				.triggeringElement(Element.HYDRO, 6)
				.reactionBonusAttributes(SevenElementsAttributes.ELECTRO_CHARGED_DMG_BONUS)
				.reversible()
				.applyResultAsAura()
				.allowDoubleAura(),
			20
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
		if (entity.getEntityWorld().isClient() || entity.isDead())
			return;

		if (this.triggerWithDataOrigin(entity))
			ElementComponent.sync(entity);
	}

	@Override
	protected ApplicationContext getElementalApplications(ElementComponent component) {
		return ApplicationContext.fromElements(component, this.auraElement, this.triggeringElement);
	}

	@Override
	protected double reduceElementalGauges(ElementalApplication auraElement, ElementalApplication triggeringElement) {
		return Math.max(
			auraElement.reduceGauge(0.4),
			triggeringElement.reduceGauge(0.4)
		);
	}

	@Override
	protected void onReaction(LivingEntity mainTarget, ElementalApplication auraElement, ElementalApplication triggeringElement, double reducedGauge, @Nullable LivingEntity origin) {
		if (!(mainTarget.getEntityWorld() instanceof final ServerWorld world)) return;

		final TickedReactionData.View data = this.getReactionData(mainTarget);

		data.setOrRetainOrigin(origin);

		final Predicate<LivingEntity> predicate = e -> {
			return (e == mainTarget || ElementComponent.KEY.get(e).hasElementalApplication(Element.HYDRO)) && !this.isOnCooldownFor(e);
		};

		final List<LivingEntity> targets = new ArrayList<>();

		for (
			final LivingEntity target : ElementalReaction
				.createAoEContext(LivingEntity.class)
				.of(mainTarget, 2.5, predicate)
		) {
			final float damage = this.getReactionStrength(mainTarget.getEntityWorld(), origin);
			final ElementalDamageSource source = new ElementalDamageSource(
				mainTarget
					.getDamageSources()
					.create(SevenElementsDamageTypes.ELECTRO_CHARGED, mainTarget, origin),
				ElementalApplication.builder()
					.element(Element.ELECTRO)
					.gaugeUnits(0),
				InternalCooldownContext.ofNone(origin)
			).disableModifierTypes(ModifierType.DMG_BONUS);

			target.damage(world, source, damage);

			this.triggerCooldownFor(target);

			targets.add(target);
		}

		this.sendDisplayPacket(mainTarget, targets);
	}

	private void sendDisplayPacket(LivingEntity mainTarget, List<LivingEntity> otherTargets) {
		if (otherTargets.isEmpty()) return;

		final ShowElectroChargeS2CPayload packet = new ShowElectroChargeS2CPayload(mainTarget, otherTargets);

		if (mainTarget instanceof final ServerPlayerEntity serverPlayer) ServerPlayNetworking.send(serverPlayer, packet);

		for (final ServerPlayerEntity otherPlayer : PlayerLookup.tracking(mainTarget)) {
			if (otherPlayer.getId() == mainTarget.getId()) continue;

			ServerPlayNetworking.send(otherPlayer, packet);
		}
	}
}
