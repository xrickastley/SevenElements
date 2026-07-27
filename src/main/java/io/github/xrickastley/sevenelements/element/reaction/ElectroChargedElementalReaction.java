package io.github.xrickastley.sevenelements.element.reaction;

import java.util.List;
import java.util.function.Predicate;

import org.jetbrains.annotations.Nullable;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.component.ElementComponent;
import io.github.xrickastley.sevenelements.component.ElementComponent.TickedReactionData;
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
import net.minecraft.util.Identifier;
import net.minecraft.util.Pair;

public final class ElectroChargedElementalReaction extends TickingElementalReaction {
	private static final Identifier DATA_KEY = SevenElements.identifier("electro-charged");

	ElectroChargedElementalReaction() {
		super(
			new Settings("Electro-Charged", SevenElements.identifier("electro-charged"), TextHelper.reaction("reaction.seven-elements.electro-charged", Colors.ELECTRO_CHARGED))
				.reactionCoefficient(0)
				.reactionMultiplier(2.0)
				.auraElement(Element.ELECTRO, 5)
				.triggeringElement(Element.HYDRO, 6)
				.reversible()
				.applyResultAsAura(),
			20
		);
	}

	@Override
	public boolean isTriggerable(LivingEntity entity) {
		final ElementComponent component = ElementComponent.KEY.get(entity);

		final ElementalApplication applicationAE = component.getElementalApplication(auraElement.element());
		final ElementalApplication applicationTE = component.getElementalApplication(triggeringElement.element());

		// We need both Elements to exist for Electro-Charged.
		return applicationAE != null && !applicationAE.isEmpty()
			&& applicationTE != null && !applicationTE.isEmpty()
			&& !this.isOnCooldownFor(entity)
			&& !component.hasElementalApplication(Element.FREEZE);
	}

	@Override
	public Identifier getDataKey() {
		return ElectroChargedElementalReaction.DATA_KEY;
	}

	@Override
	public void tickFor(LivingEntity entity) {
		if (entity.getWorld().isClient || entity.isDead())
			return;

		if (this.triggerWithDataOrigin(entity))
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
	protected void onReaction(LivingEntity entity, ElementalApplication auraElement, ElementalApplication triggeringElement, double reducedGauge, @Nullable LivingEntity origin) {
		final TickedReactionData.View data = this.getReactionData(entity);

		data.setOrRetainOrigin(origin);

		final Predicate<LivingEntity> predicate = e -> {
			return (e == entity || ElementComponent.KEY.get(e).hasElementalApplication(Element.HYDRO)) && !this.isOnCooldownFor(e);
		};

		final List<LivingEntity> targets = ElementalReaction.getEntitiesInAoE(entity, 2.5, predicate);

		for (final LivingEntity target : targets) {
			final float damage = this.getReactionStrength(origin, entity.getWorld());
			final ElementalDamageSource source = new ElementalDamageSource(
				entity
					.getDamageSources()
					.create(SevenElementsDamageTypes.ELECTRO_CHARGED, entity, origin),
				ElementalApplication.builder()
					.element(Element.ELECTRO)
					.gaugeUnits(0),
				InternalCooldownContext.ofNone(origin)
			).shouldApplyDMGBonus(false);

			target.damage(source, damage);

			this.triggerCooldownFor(target);
		}

		this.sendDisplayPacket(entity, targets);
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
