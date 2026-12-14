package io.github.xrickastley.sevenelements.element.reaction;

import java.util.Optional;

import org.jetbrains.annotations.Nullable;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.attribute.ElementalDamageModifier.ModifierType;
import io.github.xrickastley.sevenelements.attribute.SevenElementsAttributes;
import io.github.xrickastley.sevenelements.element.Element;
import io.github.xrickastley.sevenelements.element.ElementalApplication;
import io.github.xrickastley.sevenelements.element.ElementalDamageSource;
import io.github.xrickastley.sevenelements.element.InternalCooldownContext;
import io.github.xrickastley.sevenelements.factory.SevenElementsGameRules;
import io.github.xrickastley.sevenelements.mixin.LevelAccessor;
import io.github.xrickastley.sevenelements.registry.SevenElementsDamageTypes;
import io.github.xrickastley.sevenelements.util.Colors;
import io.github.xrickastley.sevenelements.util.NonEntityDamagingExplosion;
import io.github.xrickastley.sevenelements.util.TextHelper;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundExplodePacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Explosion.BlockInteraction;
import net.minecraft.world.level.ExplosionDamageCalculator;

public class OverloadedElementalReaction extends ElementalReaction {
	OverloadedElementalReaction() {
		super(
			new Settings(SevenElements.identifier("overloaded"), TextHelper.reaction("reaction.seven-elements.overloaded", Colors.OVERLOADED))
				.reactionConsumption(1.0)
				.reactionCoefficient(2.75)
				.auraElement(Element.PYRO, 2)
				.triggeringElement(Element.ELECTRO, 3)
				.reactionBonusAttributes(SevenElementsAttributes.OVERLOADED_DMG_BONUS)
				.reversible()
		);
	}

	@Override
	protected void onReaction(LivingEntity target, ElementalApplication auraElement, ElementalApplication triggeringElement, double reducedGauge, @Nullable LivingEntity origin) {
		if (!(target.level() instanceof final ServerLevel world)) return;


		final float power = 3;

		final NonEntityDamagingExplosion explosion = new NonEntityDamagingExplosion(
			world,
			null,
			new ExplosionDamageCalculator(),
			target.position(),
			power,
			world.getGameRules().get(SevenElementsGameRules.OVERLOADED_EXPLOSIONS_CREATE_FIRE),
			world.getGameRules().get(SevenElementsGameRules.OVERLOADED_EXPLOSIONS_DAMAGE_BLOCKS)
				? BlockInteraction.DESTROY
				: BlockInteraction.KEEP
		);

		explosion.explode();
		explosion
			.getAffectedEntities()
			.forEach(e -> damage(e, origin));

		for (ServerPlayer serverPlayerEntity : world.players()) {
			if (serverPlayerEntity.distanceToSqr(target.position()) >= 4096.0) continue;


			serverPlayerEntity.connection.send(
				new ClientboundExplodePacket(
					target.position(),
					explosion.radius(),
					0,
					Optional.ofNullable(explosion.getKnockbackByPlayer().get(serverPlayerEntity)),
					explosion.isSmall() ? ParticleTypes.EXPLOSION : ParticleTypes.EXPLOSION_EMITTER,
					SoundEvents.GENERIC_EXPLODE,
					LevelAccessor.getExplosionBlockParticles(),
					true
				)
			);
		}
	}

	private void damage(Entity entity, @Nullable Entity origin) {
		if (!(entity instanceof final LivingEntity target)) return;

		if (!(entity.level() instanceof final ServerLevel world)) return;

		final ElementalDamageSource source = new ElementalDamageSource(
			target
				.damageSources()
				.source(SevenElementsDamageTypes.OVERLOADED, origin),
			ElementalApplication.builder()
				.element(Element.PYRO)
				.gaugeUnits(0),
			InternalCooldownContext.ofNone(target)
		).disableModifierTypes(ModifierType.DMG_BONUS);

		final float amount = target == origin || (origin != null && origin.isAlliedTo(target))
			? 0
			: this.getReactionStrength(world, origin);

		target.hurtServer(world, source, amount);
	}
}
