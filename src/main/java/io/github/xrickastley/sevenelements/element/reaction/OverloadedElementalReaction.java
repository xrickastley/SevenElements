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
import io.github.xrickastley.sevenelements.mixin.WorldAccessor;
import io.github.xrickastley.sevenelements.registry.SevenElementsDamageTypes;
import io.github.xrickastley.sevenelements.util.Colors;
import io.github.xrickastley.sevenelements.util.NonEntityDamagingExplosion;
import io.github.xrickastley.sevenelements.util.TextHelper;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.world.explosion.Explosion.DestructionType;
import net.minecraft.world.explosion.ExplosionBehavior;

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
		if (!(target.getEntityWorld() instanceof final ServerWorld world)) return;


		final float power = 3;

		final NonEntityDamagingExplosion explosion = new NonEntityDamagingExplosion(
			world,
			null,
			new ExplosionBehavior(),
			target.getEntityPos(),
			power,
			world.getGameRules().getBoolean(SevenElementsGameRules.OVERLOADED_EXPLOSIONS_CREATE_FIRE),
			world.getGameRules().getBoolean(SevenElementsGameRules.OVERLOADED_EXPLOSIONS_DAMAGE_BLOCKS)
				? DestructionType.DESTROY
				: DestructionType.KEEP
		);

		explosion.explode();
		explosion
			.getAffectedEntities()
			.forEach(e -> damage(e, origin));

		for (ServerPlayerEntity serverPlayerEntity : world.getPlayers()) {
			if (serverPlayerEntity.squaredDistanceTo(target.getEntityPos()) >= 4096.0) continue;

			serverPlayerEntity.networkHandler.sendPacket(
				new ExplosionS2CPacket(
					target.getEntityPos(),
					explosion.getPower(),
					0,
					Optional.ofNullable(explosion.getKnockbackByPlayer().get(serverPlayerEntity)),
					explosion.isSmall() ? ParticleTypes.EXPLOSION : ParticleTypes.EXPLOSION_EMITTER,
					SoundEvents.ENTITY_GENERIC_EXPLODE,
					WorldAccessor.getExplosionBlockParticles()
				)
			);
		}
	}

	private void damage(Entity entity, @Nullable Entity origin) {
		if (!(entity instanceof final LivingEntity target)) return;

		if (!(entity.getEntityWorld() instanceof final ServerWorld world)) return;

		final ElementalDamageSource source = new ElementalDamageSource(
			target
				.getDamageSources()
				.create(SevenElementsDamageTypes.OVERLOADED, origin),
			ElementalApplication.builder()
				.element(Element.PYRO)
				.gaugeUnits(0),
			InternalCooldownContext.ofNone(target)
		).disableModifierTypes(ModifierType.DMG_BONUS);

		final float amount = target == origin || (origin != null && origin.isTeammate(target))
			? 0
			: this.getReactionStrength(world, origin);

		target.damage(world, source, amount);
	}
}
